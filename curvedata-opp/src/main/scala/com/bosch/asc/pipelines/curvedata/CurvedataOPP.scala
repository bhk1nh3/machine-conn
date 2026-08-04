/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.curvedata

import com.bosch.asc.pipelines.curvedata.OppTransformation._
import com.bosch.asc.pipelines.machineconn.BasePipeline
import com.bosch.asc.map.utils.MapUdf
import com.bosch.asc.vasapi.{Pipeline, Vasapi}
import org.apache.spark.sql.{DataFrame, SparkSession}

/** Pipeline for processing OPP (Open Production Protocol) messages into various
  * target data structures for analytical usage.
  */
object CurvedataOPP extends BasePipeline {

  /** Register all UDFs required for the Pipeline
    * @param conf
    *   [[Vasapi]] config object
    */
  private def registerAllUdfs(conf: Vasapi): Unit = {
    Pipeline.registerUDFs(conf)
    MapUdf.register()
  }

  private def registerSources(
      conf: Vasapi
  )(implicit spark: SparkSession): Unit = {
    conf.sources.foreach { source =>
      logInfo(s"registering source ${source.name}")
      source.register
    }
  }

  private def registerSinks(
      conf: Vasapi
  )(implicit spark: SparkSession): Unit = {
    conf.sinks.foreach { sink =>
      logInfo(s"registering sink ${sink.name}")
      sink.register
    }
  }

  /** Main method for the Pipeline.
    *
    * @param args
    *   command line arguments
    */
  def main(args: Array[String]): Unit = {
    // run(args.headOption)

    implicit val spark: SparkSession = SparkSession
      .builder()
      .enableHiveSupport()
      .getOrCreate()

    // load conf
    val pipelineConfig = Pipeline.readVasapiConfig(args.headOption)
    logInfo("vasapi configuration loaded successfully")

    // register common and pipeline specific spark udfs
    registerAllUdfs(pipelineConfig)

    // register inits such as views & tables
    Pipeline.runVasapiInits(pipelineConfig)

    // register sources
    registerSources(pipelineConfig)

    // transform data - using transformations defined in OppTransformation object
    val parsedDF: DataFrame = rawSource2ParsedView("opp_kafka_source")
    val baseTableData: DataFrame = parsedDF.transform(parsedSource2Nested)
    val measurementSeriesData: DataFrame =
      baseTableData.transform(nested2MeasurementSeries)
    val processValuesData: DataFrame =
      baseTableData.transform(nested2ProcessValues)
    val curvedataFormatmeasurementSeries: DataFrame =
      baseTableData.transform(nested2Curvedata)

    // register temp views so that sinks can refer to them
    // TODO: check if spark can detect DF names directly without temp views
    Map(
      "baseTableData" -> baseTableData,
      "measurementSeriesData" -> measurementSeriesData,
      "processValuesData" -> processValuesData,
      "curvedataFormatmeasurementSeries" -> curvedataFormatmeasurementSeries
    ).foreach { case (viewName, df) =>
      df.createOrReplaceTempView(viewName)
      logInfo(s"created temp view: $viewName")
    }

    // register sinks
    registerSinks(pipelineConfig)

    logInfo("vasapi configuration processed. streams started.")

    // shutting down vasapi on sigterm
    if (!spark.streams.active.isEmpty) {
      spark.streams.awaitAnyTermination()
    }
    logInfo("Pipeline shutting down because at least one stream stopped.")
  }
}
