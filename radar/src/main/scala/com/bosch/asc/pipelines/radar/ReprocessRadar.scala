/*
 * Copyright (c) 2026. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.radar

import com.bosch.asc.pipelines.radar.model.ReprocessingSource
import com.bosch.asc.pipelines.machineconn.BasePipeline
import com.bosch.asc.vasapi.Pipeline
import com.bosch.asc.vasapi.Vasapi
import com.typesafe.config.ConfigFactory
import scala.jdk.CollectionConverters._
import scala.util.{Try, Success, Failure}
import pureconfig.generic.auto._
import pureconfig.ConfigSource

// 1. Extend BasePipeline to inherit the spark session, logging, and UDF registration
object ReprocessRadar extends BasePipeline {

  // Re-use the argument helper
  def requiredArg(args: Array[String], idx: Int, name: String): Try[String] =
    args
      .lift(idx)
      .filter(_.nonEmpty)
      .map(Success(_))
      .getOrElse(
        Failure(new IllegalArgumentException(s"Missing <$name> argument."))
      )

  def loadOverrideConfig(
      configFileName: String,
      paramFromDate: String,
      paramToDate: String,
      sapPlantId: String
  ): Vasapi = {
    val overrides = ConfigFactory.parseMap(
      Map(
        "merge.sources.params.from_date" -> paramFromDate,
        "merge.sources.params.to_date" -> paramToDate,
        "merge.sources.params.sap_plant_id" -> sapPlantId
      ).asJava
    )
    val baseConfig = ConfigFactory.parseResources(configFileName)
    val mergedConfig = overrides.withFallback(baseConfig).resolve()
    ConfigSource.fromConfig(mergedConfig).loadOrThrow[Vasapi]
  }

  /** Override the standard run method. Instead of a String locator, we pass the
    * already parsed Vasapi object.
    */
  def runReprocess(machineConfig: Vasapi): Unit = {
    logInfo("Starting reprocess execution with overridden config")
    
    Pipeline.registerUDFs(machineConfig)
    Pipeline.registerQueries(machineConfig.queries)

    logInfo("Reprocess configuration processed. Awaiting termination.")

    if (!spark.streams.active.isEmpty) {
      spark.streams.awaitAnyTermination()
    }
  }

  def main(args: Array[String]): Unit = {
    logInfo("Starting radar reprocess application.")

    val reprocessResult: Try[Unit] = for {
      sourceString <- requiredArg(args, 0, "source_type")
      fromDate <- requiredArg(args, 1, "from_date")
      toDate <- requiredArg(args, 2, "to_date")

      sourceType <- Try(ReprocessingSource.withNameInsensitive(sourceString))
        .recoverWith { case _: NoSuchElementException =>
          Failure(
            new IllegalArgumentException(
              s"Unknown source type: '$sourceString'"
            )
          )
        }

      (paramFromDate, paramToDate) <- sourceType.getDateParams(fromDate, toDate)
      sapPlantId = args.lift(3).filter(_.nonEmpty).map(id => s"'$id'")

      radarConfig <- Try(
        loadOverrideConfig(
          sourceType.configFileName,
          paramFromDate,
          paramToDate,
          sapPlantId.orNull
        )
      )
    } yield {
      logInfo(s"Reprocessing range: $paramFromDate to $paramToDate")
      // Execute the logic
      runReprocess(radarConfig)
    }

    reprocessResult match {
      case Success(_) => logInfo("Reprocess completed successfully.")
      case Failure(e) =>
        logError("Reprocess failed", e)
        throw e
    }
  }
}
