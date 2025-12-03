/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.curvedata

import com.bosch.asc.pipelines.machineconn.udfs.MachineConnUdf
import com.bosch.asc.vasapi.testing.{VasapiSparkSessionHelper, VasapiValidator}
import com.bosch.asc.vasapi.{Pipeline, Vasapi}
import com.holdenkarau.spark.testing.DataFrameSuiteBase
import org.apache.spark.internal.Logging
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions.col
import org.apache.spark.sql.types.StructType
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.{BeforeAndAfter, BeforeAndAfterAll}

import scala.util.{Failure, Success}

class CurvedataOppTest
  extends AnyFlatSpec
    with Matchers
    with BeforeAndAfter
    with BeforeAndAfterAll
    with VasapiSparkSessionHelper
    with DataFrameSuiteBase
    with Logging {

  // use shared VasapiSparkSessionHelper setup
  override val withDelta: Boolean = true
  override implicit lazy val spark: SparkSession = vasapiTestSpark

  /** clean up to guarantee idempotent test runs register db and udfs, so that
   * pipeline validation succeeds
   */
  override def beforeAll(): Unit = {
    setupTestSparkSession()
    dropAllTablesAndViews()

    MachineConnUdf.register()

    // make sure the test database exists before attempting to register tables
    vasapiTestSpark.sql("CREATE DATABASE IF NOT EXISTS db").show()
  }

  /** fixture re-used across multiple tests
   */
  trait MapPipelineConf {
    // load pipeline config used for tests
    val vasapiObj: Vasapi = Pipeline.readVasapiConfig(
      Some("conf/test.opp.application.conf")
    )

    // create a validator object used for executing tests
    val confValidator: VasapiValidator = VasapiValidator(
      vasapiConfig = vasapiObj,
      replaceSources = Map("opp_kafka_source" -> "test-data/"),
      headers = Option(Map("plant_sap_id" -> "0850"))
    )
  }

  trait SimpleFixture {
    val kafkaSourceDF: DataFrame = OppTestFixture.createKafkaSourceDF(
      "test-data/"
    )
  }

  ("MAP template validation" should "validate the pipeline's init statements") in {
    new MapPipelineConf {

      confValidator.validateInits() match {
        case Success(_) =>
          logInfo("Validation of inits successful - issues found")
        case Failure(exception) =>
          logError(
            s"Validation of inits failed - issues found: ${exception.getMessage}"
          )
          fail(exception)
      }
    }
  }

  it should "validate the transformation sequence" in {
    new MapPipelineConf {
      confValidator.validateTransformations() match {
        case Success(_) =>
          logInfo("Validation of transformations successful - no issues found")
        case Failure(exception) =>
          logError(
            s"Validation of transformations failed - issues found: ${exception.getMessage}"
          )
          fail(exception)
      }
    }
  }

  "loading test data with the fixture" should "create a DataFrame with expected schema and data" in {
    new SimpleFixture {
      kafkaSourceDF.printSchema()
      kafkaSourceDF.show(false)

      // Validate schema
      val expectedSchema =
        List("value", "offset", "partition", "topic", "timestamp")
      val actualSchema: Seq[String] = kafkaSourceDF.columns.toList

      actualSchema should contain theSameElementsAs expectedSchema

      // Validate data count
      val expectedRowCount = 1 // assuming there are 3 JSON files in test-data
      val actualRowCount: Long = kafkaSourceDF.count()

      actualRowCount shouldEqual expectedRowCount
    }
  }

  "parsing the source" should "work" in {
    new SimpleFixture {
      kafkaSourceDF.createOrReplaceTempView("opp_kafka_source")

      val parsedDF: DataFrame =
        OppTransformation.rawSource2ParsedView("opp_kafka_source")
      parsedDF.printSchema()

      parsedDF.schema.names should contain allOf ("header", "body")
    }
  }

  "transforming parsed to nested" should "work" in {
    new SimpleFixture {

      val parsedDF: DataFrame = OppTransformation.parseSource(kafkaSourceDF)
      val nestedDF: DataFrame =
        parsedDF.transform(OppTransformation.parsedSource2Nested)
      nestedDF.printSchema()

      nestedDF.schema.names should contain allOf ("measurements_array", "process_values_array")
    }
  }

  "transforming nested to measurement series" should "work" in {
    new SimpleFixture {

      import spark.implicits._

      val parsedDF: DataFrame = OppTransformation.parseSource(kafkaSourceDF)
      val nestedDF: DataFrame =
        parsedDF.transform(OppTransformation.parsedSource2Nested)
      val measurementSeriesDF: DataFrame =
        nestedDF.transform(OppTransformation.nested2MeasurementSeries)
      measurementSeriesDF.printSchema()

      measurementSeriesDF.select(col("series_name")).show(false)

      val expectedDF: DataFrame =
        Seq("VA_6060_MMIC1_RXBAL_PHASEDIFF", "VA_6069_KIDX_SPEC").toDF(
          "series_name"
        )

      assertDataFrameEquals(
        expectedDF,
        measurementSeriesDF.select(col("series_name"))
      )

      measurementSeriesDF.schema.names should contain("series_name")
    }
  }

  "transforming nested to process values" should "work" in {
    new SimpleFixture {

      import org.apache.spark.sql.types.{
        StructType,
        StructField,
        StringType,
        DoubleType
      }
      import org.apache.spark.sql.Row

      val parsedDF: DataFrame = OppTransformation.parseSource(kafkaSourceDF)
      val nestedDF: DataFrame =
        parsedDF.transform(OppTransformation.parsedSource2Nested)
      val processValuesDF: DataFrame =
        nestedDF.transform(OppTransformation.nested2ProcessValues)

      processValuesDF.printSchema()

      val processValues: DataFrame = processValuesDF.select(
        col("process_value_name"),
        col("process_value_double"),
        col("process_value_string")
      )
      processValues.show()

      val expectedSchema = StructType(
        Seq(
          StructField("process_value_name", StringType, nullable = true),
          StructField("process_value_double", DoubleType, nullable = true),
          StructField("process_value_string", StringType, nullable = true)
        )
      )

      val expectedDF: DataFrame = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(
            Row("VA_0000_BLINDNESS_NREF_A", 0.0, null),
            Row("VA_5001_PCHV", 13.0, null),
            Row("VA_6070_NUM_DET", 2.0, null),
            Row("ADAPTER_VAR_CCS", null, "R5PREM_001"),
            Row("DMC_GUT", null, "00974217522100000000215025041402033S1005"),
            Row("TIMESTAMP", null, "2025-05-05 18:34:33")
          )
        ),
        expectedSchema
      )

      assertDataFrameEquals(
        expectedDF,
        processValues
      )

      processValues.schema.names should contain("process_value_name")
    }
  }

  ("the final view for opp_base" should "match with its create table statement") in {
    val viewSchema: StructType = spark.sql("SELECT * FROM opp_base_view").schema
    val tableSchema: StructType = spark.sql("SELECT * FROM db.opp_base").schema

    // Debug: Print schemas to see differences
    logInfo("=== OPP_BASE VIEW SCHEMA ===")
    viewSchema.fields.foreach(f => logInfo(s"  ${f.name}: ${f.dataType}"))

    logInfo("=== OPP_BASE TABLE SCHEMA ===")
    tableSchema.fields.foreach(f => logInfo(s"  ${f.name}: ${f.dataType}"))

    // Check if field counts match
    if (viewSchema.fields.length != tableSchema.fields.length) {
      logError(s"Schema field count mismatch: view has ${viewSchema.fields.length} fields, table has ${tableSchema.fields.length} fields")
    }

    // Find mismatched fields
    viewSchema.fields.zip(tableSchema.fields).zipWithIndex.foreach {
      case ((viewField, tableField), idx) =>
        if (viewField.name != tableField.name) {
          logError(s"Field name mismatch at index $idx: view='${viewField.name}', table='${tableField.name}'")
        }
        if (viewField.dataType != tableField.dataType) {
          logError(s"Field type mismatch for '${viewField.name}': view=${viewField.dataType}, table=${tableField.dataType}")
        }
    }

    // make sure the data to be written into the table exactly matches the table schema
    // to avoid exceptions or silent schema mismatches
    assert(
      viewSchema.fields.zip(tableSchema.fields).forall {
        case (viewField, tableField) =>
          viewField.name == tableField.name &&
            viewField.dataType == tableField.dataType
      }
    )
  }

  ("the final view for opp_measurement_series" should "match with its create table statement") in {
    val viewSchema: StructType = spark.sql("SELECT * FROM opp_measurement_series_view").schema
    val tableSchema: StructType = spark.sql("SELECT * FROM db.opp_measurement_series").schema

    // Debug output
    logInfo("=== OPP_MEASUREMENT_SERIES VIEW SCHEMA ===")
    viewSchema.fields.foreach(f => logInfo(s"  ${f.name}: ${f.dataType}"))

    logInfo("=== OPP_MEASUREMENT_SERIES TABLE SCHEMA ===")
    tableSchema.fields.foreach(f => logInfo(s"  ${f.name}: ${f.dataType}"))

    if (viewSchema.fields.length != tableSchema.fields.length) {
      logError(s"Schema field count mismatch: view has ${viewSchema.fields.length} fields, table has ${tableSchema.fields.length} fields")
    }

    viewSchema.fields.zip(tableSchema.fields).zipWithIndex.foreach {
      case ((viewField, tableField), idx) =>
        if (viewField.name != tableField.name) {
          logError(s"Field name mismatch at index $idx: view='${viewField.name}', table='${tableField.name}'")
        }
        if (viewField.dataType != tableField.dataType) {
          logError(s"Field type mismatch for '${viewField.name}': view=${viewField.dataType}, table=${tableField.dataType}")
        }
    }

    assert(
      viewSchema.fields.zip(tableSchema.fields).forall {
        case (viewField, tableField) =>
          viewField.name == tableField.name &&
            viewField.dataType == tableField.dataType
      }
    )
  }

  ("the final view for opp_process_values" should "match with its create table statement") in {
    val viewSchema: StructType = spark.sql("SELECT * FROM opp_process_values_view").schema
    val tableSchema: StructType = spark.sql("SELECT * FROM db.opp_process_values").schema

    // Debug output
    logInfo("=== OPP_PROCESS_VALUES VIEW SCHEMA ===")
    viewSchema.fields.foreach(f => logInfo(s"  ${f.name}: ${f.dataType}"))

    logInfo("=== OPP_PROCESS_VALUES TABLE SCHEMA ===")
    tableSchema.fields.foreach(f => logInfo(s"  ${f.name}: ${f.dataType}"))

    if (viewSchema.fields.length != tableSchema.fields.length) {
      logError(s"Schema field count mismatch: view has ${viewSchema.fields.length} fields, table has ${tableSchema.fields.length} fields")
    }

    viewSchema.fields.zip(tableSchema.fields).zipWithIndex.foreach {
      case ((viewField, tableField), idx) =>
        if (viewField.name != tableField.name) {
          logError(s"Field name mismatch at index $idx: view='${viewField.name}', table='${tableField.name}'")
        }
        if (viewField.dataType != tableField.dataType) {
          logError(s"Field type mismatch for '${viewField.name}': view=${viewField.dataType}, table=${tableField.dataType}")
        }
    }

    assert(
      viewSchema.fields.zip(tableSchema.fields).forall {
        case (viewField, tableField) =>
          viewField.name == tableField.name &&
            viewField.dataType == tableField.dataType
      }
    )
  }
}