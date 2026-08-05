#Requires -Version 5.1
<#
.SYNOPSIS
    Local development test runner for mes-collective-pipeline on Databricks.

.DESCRIPTION
    Automates the full local dev test cycle:
      1. sbt clean assembly
      2. Databricks login + profile verification
      3. Upload assembly JAR to Databricks Volume
      4. Verify JAR landed in the Volume
      5. Create ephemeral Databricks job from job-template.json (JAR path patched at runtime)
      6. Trigger run-now
      7. Poll until terminal state; fetch and print run logs
      8. Delete the ephemeral job (always runs — even on failure)

    Before running, edit job-template.json if you need to change main_class_name or
    parameters. The JAR library path is patched automatically at runtime.

.EXAMPLE
    # Run from the repository root:
    .\local-dev-runner\run-databricks-local.ps1

.NOTES
    Prerequisites
    -------------
    - PowerShell 5.1+
    - sbt available in PATH
    - Databricks CLI installed and available in PATH
#>

[CmdletBinding()]
param()

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

# ---------------------------------------------------------
#  CONSTANTS  — edit here only
# ---------------------------------------------------------
$PROFILE_NAME      = "local-dev"
$HOST_URL          = "https://adb-1081965699518086.6.azuredatabricks.net"
$UPLOAD_DIR        = "dbfs:/Volumes/bmlpdp_x_me_emea_d/x_ppl/local-dev-testing"
$JAR_PATTERN       = "machine-conn-pipelines_2.13-*-assembly.jar"
$POLL_INTERVAL_SEC = 30
$TIMEOUT_MINUTES   = 30

# ---------------------------------------------------------
#  DERIVED PATHS
# ---------------------------------------------------------
$SCRIPT_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path
$REPO_ROOT  = Split-Path -Parent $SCRIPT_DIR
$TEMPLATE   = Join-Path $SCRIPT_DIR "job-template.json"

# ---------------------------------------------------------
#  LOGGING
# ---------------------------------------------------------
function Write-Banner {
    param([string]$Text)
    $line = "-" * 60
    Write-Host ""
    Write-Host $line         -ForegroundColor Cyan
    Write-Host "  $Text"    -ForegroundColor Cyan
    Write-Host $line         -ForegroundColor Cyan
}

function Write-StepResult {
    param([string]$Label, [System.TimeSpan]$Duration)
    Write-Host "  OK $Label -- $($Duration.ToString('hh\:mm\:ss'))" -ForegroundColor Green
}

function Write-Info { param([string]$Text); Write-Host "  -> $Text" -ForegroundColor Gray   }
function Write-Warn { param([string]$Text); Write-Host "  !! $Text" -ForegroundColor Yellow }

# ---------------------------------------------------------
#  COMMAND HELPERS
# ---------------------------------------------------------
function Invoke-Cli {
    param(
        [Parameter(Mandatory)] [string[]] $Arguments,
        [string] $WorkingDirectory = ""
    )

    Write-Info ($Arguments -join " ")

    $saved = $null
    if ($WorkingDirectory) { $saved = Get-Location; Set-Location $WorkingDirectory }

    try {
        if ($Arguments.Length -gt 1) { & $Arguments[0] $Arguments[1..($Arguments.Length - 1)] }
        else                          { & $Arguments[0] }
    } finally {
        if ($saved) { Set-Location $saved }
    }

    if ($LASTEXITCODE -ne 0) {
        throw "Command failed (exit $LASTEXITCODE): $($Arguments -join ' ')"
    }
}

function Invoke-CliCapture {
    param([Parameter(Mandatory)] [string[]] $Arguments)

    Write-Info ($Arguments -join " ")

    if ($Arguments.Length -gt 1) {
        $out = & $Arguments[0] $Arguments[1..($Arguments.Length - 1)] 2>&1 | Out-String
    } else {
        $out = & $Arguments[0] 2>&1 | Out-String
    }

    if ($LASTEXITCODE -ne 0) {
        throw "Command failed (exit $LASTEXITCODE).`nOutput: $out"
    }

    return $out.Trim()
}

# ---------------------------------------------------------
#  PREREQUISITE CHECK
# ---------------------------------------------------------
function Assert-Prerequisites {
    $missing = @()
    if (-not (Get-Command "databricks" -ErrorAction SilentlyContinue)) { $missing += "databricks CLI not found in PATH"  }
    if (-not (Get-Command "sbt"        -ErrorAction SilentlyContinue)) { $missing += "sbt not found in PATH"             }
    if (-not (Test-Path $TEMPLATE))                                     { $missing += "job template not found: $TEMPLATE" }

    if ($missing.Count -gt 0) {
        Write-Host "Prerequisite check failed:" -ForegroundColor Red
        $missing | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
        exit 1
    }
}

