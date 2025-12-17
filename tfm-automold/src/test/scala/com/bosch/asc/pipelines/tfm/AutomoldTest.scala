/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.tfm

import com.bosch.asc.vasapi.testing.{VasapiSparkSessionHelper, VasapiValidator}
import com.bosch.asc.vasapi.{Pipeline, Vasapi}
import com.holdenkarau.spark.testing.DataFrameSuiteBase
import org.apache.spark.internal.Logging
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.{BeforeAndAfter, BeforeAndAfterAll}

import scala.util.{Failure, Success}

object AutomoldTest
    extends AnyFlatSpec
    with Matchers
    with BeforeAndAfter
    with BeforeAndAfterAll
    with VasapiSparkSessionHelper
    with DataFrameSuiteBase
    with Logging {

  // use shared VasapiSparkSessionHelper setup
  override implicit lazy val spark: SparkSession = vasapiTestSpark

  /** clean up to guarantee idempotent test runs register db and udfs, so that
    * pipeline validation succeeds
    */
  override def beforeAll(): Unit = {
    setupTestSparkSession()
    dropAllTablesAndViews()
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
      Some("test-conf/MAP.test.automold.application.conf")
    )

    // create a validator object used for executing tests
    val confValidator: VasapiValidator = VasapiValidator(
      vasapiConfig = vasapiObj,
      replaceSources = Map(
        "landing_source_parameterchange" -> "test-data/"
      )
    )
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

  ("querying the source" should "return a df with one row") in {
    val sourceDF: DataFrame =
      spark.sql("SELECT * FROM landing_source_parameterchange")
    sourceDF.count() should be(1)
  }
}
