package com.bosch.asc.pipelines.machineconn.udfs

import com.bosch.asc.pipelines.machineconn.conf.MetadataPlants
import com.bosch.asc.pipelines.machineconn.model.Plant
import com.bosch.asc.vasapi.udf.VasapiUDF
import org.apache.commons.io.IOUtils
import org.apache.spark.internal.Logging
import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.expressions.UserDefinedFunction
import org.apache.spark.sql.functions.udf
import org.everit.json.schema.loader.SchemaLoader
import org.json.{JSONObject, JSONTokener}
import org.everit.json.schema.{ValidationException, Schema => EveritSchema}

import scala.util.{Failure, Success, Try}

object MachineConnUdf extends VasapiUDF with Logging {

  private val metadataPlants: Seq[Plant] =
    MetadataPlants(confResourcePath = "other/plant-metadata.conf").plants

  val udfs: Map[String, UserDefinedFunction] = Map(
    "getSapPlantIdByTopic" -> udf(getSapPlantIdByTopic(this.metadataPlants) _),
    "validateJsonToString" -> udf(validateJsonToString _)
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

  /** Validates a JSON string against a specified JSON schema and returns a
   * result as a string.
   *
   * This function reads the JSON schema from the specified file, validates the
   * given JSON string against the schema, and logs the validation result.
   *
   * @param jsonString
   *   The JSON string to be validated.
   * @param jsonSchemaFile
   *   The path to the JSON schema file in the local filesystem.
   *   - If the validation succeeds, it returns the string "success".
   *   - If a `ValidationException` is thrown, it logs a warning indicating
   *     that the schema validation failed, retrieves the error details in JSON
   *     format from the exception, and returns these details as a string.
   *   - For any other exceptions, it logs a generic warning and returns the
   *     exception's string representation.
   *
   * @param jsonString
   *   the JSON string to validate
   * @param jsonSchemaFile
   *   the file path of the JSON schema to use for validation
   * @return
   *   "success" if validation passes; otherwise, the error message detailing
   *   why validation failed
   */
  private[machineconn] def validateJsonToString(
                                         jsonString: String,
                                         jsonSchemaFile: String
                                       ): String = {
    Try {
      val schemaStream  = getClass.getResourceAsStream(s"/schema/$jsonSchemaFile")
      val schemaString = IOUtils.toString(schemaStream, "UTF-8")
      val jsonSchema = new JSONObject(new JSONTokener(schemaString))
      val jsonObject = new JSONObject(new JSONTokener(jsonString))
      val schema: EveritSchema = SchemaLoader.load(jsonSchema)
      logDebug(
        s"Attempting schema validation for json Obj: ${jsonObject.toString()}"
      )
      schema.validate(jsonObject)
    } match {
      case Success(_) => "success"
      case Failure(ex: ValidationException) =>
        val errorMsg: String = ex.toJSON.toString()
        logWarning(
          "schema validation did not pass for json Obj"
        )
        errorMsg
      case Failure(ex) =>
        val errorMsg: String =
          "schema validation did not pass due to an unexpected problem"
        logWarning(errorMsg)
        ex.toString()
    }
  }

}
