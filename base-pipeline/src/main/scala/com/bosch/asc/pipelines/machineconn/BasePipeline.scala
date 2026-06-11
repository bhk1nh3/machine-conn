/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.machineconn

import com.bosch.asc.map.utils.MapUdf
import com.bosch.asc.vasapi.Pipeline
import org.apache.spark.internal.Logging
import org.apache.spark.sql.SparkSession

/** Generic representation of a data pipeline including a re-usable run method.
  * Can be used in concrete implementations of Machine Connectivity pipelines.
  */
trait BasePipeline extends Logging {

  implicit val spark: SparkSession = SparkSession
    .builder()
    .enableHiveSupport()
    .getOrCreate()

  def registerCustomUDFs(): Unit = {
    MapUdf.register()
  }

  /** Run method for vasapi pipelines.
    *
    * If the pipeline is run with the spark-submit command, the main method is
    * called. If no arguments are provided, Vasapi attempts to load the default
    * configuration file. Otherwise, vasapi attempts to load the configuration
    * file specified in the first argument (from a file, classpath or url).
    *
    * @param confLocator
    *   arguments
    */
  def run(confLocator: Option[String]): Unit = {
    logInfo("starting vasapi application")

    // determine vasapi config source and read it accordingly
    val machineConfig = Pipeline.readVasapiConfig(confLocator)
    logInfo("vasapi configuration loaded")

    // In Spark 4.1.1 (DBR 17.3), the default catalog is no longer implicitly set —
    // it must be explicitly configured, unlike Spark 3.5 where the cluster automatically resolved
    // the catalog context
    val catalogName = sys.env.getOrElse("DATABRICKS_CATALOG_NAME", "")
    if (catalogName.nonEmpty) {
      spark.sql(s"USE CATALOG `$catalogName`")
      logInfo(s"Catalog context set to: $catalogName")
    }

    // Placeholder for custom UDF registration
    registerCustomUDFs()

    // vasapi generic pipeline registration
    Pipeline.registerUDFs(machineConfig)
    Pipeline.runVasapiInits(machineConfig)
    Pipeline.registerQueries(machineConfig.queries)

    logInfo("vasapi configuration processed. streams started.")

    // shutting down vasapi on sigterm
    if (!spark.streams.active.isEmpty) {
      spark.streams.awaitAnyTermination()
    }
    logInfo("vasapi shutting down because at least one stream stopped.")
  }
}
