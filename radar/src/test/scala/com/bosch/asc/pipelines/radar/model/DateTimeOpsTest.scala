/*
 * Copyright (c) 2026. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.radar.model

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class DateTimeOpsTest extends AnyFlatSpec with Matchers {

  "dateRangeUtc" should "return correct epoch milliseconds for valid date range" in {
    val (start, end) =
      DateTimeOps.dateRangeUtc("2025-01-01", "2025-01-31")
    start shouldBe 1735689600000L
    end shouldBe 1738367999000L
  }

  "dateRangeUtc" should "throw an exception for invalid date format" in {
    a[IllegalArgumentException] should be thrownBy {
      DateTimeOps.dateRangeUtc("invalid-date", "2025-01-20")
    }
  }

  "normalizeToDateFormat" should "return normalized date for valid input" in {
    DateTimeOps.normalizeToDateFormat("2025-01-01") shouldBe "2025-01-01"
  }

  "normalizeToDateFormat" should "throw an exception for invalid date format" in {
    a[IllegalArgumentException] should be thrownBy {
      DateTimeOps.normalizeToDateFormat("invalid-date")
    }
  }

  "normalizeToDateFormat" should "throw an exception for any other date format than yyyy-mm-dd" in {
    val ex = intercept[IllegalArgumentException] {
      DateTimeOps.normalizeToDateFormat("2025-1-1")
    }
    ex.getMessage should include("Invalid date format")
  }

}
