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
import com.bosch.asc.chatbot.config.ChatbotPosition

lazy val buildSettings = Seq(
  organization := "com.bosch.asc.pipelines",
  semanticdbEnabled := true,
  semanticdbVersion := scalafixSemanticdb.revision,
  ThisBuild / scapegoatVersion := "3.3.4"
)

enablePlugins(
  ChatbotPlugin,
  ParadoxPlugin,
  SitePreviewPlugin,
  ParadoxSitePlugin,
  ScalaUnidocPlugin,
  ScoverageSbtPlugin,
  ParadoxMaterialThemePlugin,
  ScalafixPlugin,
  CustomArtifactUrl
)

lazy val core = (project in file("."))
  .settings(
    name := "machine-conn-pipelines",
    // publish fat jar for deployment
    addArtifact(assembly / artifact, assembly),
    buildSettings,
    pipelineSettings,
    packageSettings,
    chatbotName := "Machine Connectivity Pipeline Assistant",
    chatbotDescription := "Ask me anything about MAP Pipeline.",
    chatbotApiEndpoint := "http://localhost:5050/chat",
    chatbotPrimaryColor := "#005691",
    chatbotPosition := ChatbotPosition.BottomRight,
    chatbotPlaceholder := "Type your question...",
    chatbotEnabled := false,
    chatbotSearchIndexUrl := "https://me-flow-msd-docs.rng-d05.rb-dcs.bosch.com/docs/machine-conn-pipelines/latest/index.html",
    projectRepositoryUrl := "https://github.boschdevcloud.com/bios-asc/machine-conn-pipelines/",
    paradoxRootFiles := List("index.html","code-coverage-results.html")
  )
  .enablePlugins(
    CustomArtifactUrl
  )
  .dependsOn(
    basePipeline
    ,curvedataGeneric
    ,environmentCabinet
    ,plcEnergydata
    ,xtsCycletime
    ,twaDiscreteValues
    ,adtDiscreteValues
    ,smpDiscreteValues
    ,lbwVisionDbc
    ,curvedataOpp
    ,radar
  )
  .aggregate(
    basePipeline
    ,curvedataGeneric
    ,environmentCabinet
    ,plcEnergydata
    ,xtsCycletime
    ,twaDiscreteValues
    ,adtDiscreteValues
    ,smpDiscreteValues
    ,lbwVisionDbc
    ,curvedataOpp
    ,radar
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

lazy val radar = (project in file("radar"))
  .settings(
    name := "radar-pipeline",
    publishArtifact := false,
    assembly / mainClass := Some(s"$organization.tfm.Automold"),
    buildSettings,
    pipelineSettings,
    packageSettings
  )
  .dependsOn(
    basePipeline
  )

