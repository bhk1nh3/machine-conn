/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

/*package com.bosch.asc.pipelines.curvedata

import org.apache.spark.sql.functions.current_timestamp
import org.apache.spark.sql.types.{
  LongType,
  StringType,
  StructField,
  StructType
}
import org.apache.spark.sql.{DataFrame, Row, SparkSession}
import scala.io.Source
import scala.util.Using

object OppTestFixture {

  /** Creates a DataFrame simulating Kafka source data with test JSON from
    * resources. Creates one row per JSON file found in the test-data directory.
    *
    * @param spark
    *   Implicit SparkSession
    * @return
    *   DataFrame with Kafka-like schema (value, offset, partition, topic,
    *   timestamp)
    */
  def createKafkaSourceDF(
      resourcePath: String
  )(implicit spark: SparkSession): DataFrame = {

    // Get all JSON files from test-data directory
    val testDataFiles = getClass.getClassLoader
      .getResource(resourcePath)
      .toURI
      .getPath

    val files = new java.io.File(testDataFiles)
      .listFiles()
      .filter(_.getName.endsWith(".json"))
      .sorted

    // Create one row per file with proper resource management
    val rows = files.zipWithIndex
      .map { case (file, idx) =>
        val jsonString = Using(Source.fromFile(file)) { source =>
          source.getLines().mkString("")
        }.get

        (jsonString, idx.toLong, 0L, "opp-test-topic")
      }
      .toSeq
      .map { case (v, o, p, t) =>
        Row(v, o, p, t)
      }

    val kafkaSchema = StructType(
      Seq(
        StructField("value", StringType, nullable = true),
        StructField("offset", LongType, nullable = true),
        StructField("partition", LongType, nullable = true),
        StructField("topic", StringType, nullable = true)
      )
    )

    spark
      .createDataFrame(
        spark.sparkContext.parallelize(rows),
        kafkaSchema
      )
      .withColumn("timestamp", current_timestamp())
  }
}*/
