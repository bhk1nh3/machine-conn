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
          logInfo("Validation of transformations successful - issues found")
        case Failure(exception) =>
          println(
            s"Validation of transformations failed - issues found: ${exception.getMessage}"
          )
          fail(exception)
      }
    }
  }

  "querying the final flattened view" should "return expected results" in {
    val finalFlattenedViewDf: DataFrame = vasapiTestSpark.sql(
      "SELECT * FROM opp_base_view"
    )

    finalFlattenedViewDf.printSchema()
    finalFlattenedViewDf.show(false)

    val oppMeasurement: DataFrame = vasapiTestSpark.sql(
      "SELECT * FROM opp_measurement_series_view"
    )

    oppMeasurement.printSchema()
    oppMeasurement.show(false)

    val oppProcessIntValue: DataFrame = vasapiTestSpark.sql(
      "select * from opp_process_values_numerical_view"
    )

    oppProcessIntValue.printSchema()
    oppProcessIntValue.show(false)

    val oppProcessStringValue: DataFrame = vasapiTestSpark.sql(
      "select * from opp_process_values_string_view"
    )

    oppProcessStringValue.printSchema()
    oppProcessStringValue.show(false)

    val oppProcessValue: DataFrame = vasapiTestSpark.sql(
      "select * from opp_process_values_view"
    )

    oppProcessValue.printSchema()
    oppProcessValue.show(false)
  }

//
//  "querying process_key wise row counts" should "return non-empty counts grouped by process_key" in {
//    val processKeyCountDf: DataFrame = vasapiTestSpark.sql(
//      "SELECT process_key, COUNT(*) as row_count FROM flattened_opp_view GROUP BY process_key"
//    )
//    processKeyCountDf.printSchema()
//    processKeyCountDf.show(false)
//    // Assert that the DataFrame is not empty
//    assert(processKeyCountDf.count() > 0, "No process_key groups found in flattened_opp_view")
//    // Optionally, print the counts for review
//    println("Process key wise row counts:")
//    processKeyCountDf.collect().foreach { row =>
//      println(s"process_key: ${row.getAs[Any]("process_key")}, row_count: ${row.getAs[Any]("row_count")}")
//    }
//  }

}
