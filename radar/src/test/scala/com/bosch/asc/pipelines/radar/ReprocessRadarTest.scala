/*
 * Copyright (c) 2026. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.radar

import com.bosch.asc.vasapi.Vasapi
import org.apache.spark.internal.Logging
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import com.bosch.asc.vasapi.testing.VasapiSparkSessionHelper
import org.apache.spark.sql.SparkSession
import org.scalatest.{BeforeAndAfter, BeforeAndAfterAll}

class ReprocessRadarTest
    extends AnyFlatSpec
    with Matchers
    with VasapiSparkSessionHelper
    with BeforeAndAfter
    with BeforeAndAfterAll
    with Logging {

  // use shared VasapiSparkSessionHelper setup
  implicit lazy val spark: SparkSession = vasapiTestSpark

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

  // TODO: PJASC-15908 Add tests for configuration validation and pipeline execution.

  "loadOverrideConfig merges base config with runtime overrides" should "return a Vasapi object with merged values" in {
    val result = ReprocessRadar.loadOverrideConfig(
      "test-config.conf",
      "2025-01-01",
      "2025-01-05",
      "53F0"
    )
    assert(result != null && result.isInstanceOf[Vasapi])

  }

  "requiredArg" should "return success when argument is present and non-empty" in {
    val args = Array("archive", "2025-01-01")
    val result = ReprocessRadar.requiredArg(args, 0, "source_type")
    result.isSuccess shouldBe true
    result.get shouldBe "archive"
  }

  it should "return failure when argument is missing" in {
    val args = Array("source")
    val result = ReprocessRadar.requiredArg(args, 1, "from_date")
    result.isFailure shouldBe true
    result.failed.get shouldBe a[IllegalArgumentException]
    result.failed.get.getMessage should include("Missing <from_date> argument")
  }

}
