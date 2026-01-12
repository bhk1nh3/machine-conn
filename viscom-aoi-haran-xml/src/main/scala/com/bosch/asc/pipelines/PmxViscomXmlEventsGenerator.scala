/*
 * Copyright (c) 2022-2023 Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 *  the terms of the Bosch Internal Open Source License v4
 *  which accompanies this distribution, and is available at
 *  http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines

import org.apache.spark.internal.Logging
import org.apache.spark.sql.functions._
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.slf4j.{Logger, MDC}
import org.apache.spark.sql.expressions.Window
import pureconfig.ConfigSource
import org.apache.spark.sql.types._
import pureconfig.generic.auto._

final case class PmxViscomXmlEventsGeneratorConf(
    catalogName: String,
    schemaName: String,
    haranTableName: String,
    aoiTableName: String,
    finalTableName: String,
    inputMonthToConsider: String,
    format: String,
    saveMode: String
)

class PmxViscomXmlEventsGenerator(
    spark: SparkSession,
    log: Logger,
    conf: PmxViscomXmlEventsGeneratorConf
) {

  private lazy val tableSchema: Option[String] = Some(
    s"${conf.catalogName}.${conf.schemaName}"
  )

  def getTableIdentifier(tableName: String, operationType: String): String = {
    val tableIdentifier: String = this.tableSchema match {
      case Some(db) =>
        log.info(s"$operationType data for $db.$tableName table")
        s"$db.$tableName"
      case None =>
        log.info(s"$operationType data for $tableName table")
        tableName
    }
    tableIdentifier
  }

  private def getTableData(tableName: String): DataFrame = {
    spark.read
      .table(getTableIdentifier(tableName, "reading"))
      .where(
        col("pipelineProcessedMonth") >=
          date_format(
            date_sub(
              date_format(current_date(), "yyyy-MM"),
              conf.inputMonthToConsider.toInt
            ),
            "yyyy-MM"
          )
      )
  }

  def getLatestRecords(
      inputDf: DataFrame,
      partitionColumn: String,
      orderingColumn: String
  ): DataFrame = {
    val windowSpec =
      Window.partitionBy(partitionColumn).orderBy(desc(orderingColumn))
    inputDf
      .withColumn("rank", rank().over(windowSpec))
      .where(col("rank") === 1)
  }

  def getJoinedDf(
      latestAoiDf: DataFrame,
      latestHaranDf: DataFrame
  ): DataFrame = {

    log.info("joining data between haran and aoi xml data")
    val joinedDf: DataFrame = latestAoiDf
      .join(
        latestHaranDf,
        latestAoiDf("oiErrorImage") === latestHaranDf("oiHaranErrorImage"),
        "left"
      )
      .withColumn("insertTimestamp", lit(current_timestamp()))
      .withColumn("pipelineProcessedYear", lit(year(current_timestamp())))
    joinedDf
  }

  def generateMesLocationId(finalDf: DataFrame): DataFrame = {
    finalDf
      .withColumn(
        "meslocationId",
        concat(
          lit("0000"),
          lit("000"),
          lit("0"),
          format_string(
            "%04d",
            coalesce(col("meslineno").cast(IntegerType), lit(0))
          ),
          format_string(
            "%04d",
            coalesce(col("messtationno").cast(IntegerType), lit(0))
          ),
          format_string(
            "%04d",
            coalesce(col("messtationindex").cast(IntegerType), lit(0))
          ),
          format_string(
            "%01d",
            coalesce(col("mesFunctionNo").cast(IntegerType), lit(0))
          ),
          format_string(
            "%04d",
            coalesce(col("mesworkpos").cast(IntegerType), lit(0))
          ),
          format_string(
            "%04d",
            coalesce(col("mestoolpos").cast(IntegerType), lit(0))
          )
        )
      )
      .withColumn(
        "oiUniquepartId",
        substring_index(
          substring_index(col("oierrorimage"), "\\\\", -2),
          "\\\\",
          1
        )
      )
      .withColumn(
        "oiUniquepartId", {
          val normalized = regexp_replace(col("oierrorimage"), "\\\\+", "/")
          element_at(split(normalized, "/"), -2)
        }
      )
  }

  private def writeIntoTable(finalDf: DataFrame): Unit = {
    val catalog = sys.env.getOrElse("DATABRICKS_CATALOG_NAME", "")
    val schema = sys.env.getOrElse(
      "DATABRICKS_STRUCTURED_SCHEMA_NAME",
      "x_machine_raw_structured"
    )
    if (catalog.nonEmpty) spark.sql(s"USE CATALOG ${catalog}")
    if (schema.nonEmpty) spark.sql(s"USE ${schema}")

    val targetWithMes = generateMesLocationId(finalDf)
    val targetWithPlant = targetWithMes.withColumn(
      "sapPlantId",
      coalesce(col("sapPlantId"), lit(null).cast(StringType))
    )
    val deltaTarget = targetWithPlant
      .withColumnRenamed("oiHaranErrorCode", "oiErrorCode")
      .dropDuplicates()

    val destSchema = spark.table(conf.finalTableName).schema
    val destTypes = destSchema.fields.map(f => f.name -> f.dataType).toMap
    val orderedCols: Seq[org.apache.spark.sql.Column] =
      destSchema.fieldNames.toSeq.map { name =>
        if (deltaTarget.columns.contains(name)) col(name)
        else lit(null).cast(destTypes(name)).as(name)
      }
    val finalOut = deltaTarget.select(orderedCols: _*)

    val writeMode = conf.saveMode.toLowerCase match {
      case "overwrite" => "overwrite"
      case "append"    => "append"
      case other       => other
    }

    finalOut.write
      .format("delta")
      .mode(writeMode)
      .saveAsTable(conf.finalTableName)

    log.info(
      s"Delta data written into ${catalog}.${schema}.${conf.finalTableName} with mode=${writeMode}"
    )
  }

  def startProcessingBatch(): Unit = {
    log.info("pmx Viscom Xml Events Generator job started")

    val haranDf: DataFrame = getTableData(conf.haranTableName)
      .drop(col("insertTimestamp"))
      .drop(col("pipelineProcessedMonth"))
    val aoiDf: DataFrame = getTableData(conf.aoiTableName)

    val aoiDfWithoutTimestamp =
      aoiDf.dropDuplicates().drop(col("insertTimestamp"))
    aoiDfWithoutTimestamp.createOrReplaceTempView("aoi_xml_events")

    val cteDf = spark.sql("""
      SELECT oiuuid, MAX(oiWorkPartFailCount) AS wpcf
      FROM aoi_xml_events
      GROUP BY oiuuid
    """)

    val aoiDfWithoutWorkPartFailCount =
      aoiDfWithoutTimestamp.drop(col("oiWorkPartFailCount"))
    val resultDf = aoiDfWithoutWorkPartFailCount
      .join(cteDf, Seq("oiuuid"), "left")
      .withColumn("oiWorkPartFailCount", col("wpcf"))
      .drop("wpcf")
      .distinct()

    val latestHaranDfRaw: DataFrame =
      getLatestRecords(haranDf, "oiHaranErrorImage", "oiHaranInspectionTime")
    val latestAoiDfRaw: DataFrame =
      getLatestRecords(resultDf, "oiErrorImage", "oiInspectionTime")

    val aoiHasPlant = latestAoiDfRaw.columns.contains("sapPlantId")
    val haranHasPlant = latestHaranDfRaw.columns.contains("sapPlantId")
    val latestAoiDf =
      if (aoiHasPlant)
        latestAoiDfRaw.withColumnRenamed("sapPlantId", "sapPlantId_aoi")
      else latestAoiDfRaw
    val latestHaranDf =
      if (haranHasPlant)
        latestHaranDfRaw.withColumnRenamed("sapPlantId", "sapPlantId_haran")
      else latestHaranDfRaw

    val joinedDfBase: DataFrame = getJoinedDf(latestAoiDf, latestHaranDf)

    val joinedDf = joinedDfBase
      .withColumn(
        "sapPlantId",
        coalesce(
          if (aoiHasPlant) col("sapPlantId_aoi")
          else lit(null).cast(StringType),
          if (haranHasPlant) col("sapPlantId_haran")
          else lit(null).cast(StringType)
        )
      )
      .drop("sapPlantId_aoi", "sapPlantId_haran")

    writeIntoTable(joinedDf)

    log.info("pmx Viscom Xml Events Generator job completed")
  }
}

object PmxViscomXmlEventsGenerator extends Logging {

  def main(args: Array[String]): Unit = {
    try {
      val confFile: PmxViscomXmlEventsGeneratorConf =
        ConfigSource.default.loadOrThrow[PmxViscomXmlEventsGeneratorConf]
      val spark: SparkSession = SparkSession.builder().getOrCreate()

      val appId = spark.sparkContext.applicationId
      MDC.put("applicationid", appId)
      val appName = spark.sparkContext.appName
      MDC.put("applicationname", appName)

      val pmxViscomXmlEvents =
        new PmxViscomXmlEventsGenerator(spark, log, confFile)
      pmxViscomXmlEvents.startProcessingBatch()
    } catch {
      case e: RuntimeException =>
        log.error(s"Exception ${e.getMessage} $e")
        e.getStackTrace.foreach(elem => {
          log.error(elem.toString)
        })
    }
  }
}
