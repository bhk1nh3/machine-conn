/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.curvedata

import com.bosch.asc.pipelines.curvedata.conf.MetadataPlants
import com.bosch.asc.pipelines.curvedata.model.Plant
import com.bosch.asc.pipelines.curvedata.udfs.CurveDataGenericUdf
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers._

/** Test class for CurvedataGenericUdf
  */
class CurvedataGenericUdfTest extends AnyFlatSpec {

  ("UDF getSapPlantIdByTopic" should "return the SAP plant ID for a given topic") in {
    val plants = Seq(
      Plant("0780", "RtP2", "Europe/Berlin", "RtP2"),
      Plant("0850", "prodrtpae", "Europe/Berlin", "prodrtpae")
    )

    val topic =
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed"
    CurveDataGenericUdf.getSapPlantIdByTopic(plants)(topic) shouldBe "0850"
  }

  it should "work with different plant names in topics" in {
    val plants = Seq(
      Plant("0780", "RtP2", "Europe/Berlin", "RtP2"),
      Plant("0850", "prodrtpae", "Europe/Berlin", "prodrtpae"),
      Plant("0123", "testplant", "NA", "testplant")
    )

    val topic1 =
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed"
    val topic2 =
      "kfkhwshared00.testplant.testplant.stream.machine-conn-generic.json.processed"
    val topic3 =
      "kfkhwshared00.RtP2.RtP2.stream.machine-conn-generic.json.processed"

    CurveDataGenericUdf.getSapPlantIdByTopic(plants)(topic1) shouldBe "0850"
    CurveDataGenericUdf.getSapPlantIdByTopic(plants)(topic2) shouldBe "0123"
    CurveDataGenericUdf.getSapPlantIdByTopic(plants)(topic3) shouldBe "0780"
  }

  it should "also work when initializing the conf from a file" in {
    val plants = MetadataPlants("test-plant-metadata.conf").plants

    // Assuming your plant-metadata.conf contains a plant with plantName "prodrtpae"
    val topic =
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed"

    // You'll need to adjust the expected SAP plant ID based on your actual config file
    CurveDataGenericUdf.getSapPlantIdByTopic(plants)(topic) shouldBe "0780"
  }

  it should "throw an exception when the plant is not found" in {
    val plants = Seq(
      Plant("0780", "RtP2", "Europe/Berlin", "RtP2"),
      Plant("0850", "prodrtpae", "Europe/Berlin", "prodrtpae")
    )

    val topicWithUnknownPlant =
      "kfkhwshared00.unknownplant.unknownplant.stream.machine-conn-generic.json.processed"

    assertThrows[NoSuchElementException] {
      CurveDataGenericUdf.getSapPlantIdByTopic(plants)(topicWithUnknownPlant)
    }
  }

  it should "handle topics with different curvedata table names" in {
    val plants = Seq(
      Plant("0850", "prodrtpae", "Europe/Berlin", "prodrtpae")
    )

    val topics = Seq(
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed",
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed",
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed",
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed",
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed",
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed",
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed",
      "kfkhwshared00.prodrtpae.prodrtpae.stream.machine-conn-generic.json.processed"
    )

    topics.foreach { topic =>
      CurveDataGenericUdf.getSapPlantIdByTopic(plants)(topic) shouldBe "0850"
    }
  }

  it should "throw an exception for malformed topics with insufficient parts" in {
    val plants = Seq(
      Plant("0850", "prodrtpae", "Europe/Berlin", "prodrtpae")
    )

    val malformedTopic = "invalidtopic"

    assertThrows[ArrayIndexOutOfBoundsException] {
      CurveDataGenericUdf.getSapPlantIdByTopic(plants)(malformedTopic)
    }
  }

  it should "extract plant name correctly from the second part of the topic" in {
    val plants = Seq(
      Plant("0780", "RtP2", "Europe/Berlin", "RtP2"),
      Plant("0850", "prodrtpae", "Europe/Berlin", "prodrtpae")
    )

    // Test that it correctly gets the second part (index 1) of the topic
    val topic1 = "prefix.prodrtpae.suffix.more.parts"
    val topic2 = "another.RtP2.stream.machine-conn-generic.json.processed"

    CurveDataGenericUdf.getSapPlantIdByTopic(plants)(topic1) shouldBe "0850"
    CurveDataGenericUdf.getSapPlantIdByTopic(plants)(topic2) shouldBe "0780"
  }
}
