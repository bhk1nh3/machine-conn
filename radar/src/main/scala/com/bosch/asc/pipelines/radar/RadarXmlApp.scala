/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.radar

import com.bosch.asc.vasapi.{Pipeline, Vasapi}
import org.apache.spark.sql.SparkSession
import org.apache.spark.internal.Logging

/** This contains shared code for Radar and Radar Historic reprocessing
  * pipelines. This object initializes UDFs, registers queries, and manages
  * Spark streaming lifecycle using the provided Vasapi configuration.
  */
object RadarXmlApp extends Logging {
  def run(radarConfig: Vasapi)(implicit spark: SparkSession): Unit = {
    logInfo("vasapi configuration loaded for mws.")
   

    // vasapi generic pipeline registration
    // TODO: PJASC-12149 - accessing the sparkContext directly seems to throw an exception on Databricks
    // Pipeline.addContextInfoToLogs()
    Pipeline.runVasapiInits(radarConfig)
    Pipeline.registerUDFs(radarConfig)
    Pipeline.registerQueries(radarConfig.queries)

    logInfo("vasapi configuration for mws processed. streams started.")

    if (spark.streams.active.nonEmpty) {
      spark.streams.awaitAnyTermination()
    }

    logInfo("Radar shutting down because at least one stream stopped.")
  }

}
