/*
 *  Copyright (c) 2024 Robert Bosch GmbH and its subsidiaries.
 *  This program and the accompanying materials are made available under
 *  the terms of the Bosch Internal Open Source License v4
 *  which accompanies this distribution, and is available at
 *  http://bios.intranet.bosch.com/bioslv4.txt
 */

import Settings.pipelineSettings
import Packaging.packageSettings
import Settings.*

lazy val buildSettings = Seq(
  crossScalaVersions := Seq("2.12.18","2.13.16"),
  organization := "com.bosch.asc.pipelines",
  semanticdbEnabled := true,
  semanticdbVersion := scalafixSemanticdb.revision
)

enablePlugins(
  ParadoxPlugin,
  SitePreviewPlugin,
  ParadoxSitePlugin,
  ScalaUnidocPlugin,
  ScoverageSbtPlugin,
  ScalafixPlugin,
  CustomTasks
)

lazy val core = (project in file("."))
  .settings(
    name := "machine-conn-pipelines",
    // publish fat jar for deployment
    addArtifact(assembly / artifact, assembly),
    buildSettings,
    pipelineSettings,
    paradoxSettings,
    packageSettings
  )
  .enablePlugins(
    CustomTasks
  )
  .dependsOn(
    basePipeline
    ,setupInit
    ,curvedataGeneric
    ,environmentCabinet
    ,plcEnergydata
    ,xtsCycletime
    ,twaDiscreteValues
    ,adtDiscreteValues
    ,smpDiscreteValues
    ,lbwVisionDbc
    ,viscomAoiHaranXml
    ,hybridOpticalBonding
    ,atlasCopco
    ,curvedataOpp
    ,tfmAutomold
  )
  .aggregate(
    basePipeline
    ,setupInit
    ,curvedataGeneric
    ,environmentCabinet
    ,plcEnergydata
    ,xtsCycletime
    ,twaDiscreteValues
    ,adtDiscreteValues
    ,smpDiscreteValues
    ,lbwVisionDbc
    ,viscomAoiHaranXml
    ,hybridOpticalBonding
    ,atlasCopco
    ,curvedataOpp
    ,tfmAutomold
  )


/**
 * base pipeline project. contains all common code and dependencies to be re-used across pipelines
 */
lazy val basePipeline = (project in file("base-pipeline"))
  .settings(
    name := "base-pipeline",
    buildSettings,
    pipelineSettings,
    packageSettings,
    // do not publish separately
    publish := false,
    assembly / mainClass := Some(s"$organization.machineconn.BasePipeline")
  )


lazy val setupInit = (project in file("setup-init"))
  .settings(
    name := "setup-init-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.machineconn.PipelineSetup"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )


lazy val curvedataGeneric = (project in file("curvedata-generic"))
  .settings(
    name := "curvedata-generic-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.curvedata.CurvedataGeneric"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )


lazy val environmentCabinet = (project in file("clda/environment_cabinet"))
  .settings(
    name := "environment-cabinet-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.clda.EnvironmentCabinet"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )

lazy val plcEnergydata = (project in file("clda/plc_energydata"))
  .settings(
    name := "plc-energydata-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.clda.PlcEnergydata"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )

lazy val xtsCycletime = (project in file("clda/xts_cycletime"))
  .settings(
    name := "xts-cycletime-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.clda.XtsCycletime"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )


lazy val twaDiscreteValues = (project in file("clda/twa_discrete_values"))
  .settings(
    name := "twa-discrete-values-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.clda.TwaDiscreteValues"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )

lazy val adtDiscreteValues = (project in file("clda/adt_discrete_values"))
  .settings(
    name := "adt-discrete-values-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.clda.AdtDiscreteValues"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )

lazy val smpDiscreteValues = (project in file("clda/smp_discrete_values"))
  .settings(
    name := "smp-discrete-values-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.clda.SmpDiscreteValues"),

    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )

lazy val lbwVisionDbc = (project in file("ipn_processes_eps/lbw_vision"))
  .settings(
    name := "lbw-vision-dbc-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.ipn_processes_eps.LbwVisionDbc"),

    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )


lazy val viscomAoiHaranXml = (project in file("viscom-aoi-haran-xml"))
  .settings(
    name := "viscom-aoi-haran-xml-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.viscomaoiharan.ViscomAoiHaranXml"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )

lazy val hybridOpticalBonding = (project in file("hybrid-optical-bonding"))
  .settings(
    name := "hybrid-optical-bonding-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.hob.HybridOpticalBonding"),

    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )

lazy val atlasCopco = (project in file("atlas-copco"))
  .settings(
    name := "atlas-copco-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.tightening.AtlasCopco"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )

lazy val curvedataOpp = (project in file("curvedata-opp"))
  .settings(
    name := "curvedata-opp-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.curvedata.CurvedataOPP"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )

lazy val tfmAutomold = (project in file("tfm-automold"))
  .settings(
    name := "tfm-automold-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.tfm.Automold"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )
