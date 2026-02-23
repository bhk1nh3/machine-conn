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

class ReprocessingSourceTest extends AnyFlatSpec with Matchers {

  "getDateParams" should "return input dates unchanged for Archive source" in {
    ReprocessingSource.Archive
      .getDateParams(
        "2025-01-01",
        "2025-01-02"
      )
      .get shouldBe ("2025-01-01", "2025-01-02")
  }

  "configFileName" should "return correct config file for Archive source" in {
    ReprocessingSource.Archive.configFileName shouldBe "map-radar-pipeline/historic-process.archive-source.application.conf"
  }

}
