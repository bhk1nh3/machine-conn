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
  scalaVersion := "2.12.15",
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

// TODO: change this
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
    curvedataGeneric
  )
  .aggregate(
    curvedataGeneric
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
