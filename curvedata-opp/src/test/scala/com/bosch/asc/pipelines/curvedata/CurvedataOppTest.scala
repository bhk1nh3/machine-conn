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
import org.apache.spark.sql.{DataFrame, Row, SparkSession}
import org.apache.spark.sql.functions.col
import org.apache.spark.sql.types.{StructField, StructType}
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
          logInfo("Validation of inits successful - no issues found")
        case Failure(exception) =>
          logError(
            s"Validation of inits failed - issues found: ${exception.getMessage}"
          )
          throw exception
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
          throw exception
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
      val expectedRowCount = 1 // assuming there is 1 JSON file in test-data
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
    new SimpleFixture {
      val tableDF: DataFrame = spark.sql("SELECT * FROM db.opp_base")
      tableDF.show(false)
      val tableSchema: StructType = tableDF.schema

      val parsedDF: DataFrame = OppTransformation.parseSource(kafkaSourceDF)
      val nestedDF: DataFrame =
        parsedDF.transform(OppTransformation.parsedSource2Nested)

      val transformationSchema: StructType = nestedDF.schema

      transformationSchema.fields.length shouldEqual tableSchema.fields.length

      // Compare fields by name and dataType only, ignore nullable
      transformationSchema.fields.zip(tableSchema.fields).foreach {
        case (dfField, tableField) =>
          logInfo(
            s"""
               | col names: view - ${dfField.name}, table - ${tableField.name}
               | col types: view - ${dfField.dataType}, table - ${tableField.dataType}
               |""".stripMargin
          )
          assert(fieldsEqualIgnoreNullable(dfField, tableField))
      }
    }
  }

  it should "ensure the opp_measurement_series table schema matches the transformation output schema" in {
    new SimpleFixture {
      val tableDF: DataFrame =
        spark.sql("SELECT * FROM db.opp_measurement_series")
      val tableSchema: StructType = tableDF.schema
      tableDF.printSchema()

      val targetDF: DataFrame =
        OppTransformation
          .parseSource(kafkaSourceDF)
          .transform(OppTransformation.parsedSource2Nested)
          .transform(OppTransformation.nested2MeasurementSeries)

      targetDF.printSchema()

      val transformationSchema: StructType = targetDF.schema

      transformationSchema.fields.length shouldEqual tableSchema.fields.length
      // Compare fields by name and dataType only, ignore nullable
      transformationSchema.fields.zip(tableSchema.fields).foreach {
        case (dfField, tableField) =>
          assert(fieldsEqualIgnoreNullable(dfField, tableField))
      }
    }
  }

  it should "ensure the opp_process_values table schema matches the transformation output schema" in {
    new SimpleFixture {
      val tableDF: DataFrame = spark.sql("SELECT * FROM db.opp_process_values")
      val tableSchema: StructType = tableDF.schema
      tableDF.printSchema()

      val targetDF: DataFrame =
        OppTransformation
          .parseSource(kafkaSourceDF)
          .transform(OppTransformation.parsedSource2Nested)
          .transform(OppTransformation.nested2ProcessValues)

      targetDF.printSchema()

      val transformationSchema: StructType = targetDF.schema

      transformationSchema.fields.length shouldEqual tableSchema.fields.length
      // Compare fields by name and dataType only, ignore nullable
      transformationSchema.fields.zip(tableSchema.fields).foreach {
        case (dfField, tableField) =>
          assert(fieldsEqualIgnoreNullable(dfField, tableField))
      }
    }
  }

  "extract and log SPLIT values from opp_base source_custom_extension['ccsFileName']" should "show correct dmc, pam, testType, extension" in {
    new SimpleFixture {
//      import org.apache.spark.sql.functions._

      // Parse and transform the data to create opp_base view
      val parsedDF: DataFrame = OppTransformation.parseSource(kafkaSourceDF)
      val nestedDF: DataFrame = parsedDF.transform(OppTransformation.parsedSource2Nested)

      // Create temp view as opp_base for querying
      nestedDF.createOrReplaceTempView("opp_base")

      // Read from the temp view
      val tableDF: DataFrame = spark.sql("SELECT * FROM opp_base")

      logInfo(s"opp_base row count: ${tableDF.count()}")
      tableDF.show(false)
      tableDF.printSchema()

      // Use SQL with bracket notation to extract ccsFileName from source_custom_extension
      val resultDF: DataFrame = spark.sql("""
        SELECT
          source_custom_extension['ccsFileName'] as ccsFileName,
          SPLIT(source_custom_extension['ccsFileName'], '_')[0] as dmc,
          SPLIT(source_custom_extension['ccsFileName'], '_')[2] as pam,
          SPLIT(source_custom_extension['ccsFileName'], '_')[3] as testType,
          REGEXP_EXTRACT(SPLIT(source_custom_extension['ccsFileName'], '_')[4], '^([^.]+)', 1) as extension
        FROM opp_base
        WHERE source_custom_extension['ccsFileName'] IS NOT NULL
      """)

      resultDF.show(false)

      // Get the row count to verify data exists
      val rowCount: Long = resultDF.count()
      logInfo(s"Result row count: $rowCount")

      // Assert that we have at least one row
      assert(rowCount > 0, "No rows found with ccsFileName in source_custom_extension")

      val row: Row = resultDF.collect().head
      logInfo(s"filename: ${row.getString(0)}")
      logInfo(s"dmc: ${row.getString(1)}")
      logInfo(s"pam: ${row.getString(2)}")
      logInfo(s"testType: ${row.getString(3)}")
      logInfo(s"extension: ${row.getString(4)}")

      // Assert expected values
      val expected: (String, String, String, String, String) = ("00974217522100000000215025041402033s1005_20250505183433_7500_ts_xesRZi.xml.gz",
        "00974217522100000000215025041402033s1005", "7500", "ts", "xesRZi")
      row.getString(0) shouldEqual expected._1
      row.getString(1) shouldEqual expected._2
      row.getString(2) shouldEqual expected._3
      row.getString(3) shouldEqual expected._4
      row.getString(4) shouldEqual expected._5
    }
  }

  // Helper to compare StructFields ignoring nullable
  private def fieldsEqualIgnoreNullable(
                                         f1: StructField,
                                         f2: StructField
                                       ): Boolean =
    f1.name == f2.name && f1.dataType == f2.dataType
}