# ---------------------------------------------------------
#  JAR RESOLUTION
# ---------------------------------------------------------
function Get-LatestAssemblyJar {
    $jarDir = Join-Path $REPO_ROOT "target\scala-2.13"
    $jar = Get-ChildItem -Path $jarDir -Filter $JAR_PATTERN -File -ErrorAction SilentlyContinue |
            Sort-Object LastWriteTimeUtc -Descending |
            Select-Object -First 1

    if ($null -eq $jar) {
        throw "No JAR matching '$JAR_PATTERN' found under $jarDir."
    }

    return $jar
}

# ---------------------------------------------------------
#  JOB TEMPLATE PATCHING
#  Writes a temp copy of job-template.json with the actual
#  JAR Volume path injected. Temp file is deleted after job creation.
# ---------------------------------------------------------
function Get-PatchedJobJson {
    param([Parameter(Mandatory)] [string] $JarName)

    $template   = Get-Content $TEMPLATE -Raw | ConvertFrom-Json
    $volumePath = "/Volumes/bmlpdp_x_me_emea_d/x_ppl/local-dev-testing/$JarName"

    $template.tasks[0].libraries[0].jar = $volumePath
    Write-Info "JAR path patched -> $volumePath"

    $json     = $template | ConvertTo-Json -Depth 20 -Compress
    $tempPath = Join-Path $env:TEMP "databricks-job-patched-$(Get-Date -Format 'yyyyMMddHHmmss').json"
    [System.IO.File]::WriteAllText($tempPath, $json, [System.Text.UTF8Encoding]::new($false))

    return $tempPath
}

# ---------------------------------------------------------
#  RUN POLLING
# ---------------------------------------------------------
function Wait-ForRun {
    param(
        [Parameter(Mandatory)] [string] $RunId,
        [Parameter(Mandatory)] [string] $JobId
    )

    $terminalStates = @("TERMINATED", "SKIPPED", "INTERNAL_ERROR")
    $deadline       = (Get-Date).AddMinutes($TIMEOUT_MINUTES)

    Write-Info "Polling every $POLL_INTERVAL_SEC s (timeout: $TIMEOUT_MINUTES min)"
    Write-Info "Live view -> $HOST_URL/jobs/$JobId/runs/$RunId"

    $runDetailsObj = $null

    do {
        if ((Get-Date) -gt $deadline) {
            throw "Run $RunId did not reach a terminal state within $TIMEOUT_MINUTES minutes."
        }

        Start-Sleep -Seconds $POLL_INTERVAL_SEC

        $raw           = Invoke-CliCapture -Arguments @("databricks", "jobs", "get-run", $RunId, "--profile", $PROFILE_NAME)
        $runDetailsObj = $raw | ConvertFrom-Json
        $lc            = $runDetailsObj.state.life_cycle_state
        $rs            = $runDetailsObj.state.result_state

        Write-Host "    $(Get-Date -Format 'HH:mm:ss')  life_cycle=$lc  result=$rs"
    } while ($lc -notin $terminalStates)

    return $runDetailsObj
}

# ---------------------------------------------------------
#  LOG FETCH
# ---------------------------------------------------------
function Get-RunLogs {
    param(
        [Parameter(Mandatory)] $RunDetailsObj,
        [Parameter(Mandatory)] [string] $TopLevelRunId
    )

    $taskRuns = $RunDetailsObj.tasks
    if ($taskRuns -and $taskRuns.Count -gt 0) {
        foreach ($task in $taskRuns) {
            Write-Info "Fetching output for task '$($task.task_key)' (run_id=$($task.run_id))..."
            $out = Invoke-CliCapture -Arguments @("databricks", "jobs", "get-run-output", "$($task.run_id)", "--profile", $PROFILE_NAME)
            Write-Host $out
        }
    } else {
        Write-Info "Fetching output for run_id=$TopLevelRunId..."
        $out = Invoke-CliCapture -Arguments @("databricks", "jobs", "get-run-output", $TopLevelRunId, "--profile", $PROFILE_NAME)
        Write-Host $out
    }
}

# ---------------------------------------------------------
#  CLEANUP
# ---------------------------------------------------------
function Remove-EphemeralJob {
    param([Parameter(Mandatory)] [string] $JobId)
    Write-Info "Deleting ephemeral job $JobId..."
    Invoke-CliCapture -Arguments @("databricks", "jobs", "delete", $JobId, "--profile", $PROFILE_NAME) | Out-Null
    Write-Info "Job $JobId deleted."
}

# =========================================================
#  MAIN
# =========================================================

Assert-Prerequisites

$scriptStart = Get-Date
Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "   mes-collective-pipeline  --  Local Dev Runner            " -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "  Started  : $scriptStart"
Write-Host "  Repo root: $REPO_ROOT"
Write-Host "  Template : $TEMPLATE"
Write-Host "  Profile  : $PROFILE_NAME"

$jobId = $null

