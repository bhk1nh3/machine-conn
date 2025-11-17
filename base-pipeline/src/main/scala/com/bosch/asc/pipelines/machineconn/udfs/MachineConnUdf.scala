package com.bosch.asc.pipelines.machineconn.udfs

import com.bosch.asc.pipelines.machineconn.conf.MetadataPlants
import com.bosch.asc.pipelines.machineconn.model.Plant
import com.bosch.asc.vasapi.udf.VasapiUDF
import org.apache.spark.internal.Logging
import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.expressions.UserDefinedFunction
import org.apache.spark.sql.functions.udf

object MachineConnUdf extends VasapiUDF with Logging {

  private val metadataPlants: Seq[Plant] =
    MetadataPlants(confResourcePath = "other/plant-metadata.conf").plants

  val udfs: Map[String, UserDefinedFunction] = Map(
    "getSapPlantIdByTopic" -> udf(getSapPlantIdByTopic(this.metadataPlants) _)
  )

  /** registers the udfs with the spark session
    * @param spark
    *   [[SparkSession]] where to register udfs
    */
  override def register()(implicit spark: SparkSession): Unit = {
    for {
      (name, udf) <- udfs
    } {
      logInfo(s"registering machineconn udf: $name")
      spark.udf.register(name, udf)
    }
  }

  /** returns a sap_plant_id based on the kafka topic.
    * @return
    *   sap_plant_id for the plant
    * @throws NoSuchElementException
    *   if timezone cannot be retried - this avoids undefined timestamp
    *   conversions
    */
  private[machineconn] def getSapPlantIdByTopic(
      plants: Seq[Plant]
  )(topic: String): String = {

    val kafkaClusterName = topic.split("\\.")(1)

    plants
      .find(_.kafkaClusterName == kafkaClusterName)
      .map {
        logDebug(s"found $kafkaClusterName in metadata, retrieving sapPlantId")
        _.sapPlantId
      }
      .getOrElse {
        throw new NoSuchElementException(
          s"could not find sapPlantId for $kafkaClusterName in configuration"
        )
      }
  }

}
