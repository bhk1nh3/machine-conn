/*
 * Copyright (c) 2025-2026 Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

import sbt.*
import sbt.Keys.{resolvers, *}
import com.lightbend.paradox.sbt.ParadoxPlugin.autoImport.*
import com.typesafe.sbt.site.SiteScaladocPlugin.autoImport.SiteScaladoc
import sbt.Keys.{baseDirectory, mappings, sourceDirectory}
import com.typesafe.sbt.site.SitePlugin.autoImport.{makeSite, siteSourceDirectory, siteSubdirName}
import Dependencies.*
import scoverage.ScoverageKeys.{coverageEnabled, coverageExcludedFiles}

object Settings {

  /** General project related configuration
   *
   * Define common project related properties
   *
   */
  lazy private val baseSettings = Seq(

    organization := "com.bosch.asc.pipelines",

    /** General Scala configuration
     *
     * Define scala/scalac options
     *
     * scalaVersion  : scala version to be used in the project
     * scalacOptions : scala compiler settings
     * scalacOptions in doc: scala compiler options for scaladoc creation
     *
     */
    scalaVersion := "2.13.16",
    scalacOptions :=  {
      val baseOptions = Seq(
      // warnings are reported as errors
      "-Xfatal-warnings",
      // linting options
      "-unchecked",
      "-feature",
      "-deprecation",
      "-encoding",
      "UTF-8",
      "-Xlint",
      "-Xmacro-settings:materialize-derivations",
      "-Ywarn-dead-code",
      "-Ywarn-numeric-widen",
      "-Ywarn-value-discard",
      "-Xlint:nullary-unit"
      )
      if (scalaVersion.value.startsWith("2.12")) baseOptions
      else
        baseOptions ++ Seq(
          // Additional compiler warnings enabled only in Scala 2.13+
          // (not supported or cause errors in Scala 2.12)
          "-Wunused:imports",
          "-Wvalue-discard",
          "-Wnumeric-widen"
        )
    },
    Compile / doc / scalacOptions := Seq(
      "-diagrams",
      "-groups",
      "-implicits",
      "-no-link-warnings"
    ),
    Compile / unmanagedResourceDirectories += baseDirectory.value / "conf",
    autoAPIMappings := true,

    Test / fork := true,
    Test / parallelExecution := false,
    Test / logBuffered := false,
    Test / unmanagedResourceDirectories += baseDirectory.value / "conf",
    Test / libraryDependencies ++= testDependencies,
    Test / javaOptions ++= Seq(
      "-Xms1G",
      "-Xmx4G",
      "--add-exports=java.base/sun.nio.ch=ALL-UNNAMED",
      "--add-opens=java.base/java.nio=ALL-UNNAMED",
      "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED",
      "--add-opens=java.base/sun.nio.cs=ALL-UNNAMED",
      "--add-opens=java.base/java.net=ALL-UNNAMED",
      "--add-opens=java.base/java.lang=ALL-UNNAMED"
    )
  )


  lazy private val addResolvers = Seq(
    resolvers += "bidos" at "https://artifactory.boschdevcloud.com/artifactory/asc-de-generic-local/",
    resolvers += "cloudera-remote" at "https://artifactory.boschdevcloud.com/artifactory/cloudera-maven-remote/",
    resolvers += "maven-google" at "https://maven.google.com/"
  )
  /** Test configuration
   *
   * Define the settings only applied for testing.
   *
   * fork              : Test task need to be forked into new JVM to activate test-only JVM options
   * parallelExecution : Run tests sequentially to easily spot failed tests
   * logBuffered       : Disable the buffered loggingfor each test source.
   * javaOptions       : Additional JVM options used only for testing (note that sequence needs
   *                          to be appended).
   */
  lazy private val testSettings = Seq(
    Test / fork := true,
    Test / parallelExecution := false,
    Test / unmanagedResourceDirectories += baseDirectory.value / "conf",
    Test / logBuffered := false,
    Test / javaOptions ++= Seq(
      "-Xms1G",
      "-Xmx8G",
      "-Dnet.bytebuddy.experimental=true",
      "--add-exports=java.base/sun.nio.ch=ALL-UNNAMED",
      "--add-opens=java.base/java.nio=ALL-UNNAMED",
      "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED",
      "--add-opens=java.base/sun.nio.cs=ALL-UNNAMED",
      "--add-opens=java.base/java.net=ALL-UNNAMED",
      "--add-opens=java.base/java.lang=ALL-UNNAMED"
    ),

    /**
     * We don't run our tests in parallel.
     */
    Test / parallelExecution := false,
    Test / publishArtifact := false
  )

  lazy val coverageSettings: Seq[Def.Setting[?]] = Seq(
    Test / coverageEnabled := true,
    coverageExcludedFiles := "target/.*;project/.*;./*.;api/.*;pipelines/.*;.github/.*;sbom/.*;"
  )
  /** Configuration of the MES DP project
   *
   * Use all common project related properties
   *
   */
  lazy val commonSettings: Seq[Def.Setting[?]] = baseSettings ++
    Seq(
      libraryDependencies ++= coreDependencies ++ testDependencies,
      dependencyOverrides ++= fixedDependencies,
    )

  lazy val pipelineSettings: Seq[Def.Setting[?]] = commonSettings ++ testSettings ++ addResolvers ++ coverageSettings

  lazy val paradoxSettings: Seq[Def.Setting[?]] = Seq(
    siteSourceDirectory := baseDirectory.value / "src" / "main" / "paradox",
    makeSite / mappings ++= Seq(
      file("LICENSE") -> "LICENSE",
      file("src/assets/favicon.ico") -> "favicon.ico"
    ),
    paradoxProperties ++= Map(
      "extref.rfc.base_url" -> "https://tools.ietf.org/html/rfc%s"
    ),
    paradoxTheme := Some(builtinParadoxTheme("generic")),
    paradox / sourceDirectory := sourceDirectory.value / "src" / "main" / "paradox",
    paradoxOverlayDirectories := Seq(
      baseDirectory.value / "src" / "main" / "paradox"
    ),
    paradoxIllegalLinkPath := raw".*\.md".r,
    paradoxRoots := Seq("index.html", "code-coverage-results.html").toList,

    SiteScaladoc / siteSubdirName := Seq(
      baseDirectory.value / "src" / "main" / "paradox"
    ).toString()

  )

}
