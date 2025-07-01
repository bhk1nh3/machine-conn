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
  ScalafixPlugin
)

// TODO: change this
lazy val core = (project in file("."))
  .settings(
    name := "mes-pipelines",
    publishArtifact := false,
    buildSettings,
    pipelineSettings,
    paradoxSettings,
    packageSettings
  )
  .aggregate(
    machineCommons,
    curvedataGeneric
  )

lazy val machineCommons = (project in file("machine-commons"))
  .settings(
    name := "machine-commons",
    // if we have fat jar we can use this otherwise it has to be published
    // publishArtifact := false,
    buildSettings,
    pipelineSettings,
    packageSettings
  )

lazy val curvedataGeneric = (project in file("curvedata-generic"))
  .settings(
    name := "curvedata-generic-pipeline",
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    machineCommons
  )
