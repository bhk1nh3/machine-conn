/*
 * Copyright (c) 2024. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.machineconn.udfs

import com.bosch.asc.pipelines.machineconn.model.Plant
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class MachineConnUdfTest extends AnyFlatSpec with Matchers {

  private val testPlants = Seq(
    Plant("1234", "TestPlant1", "Europe/Berlin", "kfkplant01"),
    Plant("5678", "TestPlant2", "Europe/Berlin", "kfkplant02"),
    Plant("9012", "SzhP", "Asia/Shanghai", "prodszhpae")
  )

  private val getSapPlantId = MachineConnUdf.getSapPlantIdByTopic(testPlants) _

  "getSapPlantIdByTopic" should "extract sapPlantId from index 1 (typical case)" in {
    val topic = "prefix.kfkplant01.stream.machine-conn-generic.json.processed"
    getSapPlantId(topic) shouldBe "1234"
  }

  it should "extract sapPlantId from index 2 (SzhP case)" in {
    val topic =
      "kfkhwshared00.kfkhwshared00.prodszhpae.stream.machine-conn-generic.json.processed"
    getSapPlantId(topic) shouldBe "9012"
  }

  it should "prioritize index 1 over index 2 when both match" in {
    val topic =
      "prefix.kfkplant01.kfkplant02.stream.machine-conn-generic.json.processed"
    getSapPlantId(topic) shouldBe "1234"
  }

  it should "extract sapPlantId from two-part topic" in {
    val topic = "prefix.kfkplant02"
    getSapPlantId(topic) shouldBe "5678"
  }

  it should "handle empty topic parts gracefully" in {
    val topic = "prefix..prodszhpae.stream"
    getSapPlantId(topic) shouldBe "9012"
  }

  it should "throw NoSuchElementException when no match is found at any index" in {
    val topic =
      "prefix.unknown.unknown2.stream.machine-conn-generic.json.processed"
    val exception = intercept[NoSuchElementException] {
      getSapPlantId(topic)
    }
    exception.getMessage should include("could not find sapPlantId for topic")
    exception.getMessage should include("unknown")
    exception.getMessage should include("unknown2")
  }

  it should "throw NoSuchElementException for single-part topic" in {
    val topic = "singlepart"
    val exception = intercept[NoSuchElementException] {
      getSapPlantId(topic)
    }
    exception.getMessage should include("could not find sapPlantId")
  }

  it should "throw NoSuchElementException with empty topic" in {
    val topic = ""
    val exception = intercept[NoSuchElementException] {
      getSapPlantId(topic)
    }
    exception.getMessage should include("could not find sapPlantId")
  }
}
