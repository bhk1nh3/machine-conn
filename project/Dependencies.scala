/*
 * Copyright (c) 2025-2026 Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

import sbt.*

/** sbt dependencies for all (sub-)projects defined in build.sbt
 */
object Dependencies {

  /** Buildparameters
   *
   * Define general versions of used libraries
   */
  private val sparkVersion: String = "3.5.3"
  private val scalaVersion = "2.12.18" // Change also in Settings.scala
  val sparkVersionPrefix = "3.5"
  val icebergVersion = "1.7.1"

  val coreDependencies: Seq[ModuleID] = Seq(
    // TODO: Remove the snapshot dependency and add released version
    "com.bosch.asc" % "vasapi_2.12" % "2.1.2",
    "org.apache.spark" %% "spark-core" % sparkVersion,
    "org.apache.spark" %% "spark-sql" % sparkVersion,
    "org.apache.spark" %% "spark-streaming" % sparkVersion,
    "org.apache.spark" %% "spark-hive" % sparkVersion,
    "org.apache.spark" %% "spark-sql-kafka-0-10" % sparkVersion
  )

  val commonDependencies: Seq[ModuleID] = Seq(
    "com.typesafe" % "config" % "1.4.3" % "compile",
    "com.beachape" %% "enumeratum" % "1.7.6",
    "org.apache.iceberg" %% s"iceberg-spark-runtime-$sparkVersionPrefix" % icebergVersion,
    "org.apache.iceberg" % "iceberg-core" % icebergVersion,
    "org.apache.iceberg" % "iceberg-hive-runtime" % icebergVersion,
  )

  val fixedDependencies: Seq[ModuleID] = Seq(
    "com.fasterxml.jackson.module" %% "jackson-module-scala" % "2.15.2",
    "com.fasterxml.jackson.core" % "jackson-core" % "2.15.2",
    "com.fasterxml.jackson.core" % "jackson-databind" % "2.15.2",
    "com.fasterxml.jackson.module" %% "jackson-module-scala" % "2.15.2",
    "com.fasterxml.jackson.core" % "jackson-annotations" % "2.15.2",
    "com.fasterxml.jackson.dataformat" % "jackson-dataformat-yaml" % "2.15.2",
    "org.scala-lang.modules" %% "scala-xml" % "2.3.0",
    "com.github.luben" % "zstd-jni" % "1.5.6-4"
  )

  val testDependencies: Seq[ModuleID] = Seq(
    "org.mockito" %% "mockito-scala" % "1.17.37" % Test,
    "com.holdenkarau" %% "spark-testing-base" % s"${sparkVersion}_2.0.1" % Test,
    "org.scalatest" %% "scalatest" % "3.2.19" % Test,
    "io.delta" %% "delta-spark" % "3.3.1" % Test
  )

}
