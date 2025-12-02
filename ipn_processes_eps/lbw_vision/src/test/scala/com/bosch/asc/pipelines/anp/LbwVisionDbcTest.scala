/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.ipn_processes_eps

import com.bosch.asc.pipelines.machineconn.udfs.MachineConnUdf
import com.bosch.asc.vasapi.{Pipeline, Vasapi}
import com.bosch.asc.vasapi.testing.{VasapiSparkSessionHelper, VasapiValidator}
import com.holdenkarau.spark.testing.DataFrameSuiteBase
import org.apache.spark.internal.Logging
import org.apache.spark.sql.SparkSession
import org.scalatest.{BeforeAndAfter, BeforeAndAfterAll}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.must.Matchers

import scala.util.{Failure, Success}

class LbwVisionDbcTest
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

    MachineConnUdf.register()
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
      Some("conf/test.transformation.application.conf")
    )

    // create a validator object used for executing tests
    val confValidator: VasapiValidator = VasapiValidator(
      vasapiConfig = vasapiObj,
      replaceSources = Map("landing_source" -> "test-data/")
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

  it should "contain data in the final view" in {
    // TODO: feature/PJASC-15519
    // spark.sql("SELECT * FROM finalView").show(50)
  }
}
