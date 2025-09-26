/*
 * Copyright (c) 2024. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.curvedata

import com.bosch.asc.pipelines.curvedata.udfs.CurveDataGenericUdf
import com.bosch.asc.vasapi.testing.{VasapiSparkSessionHelper, VasapiValidator}
import com.bosch.asc.vasapi.{Pipeline, Vasapi}
import com.holdenkarau.spark.testing.DataFrameSuiteBase
import org.apache.spark.internal.Logging
import org.apache.spark.sql.SparkSession
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.{BeforeAndAfter, BeforeAndAfterAll}

import scala.util.{Failure, Success}

/** Test class for running MWSxml on MAP - Manufacturing Analytics Platform
  * using Delta Lake.
  *
  * Loads a test configuration and validates the pipeline (initial setup like
  * table creation and transformation sequence). Uses the [[VasapiValidator]]
  * mechanism for testing.
  */
class CurvedataGenericMapTest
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

    // make sure the test database exists before attempting to register tables
    vasapiTestSpark.sql("CREATE DATABASE IF NOT EXISTS db")

    // register all udfs so that spark can parse the pipeline
    CurveDataGenericUdf.register()
  }

  /** clean up after all tests
    */
  override def afterAll(): Unit = {
    localDirCleanup()
    cleanUpSparkSession()
  }

  /** fixture re-used across multiple tests
    */
  trait MapPipelineConf {
    // load pipeline config used for tests
    val vasapiObj: Vasapi = Pipeline.readVasapiConfig(
      Some("test-conf/MAP.test.machineconn.application.conf")
    )

    // create a validator object used for executing tests
    val confValidator: VasapiValidator = VasapiValidator(
      vasapiConfig = vasapiObj,
      replaceSources = Map("curvedata_kafka_source" -> "test-data/")
    )
  }

  ("MAP template validation" should "validate the pipeline's init statements") in {
    new MapPipelineConf {

      confValidator.validateInits() match {
        case Success(_) =>
          logInfo("Validation of inits successful - issues not found")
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
}
