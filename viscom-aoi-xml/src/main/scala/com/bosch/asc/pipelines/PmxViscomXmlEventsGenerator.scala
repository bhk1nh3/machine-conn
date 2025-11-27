/*
 * Copyright (c) 2022-2023 Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 *  the terms of the Bosch Internal Open Source License v4
 *  which accompanies this distribution, and is available at
 *  http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines

import com.bosch.asc.vasapi.listeners.SparkStreamingListenerMDC
import org.apache.spark.internal.Logging
import org.apache.spark.sql.functions._
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.slf4j.{Logger, MDC}
import org.apache.spark.sql.expressions.Window
import pureconfig.ConfigSource
import org.apache.spark.sql.types._
import pureconfig.generic.auto._

case class PmxViscomXmlEventsGeneratorConf(
    projectRole: String,
    projectSpace: String,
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
    s"${conf.projectRole}_${conf.projectSpace}"
  )

  private lazy val targetSchema: StructType = StructType(
    Seq(
      StructField("oiUuid", StringType),
      StructField("oiHaranUuid", StringType),
      StructField("oiEventId", StringType),
      StructField("oiHaranEventId", StringType),
      StructField("oiInspectionTime", TimestampType),
      StructField("oiHaranInspectionTime", TimestampType),
      StructField("meslocationId", StringType),
      StructField("meslineno", StringType),
      StructField("mesprocessname", StringType),
      StructField("mesprocessno", IntegerType),
      StructField("messtationindex", IntegerType),
      StructField("messtationno", IntegerType),
      StructField("mestoolpos", IntegerType),
      StructField("mesFunctionNo", IntegerType),
      StructField("mesworkpos", IntegerType),
      StructField("oiUniquepartId", StringType),
      StructField("oiidentifier", StringType),
      StructField("oiHaranIdentifier", StringType),
      StructField("oiMachineID", StringType),
      StructField("oiWorkingCode", IntegerType),
      StructField("oiProgramName", StringType),
      StructField("oiWorkPartFailCount", IntegerType),
      StructField("oiProcessresult", IntegerType),
      StructField("oiHaranProcessresult", IntegerType),
      StructField("oiHaranNioBit", IntegerType),
      StructField("oiniobit", IntegerType),
      StructField("oiAck", IntegerType),
      StructField("oiCheckAllFeature", IntegerType),
      StructField("oiCheckFeature", IntegerType),
      StructField("oiCheckType", StringType),
      StructField("oiCheckValue", IntegerType),
      StructField("oiHaranErrorCode", IntegerType),
      StructField("oiErrorImage", StringType),
      StructField("oiErrorText", StringType),
      StructField("oiHaranErrorText", StringType),
      StructField("oiErrorXPosImage", IntegerType),
      StructField("oiErrorXSize", IntegerType),
      StructField("oiErrorYPosImage", IntegerType),
      StructField("oiErrorYSize", IntegerType),
      StructField("oiImageNo", IntegerType),
      StructField("oiObjectId", StringType),
      StructField("oiPackage", StringType),
      StructField("oiPinNo", IntegerType),
      StructField("oiPos", IntegerType),
      StructField("oiPosNo", StringType),
      StructField("oiScrapAck", IntegerType),
      StructField("oiSystemName", StringType),
      StructField("oiTypeNo", IntegerType),
      StructField("oiUxPosImage", IntegerType),
      StructField("oiUyPosImage", IntegerType),
      StructField("oiWindowNo", IntegerType),
      StructField("oiHaranvincamAngle", IntegerType),
      StructField("insert_timestamp", TimestampType),
      StructField("insert_year", StringType)
    )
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
        col("insert_month") >=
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
      .withColumn("insert_timestamp", lit(current_timestamp()))
      .withColumn("insert_year", lit(year(current_timestamp())))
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
  }

  private def writeIntoTable(finalDf: DataFrame): Unit = {
    val formatLower = conf.format.toLowerCase
    if (formatLower == "delta") {
      val catalog = sys.env.getOrElse("DATABRICKS_CATALOG_NAME", "")
      val schema = sys.env.getOrElse(
        "DATABRICKS_STRUCTURED_SCHEMA_NAME",
        "x_viscom_raw_structured"
      )
      if (catalog.nonEmpty) spark.sql(s"USE CATALOG ${catalog}")
      if (schema.nonEmpty) spark.sql(s"USE ${schema}")

      val targetWithMes = generateMesLocationId(finalDf)
      val targetWithPlant = targetWithMes.withColumn(
        "sap_plant_id",
        coalesce(col("sap_plant_id"), lit(null).cast(StringType))
      )
      val deltaTarget = targetWithPlant
        .withColumnRenamed("oiHaranErrorCode", "oiErrorCode")
        .dropDuplicates()

      // Align columns to destination table schema
      val destSchema = spark.table(conf.finalTableName).schema
      val destTypes =
        destSchema.fields.iterator.map(f => f.name -> f.dataType).toMap
      val orderedCols = destSchema.fieldNames.iterator.map { name =>
        if (deltaTarget.columns.contains(name)) col(name)
        else lit(null).cast(destTypes(name)).as(name)
      }.toArray
      val finalOut = deltaTarget.select(orderedCols.toIndexedSeq: _*)

      finalOut.write
        .format("delta")
        .mode("append")
        .saveAsTable(conf.finalTableName)

      log.info(
        s"Delta data appended into ${catalog}.${schema}.${conf.finalTableName} table"
      )
    } else {
      val tableIdentifier: String =
        getTableIdentifier(conf.finalTableName, "writing")
      val target_temp = generateMesLocationId(finalDf)

      val cols = scala.collection.immutable.ArraySeq
        .unsafeWrapArray(targetSchema.fieldNames)
        .map(col)
      val t = target_temp
        .select(cols: _*)
        .withColumnRenamed("oiHaranErrorCode", "oiErrorCode")
      val target = t.dropDuplicates()
      target
        .writeTo(tableIdentifier)
        .overwritePartitions()

      log.info(s"Iceberg data written into $tableIdentifier table")
    }
  }

  def startProcessingBatch(): Unit = {
    log.info("pmx Viscom Xml Events Generator job started")

    val haranDf: DataFrame = getTableData(conf.haranTableName)
      .drop(col("insert_timestamp"))
      .drop(col("insert_month"))
    val aoiDf: DataFrame = getTableData(conf.aoiTableName)

    val aoiDfWithoutTimestamp =
      aoiDf.dropDuplicates().drop(col("insert_timestamp"))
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

    val aoiHasPlant = latestAoiDfRaw.columns.contains("sap_plant_id")
    val haranHasPlant = latestHaranDfRaw.columns.contains("sap_plant_id")
    val latestAoiDf =
      if (aoiHasPlant)
        latestAoiDfRaw.withColumnRenamed("sap_plant_id", "sap_plant_id_aoi")
      else latestAoiDfRaw
    val latestHaranDf =
      if (haranHasPlant)
        latestHaranDfRaw.withColumnRenamed("sap_plant_id", "sap_plant_id_haran")
      else latestHaranDfRaw

    val joinedDfBase: DataFrame = getJoinedDf(latestAoiDf, latestHaranDf)

    val joinedDf = joinedDfBase
      .withColumn(
        "sap_plant_id",
        coalesce(
          if (aoiHasPlant) col("sap_plant_id_aoi")
          else lit(null).cast(StringType),
          if (haranHasPlant) col("sap_plant_id_haran")
          else lit(null).cast(StringType)
        )
      )
      .drop("sap_plant_id_aoi", "sap_plant_id_haran")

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
      val MDCListener = new SparkStreamingListenerMDC(spark)
      spark.streams.addListener(MDCListener)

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
