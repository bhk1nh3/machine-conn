/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.curvedata

import com.bosch.asc.pipelines.curvedata.udfs.CurveDataGenericUdf
import com.bosch.asc.vasapi.Pipeline
import org.apache.spark.internal.Logging
import org.apache.spark.sql.SparkSession

object CurvedataGeneric extends Logging {

  /** main method for pipeline.
    *
    * If the pipeline is run with the spark-submit command, the main method is
    * called. If no arguments are provided, Vasapi attempts to load the default
    * configuration file. Otherwise, vasapi attempts to load the configuration
    * file specified in the first argument (from file, classpath or url).
    *
    * @param args
    *   arguments
    */
  def main(args: Array[String]): Unit = {
    logInfo("starting application")

    implicit val spark: SparkSession = SparkSession
      .builder()
      .enableHiveSupport()
      .getOrCreate()

    // determine vasapi config source and read it accordingly
    val pipelineConfig = Pipeline.readVasapiConfig(args.headOption)
    logInfo("vasapi configuration loaded")

    CurveDataGenericUdf.register()

    // vasapi generic pipeline registration
    Pipeline.addContextInfoToLogs()
    Pipeline.runVasapiInits(pipelineConfig)
    Pipeline.registerUDFs(pipelineConfig)
    Pipeline.registerQueries(pipelineConfig.queries)

    logInfo(
      "vasapi configuration for Curvedata Generic Pipeline processed. streams started."
    )

    // shutting down vasapi on sigterm
    if (!spark.streams.active.isEmpty) {
      spark.streams.awaitAnyTermination()
    }
    logInfo(
      "Curvedata Generic Pipeline shutting down because at least one stream stopped."
    )

  }
}
