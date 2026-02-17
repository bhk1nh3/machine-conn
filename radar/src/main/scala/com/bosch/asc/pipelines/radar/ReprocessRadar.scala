/*
 * Copyright (c) 2026. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.radar

import com.bosch.asc.pipelines.radar.model.ReprocessingSource
import com.bosch.asc.vasapi.Vasapi
import com.typesafe.config.ConfigFactory
import org.apache.spark.internal.Logging
import org.apache.spark.sql.SparkSession
import pureconfig.ConfigSource
import pureconfig.generic.auto._

import scala.jdk.CollectionConverters._
import scala.util.{Try, Success, Failure}

/** object for MwsXml pipeline.
 */
object ReprocessRadar extends Logging {

  /** Extracts a required argument from the provided array.
   *
   * @param args
   *   The array of command-line arguments.
   * @param idx
   *   The index of the required argument.
   * @param name
   *   The name of the argument (for error messages).
   * @return
   *   The value of the argument if present, otherwise exception is returned.
   */
  def requiredArg(args: Array[String], idx: Int, name: String): Try[String] =
    args
      .lift(idx)
      .filter(_.nonEmpty)
      .map(Success(_))
      .getOrElse(
        Failure(
          new IllegalArgumentException(
            s"Missing <$name> argument. Usage: <source> <from_date> <to_date> [sap_plant_id]."
          )
        )
      )

  /** Loads and merges pureconfig configuration
   *
   * This method combines a base configuration file with runtime overrides for
   * specific parameters such as date range and SAP plant ID. The merged
   * configuration is then parsed into a `Vasapi` object using PureConfig.
   *
   * @param configFileName
   *   The name of the base configuration file to load.
   * @param paramFromDate
   *   The start date for the reprocessing range.
   * @param paramToDate
   *   The end date for the reprocessing range.
   * @param sapPlantId
   *   The SAP plant ID to include in the configuration.
   * @return
   *   A `Vasapi` object containing the merged configuration.
   */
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
    val base = ConfigFactory.parseResources(configFileName)
    val merged = overrides.withFallback(base).resolve()
    ConfigSource.fromConfig(merged).loadOrThrow[Vasapi]
  }

  /** main method for MwsXml pipeline.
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
    logInfo("starting radar reprocess application.")

    implicit val spark: SparkSession = SparkSession
      .builder()
      .enableHiveSupport()
      .getOrCreate()

    val reprocessRun: Try[Unit] =
      for {
        sourceString <- requiredArg(args, 0, "source_type")
        fromDate <- requiredArg(args, 1, "from_date")
        toDate <- requiredArg(args, 2, "to_date")

        sourceType <- Try(ReprocessingSource.withNameInsensitive(sourceString))
          .recoverWith { case _: NoSuchElementException =>
            Failure(
              new IllegalArgumentException(
                s"Unknown source type: '$sourceString'. Supported sources are: ${ReprocessingSource.values.map(_.entryName).mkString(", ")}"
              )
            )
          }

        (paramFromDate, paramToDate) <-
          sourceType.getDateParams(fromDate, toDate)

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
        logInfo(s"reprocessing for the ${sapPlantId.getOrElse("All")} plant(s)")
        logInfo(
          s"reprocessing from ${sourceType.entryName} source using config ${sourceType.configFileName}"
        )
        logInfo(
          s"reprocessing started for date range: $paramFromDate to $paramToDate"
        )

        RadarXmlApp.run(radarConfig)
      }

    reprocessRun match {
      case Success(_) =>
        ()
      case Failure(e) =>
        throw e
    }
  }
}
