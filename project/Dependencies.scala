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
  private val sparkVersion: String = "4.1.1"
  val sparkVersionPrefix = "4.1"
  val icebergVersion = "1.10.1"

  val coreDependencies: Seq[ModuleID] = Seq(
    "com.bosch.asc" %% "vasapi" % "3.0.1-SNAPSHOT",
    "com.bosch.asc" %% "vasapi-map-utils" % "3.0.1-SNAPSHOT",
    "org.apache.spark" %% "spark-sql" % sparkVersion % Provided,
    "com.beachape" %% "enumeratum" % "1.9.7"
  )

  val fixedDependencies: Seq[ModuleID] = Seq(
    "org.scala-lang.modules" %% "scala-xml" % "2.4.0"
  )

  val testDependencies: Seq[ModuleID] = Seq(
    "org.mockito" %% "mockito-scala" % "2.2.1" % Test,
    "org.scalatest" %% "scalatest" % "3.2.20" % Test,
    "org.apache.spark" %% "spark-sql-kafka-0-10" % "4.1.2" % Test,
    "org.apache.spark" %% "spark-hive" % sparkVersion % Test,
    "org.apache.iceberg" %% s"iceberg-spark-runtime-${sparkVersionPrefix}" % "1.11.0" % Test,
    "io.delta" %% "delta-spark" % "4.1.0" % Test,
    "com.jolbox" % "bonecp" % "0.8.0.RELEASE" % Test
  )

}