try {

    # -- Step 1: Build -------------------------------------------
    Write-Banner "Step 1: sbt clean assembly"
    $t = Get-Date
    Invoke-Cli -Arguments @("sbt", "-batch", "-no-server", "clean", "assembly") -WorkingDirectory $REPO_ROOT
    Write-StepResult "Build" ((Get-Date) - $t)

    # -- Step 2: Databricks login + verify -----------------------
    Write-Banner "Step 2: Databricks Login + Verify"
    $t = Get-Date
    Invoke-Cli -Arguments @("databricks", "auth", "login", "--host", $HOST_URL, "--profile", $PROFILE_NAME)
    $envOut = Invoke-CliCapture -Arguments @("databricks", "auth", "env", "--profile", $PROFILE_NAME)
    Write-Host $envOut
    Write-StepResult "Login + Verify" ((Get-Date) - $t)

    # -- Step 3: Upload JAR --------------------------------------
    Write-Banner "Step 3: Upload Assembly JAR"
    $t   = Get-Date
    $jar = Get-LatestAssemblyJar
    Write-Info "Local  : $($jar.FullName)  ($([math]::Round($jar.Length / 1MB, 1)) MB)"
    Write-Info "Remote : $UPLOAD_DIR/$($jar.Name)"
    Invoke-Cli -Arguments @("databricks", "fs", "cp", $jar.FullName, "$UPLOAD_DIR/$($jar.Name)", "--overwrite", "--profile", $PROFILE_NAME)
    Write-StepResult "Upload" ((Get-Date) - $t)

    # -- Step 4: Verify JAR --------------------------------------
    Write-Banner "Step 4: Verify JAR in Volume"
    $t = Get-Date
    Invoke-Cli -Arguments @("databricks", "fs", "ls", $UPLOAD_DIR, "--profile", $PROFILE_NAME)
    Write-StepResult "Verify" ((Get-Date) - $t)

    # -- Step 5: Create ephemeral job ----------------------------
    Write-Banner "Step 5: Create Databricks Job"
    $t           = Get-Date
    $patchedJson = Get-PatchedJobJson -JarName $jar.Name
    $createOut   = Invoke-CliCapture -Arguments @("databricks", "jobs", "create", "--profile", $PROFILE_NAME, "--json", "@$patchedJson")
    Remove-Item $patchedJson -ErrorAction SilentlyContinue

    $jobId = ($createOut | ConvertFrom-Json).job_id
    if (-not $jobId) { throw "Could not parse job_id from: $createOut" }

    Write-Host "  Job ID : $jobId" -ForegroundColor Yellow
    Write-Info "View   -> $HOST_URL/jobs/$jobId"
    Write-StepResult "Create job" ((Get-Date) - $t)

    # -- Step 6: Trigger run -------------------------------------
    Write-Banner "Step 6: Trigger Run"
    $t      = Get-Date
    $runOut = Invoke-CliCapture -Arguments @("databricks", "jobs", "run-now", $jobId, "--profile", $PROFILE_NAME)
    $runId  = ($runOut | ConvertFrom-Json).run_id
    if (-not $runId) { throw "Could not parse run_id from: $runOut" }

    Write-Host "  Run ID : $runId" -ForegroundColor Yellow
    Write-Info "Monitor -> $HOST_URL/jobs/$jobId/runs/$runId"
    Write-StepResult "Trigger" ((Get-Date) - $t)

    # -- Step 7: Poll + logs -------------------------------------
    Write-Banner "Step 7: Wait for Run + Fetch Logs"
    $t             = Get-Date
    $runDetailsObj = Wait-ForRun -RunId $runId -JobId $jobId

    $finalLc = $runDetailsObj.state.life_cycle_state
    $finalRs = $runDetailsObj.state.result_state
    Write-Host ""
    Write-Host "  life_cycle_state : $finalLc"
    Write-Host "  result_state     : $finalRs"
    Write-Host ""

    Get-RunLogs -RunDetailsObj $runDetailsObj -TopLevelRunId $runId
    Write-StepResult "Wait + logs" ((Get-Date) - $t)

    # -- Summary -------------------------------------------------
    Write-Host ""
    Write-Host "============================================================" -ForegroundColor Green
    Write-Host "  Run complete                                               " -ForegroundColor Green
    Write-Host "============================================================" -ForegroundColor Green
    Write-Host "  Result        : $finalRs"
    Write-Host "  Total duration: $((( Get-Date) - $scriptStart).ToString('hh\:mm\:ss'))"
    Write-Host ""

    if ($finalRs -ne "SUCCESS") {
        Write-Host "  FAILED: Run did not succeed (result_state=$finalRs). Check logs above." -ForegroundColor Red
        exit 1
    }

} finally {
    if ($jobId) {
        Write-Banner "Step 8: Cleanup the job with command - databricks jobs delete $jobId --profile local-dev"
#        Remove-EphemeralJob -JobId $jobId
    }
}