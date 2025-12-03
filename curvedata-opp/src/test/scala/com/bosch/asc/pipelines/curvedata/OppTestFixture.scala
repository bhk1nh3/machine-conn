package com.bosch.asc.pipelines.curvedata

import org.apache.spark.sql.functions.current_timestamp
import org.apache.spark.sql.{DataFrame, SparkSession}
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
    val rows = files.zipWithIndex.map { case (file, idx) =>
      val jsonString = Using(Source.fromFile(file)) { source =>
        source.getLines().mkString("")
      }.get

      (jsonString, idx.toLong, 0L, "opp-test-topic")
    }.toSeq

    import spark.implicits._

    rows
      .toDF("value", "offset", "partition", "topic")
      .withColumn("timestamp", current_timestamp())
  }
}
