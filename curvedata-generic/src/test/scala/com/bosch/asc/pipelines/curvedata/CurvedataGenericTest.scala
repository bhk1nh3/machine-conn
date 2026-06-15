/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */
package com.bosch.asc.pipelines.curvedata

import com.bosch.asc.vasapi.testing.{VasapiSparkSessionHelper, VasapiValidator}
import com.bosch.asc.vasapi.{Pipeline, Vasapi}
import org.apache.spark.internal.Logging
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.{BeforeAndAfterAll, BeforeAndAfterEach}

import scala.util.{Failure, Success}

class CurvedataGenericTest
    extends AnyFlatSpec
    with Matchers
    with BeforeAndAfterAll
    with BeforeAndAfterEach
    with VasapiSparkSessionHelper
    with Logging {

  implicit lazy val spark: SparkSession = SparkSession
    .builder()
    .master("local[*]")
    .config(
      "spark.sql.catalog.spark_catalog",
      "org.apache.iceberg.spark.SparkSessionCatalog"
    )
    .config("spark.sql.catalog.spark_catalog.type", "hive")
    .enableHiveSupport()
    .getOrCreate()

  override def beforeAll(): Unit = {
    super.beforeAll()
  }

  override def afterAll(): Unit = {
    super.afterAll()
  }

  trait pipelineConf {
    val vasapiObj: Vasapi = Pipeline.readVasapiConfig(
      Some("test-conf/test.curvedata.application.conf")
    )
  }

  ("template validation" should "check whether the pipeline is correctly set up") in {
    new pipelineConf {

      val confValidator: VasapiValidator = VasapiValidator(
        vasapiConfig = vasapiObj,
        replaceSources = Map(
          "curvedata_kafka_source" -> "test-data/"
        )
      )

      confValidator.validateInits() match {
        case Success(_) =>
          logInfo("Validation of inits successful")
        case Failure(exception) =>
          logInfo(
            s"Validation of inits failed - issues found:  ${exception.getMessage}"
          )
          fail(exception)
      }

      confValidator.validateTransformations() match {
        case Success(_) =>
          logInfo("Validation of transformations successful")
        case Failure(exception) =>
          println(
            s"Validation of transformations failed - issues found: ${exception.getMessage}"
          )
          fail(exception)
      }

    }
  }

  ("querying the source" should "return a df with one row") in {
    val sourceDF: DataFrame = spark.sql("SELECT * FROM curvedata_kafka_source")
    sourceDF.count() should be(1)
  }

}
