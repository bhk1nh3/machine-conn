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
    "getSapPlantIdByTopic" -> udf(
      (topic: String) => getSapPlantIdByTopic(this.metadataPlants)(topic).orNull
    )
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
    *
    * Tries to extract the kafka cluster name from the topic by splitting on
    * dots:
    *   - First tries index 1 (typical case)
    *   - Falls back to index 2 if no match is found (e.g., for SzhP topics)
    *
    * @return
    *   [[Some]] sap_plant_id for the plant if found, [[None]] otherwise (a
    *   warning is logged so unresolved topics can be investigated without
    *   failing the pipeline)
    */
  private[machineconn] def getSapPlantIdByTopic(
      plants: Seq[Plant]
  )(topic: String): Option[String] = {

    val topicParts = topic.split("\\.")

    def findPlantBySapId(index: Int): Option[String] =
      topicParts
        .lift(index)
        .flatMap { clusterName =>
          plants
            .find(_.kafkaClusterName == clusterName)
            .map { plant =>
              logDebug(
                s"found $clusterName in metadata at index $index, retrieving sapPlantId"
              )
              plant.sapPlantId
            }
        }

    val result = findPlantBySapId(1).orElse(findPlantBySapId(2))

    if (result.isEmpty) {
      val attempted = Seq(1, 2)
        .flatMap(i => topicParts.lift(i))
        .mkString("', '")
      logWarning(
        s"could not find sapPlantId for topic '$topic' (tried: '$attempted') in configuration — returning null"
      )
    }

    result
  }

}
