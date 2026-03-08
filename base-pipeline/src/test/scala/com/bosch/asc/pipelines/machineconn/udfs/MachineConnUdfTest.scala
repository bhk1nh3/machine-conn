package com.bosch.asc.pipelines.machineconn.udfs

import com.bosch.asc.map.utils.MapUdf
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class MachineConnUdfTest extends AnyFlatSpec with Matchers {

  private def logResult(topic: String, result: String): Unit = {
    info(s"topic   : '$topic'")
    info(s"result  : '$result'")
  }

  "getSapPlantIdByTopic" should "extract sapPlantId for SzhP plant" in {

    val topic =
      "prefix.prodszhpae.stream.machine-conn-generic.json.processed"
    val result = MapUdf.getSapPlantIdByTopic(topic)
    logResult(topic, result)
    result shouldBe "369W"
  }

  it should "extract sapPlantId for NhP plant" in {

    val topic =
      "prefix.prodnhpae.stream.machine-conn-generic.json.processed"
    val result = MapUdf.getSapPlantIdByTopic(topic)
    logResult(topic, result)
    result shouldBe "1760"
  }

  it should "extract sapPlantId for HtvP plant" in {

    val topic =
      "prefix.prodhtvpae.stream.machine-conn-generic.json.processed"
    val result = MapUdf.getSapPlantIdByTopic(topic)
    logResult(topic, result)
    result shouldBe "6580"
  }

  it should "throw exception when kafka cluster is unknown" in {
    val topic =
      "prefix.unknowncluster.stream.machine-conn-generic.json.processed"

    info(s"topic   : '$topic'")
    info("result  : cluster not found")
    assertThrows[NoSuchElementException] {
      MapUdf.getSapPlantIdByTopic(topic)
    }
  }

  it should "throw exception for invalid topic format" in {

    val topic = "invalidtopic"
    info(s"topic   : '$topic'")
    info("result  : invalid topic format")
    assertThrows[ArrayIndexOutOfBoundsException] {
      MapUdf.getSapPlantIdByTopic(topic)
    }
  }
}
