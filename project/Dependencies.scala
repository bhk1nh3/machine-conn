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
  val sparkVersionPrefix = "3.5"
  val icebergVersion = "1.7.1"

  val coreDependencies: Seq[ModuleID] = Seq(
    "com.bosch.asc" %% "vasapi" % "2.4.0-SNAPSHOT",
    "com.bosch.asc" %% "vasapi-map-utils" % "2.4.0-SNAPSHOT",
    "org.apache.spark" %% "spark-sql" % sparkVersion % Provided,
    "com.beachape" %% "enumeratum" % "1.7.0"
  )

  val fixedDependencies: Seq[ModuleID] = Seq(
    "org.scala-lang.modules" %% "scala-xml" % "2.4.0"
  )

  val testDependencies: Seq[ModuleID] = Seq(
    "org.mockito" %% "mockito-scala" % "2.0.0" % Test,
    "com.holdenkarau" %% "spark-testing-base" % s"${sparkVersion}_2.0.1" % Test,
    "org.scalatest" %% "scalatest" % "3.2.19" % Test,
    "io.delta" %% "delta-spark" % "3.3.1" % Test,
    "org.apache.iceberg" %% s"iceberg-spark-runtime-${sparkVersionPrefix}" % icebergVersion % Test,
    "org.apache.spark" %% "spark-sql-kafka-0-10" % sparkVersion % Test
  )

}
