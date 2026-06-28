/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.curvedata

import com.bosch.asc.pipelines.curvedata.model.OppSparkSchema
import org.apache.spark.sql.functions._
import org.apache.spark.sql.types.{MapType, StringType}
import org.apache.spark.sql.{DataFrame, SparkSession, functions}

/** Object containing transformation functions for OPP data processing.
  *
  * Currently not used, can be utilized for modularizing transformations instead
  * of vasapi SQL templates.
  */
object OppTransformation {

  /** a collection of base fields added to all views that serve as basis for
    * tables. This ensures a consistent set of fields across all user-facing
    * tables, to used for selection, joins and aggregation criteria.
    */
  private[curvedata] val baseFields = Seq(
    "reference_id",
    "uniquepart_id",
    "external_id",
    "location_area",
    "process_prefix",
    "location_fu_no",
    "location_line_no",
    "process_number",
    "product",
    "location_stat_idx",
    "location_stat_no",
    "location_tool_pos",
    "location_work_pos",
    "message_name",
    "process_type_id",
    "process_result",
    "process_start_timestamp",
    "process_end_timestamp",
    "program_id",
    "program_name",
    "program_last_changed_timestamp",
    "type_number",
    "type_variant",
    "type_version",
    "batch",
    "result_code",
    "processing_code"
  )

  /** a collection of tail fields added to all views that serve as basis for
    * tables. This ensures a consistent set of fields across all user-facing
    * tables, to used for selection, joins and aggregation criteria.
    */
  private[curvedata] val tailFields = Seq(
    "source_custom_extension",
    "sap_plant_id",
    "pipeline_processed_date"
  )

  /** Parses the source DataFrame containing raw OPP messages in JSON format.
    * Extracts the 'header' and 'body' fields into separate columns.
    *
    * @param df
    *   Input DataFrame with raw OPP messages
    * @return
    *   transformed [[DataFrame]]
    */
  def parseSource(df: DataFrame): DataFrame = {
    df
      .select(
        from_json(
          col("value").cast("string"),
          OppSparkSchema.fullSchema
        ).alias("parsed"),
        col("offset"),
        col("partition"),
        col("topic"),
        col("timestamp")
      )
      .withColumns(
        Map(
          "header" -> col("parsed.header"),
          "body" -> col("parsed.body")
        )
      )
      .drop(
        col("parsed")
      )
  }

  /** Selects everything from a source that is available in the current
    * SparkContext by name (i.e. a temp view, table or DataFrame). Then passes
    * it through the parseSource transformation.
    * @param sourceName
    *   temp view / table / DataFrame name of the raw source
    * @param spark
    *   implicit [[SparkSession]]
    */
  def rawSource2ParsedView(
      sourceName: String
  )(implicit spark: SparkSession): DataFrame = {

    spark
      .sql(s"SELECT * FROM $sourceName")
      .transform(OppTransformation.parseSource)
  }

  def parsedSource2Nested(parsedDF: DataFrame): DataFrame = {
    parsedDF
      .select(
        explode(col("body.domainRequests")).alias("domain_req"),
        col("header"),
        col("body.item"),
        col("body.group"),
        col("body.progress"),
        col("offset"),
        col("partition"),
        col("topic"),
        col("timestamp")
      )
      .select(
        // Common base fields from header
        col("domain_req.content.referenceId").alias("reference_id"),
        when(
          col("item.identifier.type") === "uniquePartId",
          col("item.identifier.id")
        ).alias("uniquepart_id"),
        col("domain_req.content.externalId").alias("external_id"),
        col("header.source.context.area").alias("location_area"),
        col("header.source.context.processPrefix").alias("process_prefix"),
        col("header.source.context.fuNo").alias("location_fu_no"),
        col("header.source.context.lineNo").alias("location_line_no"),
        col("header.source.context.processNumber").alias("process_number"),
        col("header.source.context.product").alias("product"),
        col("header.source.context.statIdx").alias("location_stat_idx"),
        col("header.source.context.statNo").alias("location_stat_no"),
        col("header.source.context.toolPos").alias("location_tool_pos"),
        col("header.source.context.workPos").alias("location_work_pos"),
        col("header.source.context.messageName").alias("message_name"),

        // Process fields from domain request content
        col("domain_req.content.processTypeId").alias("process_type_id"),
        col("domain_req.content.result").alias("process_result"),
        col("domain_req.content.processStartTimestamp")
          .cast("timestamp")
          .alias("process_start_timestamp"),
        col("domain_req.content.processEndTimestamp")
          .cast("timestamp")
          .alias("process_end_timestamp"),

        // Program fields (flattened)
        col("domain_req.content.program.id").alias("program_id"),
        col("domain_req.content.program.name").alias("program_name"),
        col("domain_req.content.program.lastChangedTimestamp")
          .alias("program_last_changed_timestamp"),

        // Item fields (flattened)
        col("item.typeNumber").alias("type_number"),
        col("item.typeVariant").alias("type_variant"),
        col("item.typeVersion").alias("type_version"),
        col("item.batch").alias("batch"),
        col("item.resultCode").cast("string").alias("result_code"),
        col("item.processingCode").cast("int").alias("processing_code"),

        // Complex nested structures
        col("item.signals").alias("signals"),
        col("group").alias("group"),
        col("progress").alias("progress"),
        col("domain_req.content.multiPartProcess").alias("multi_part_process"),
        col("domain_req.groupContent").alias("domain_request_group_content"),
        col("domain_req.content.measurements").alias("measurements_array"),
        col("domain_req.content.processValues").alias("process_values_array"),

        // Custom extension fields
        col("header.source.customExtension").alias("source_custom_extension"),
        col("domain_req.content.customExtension")
          .alias("content_custom_extension"),
        col("item.customExtension").alias("item_custom_extension"),

        // Additional fields (kept as reference)
        col("header.type").alias("_header_type"),
        col("header.sender.id").alias("_sender_id"),
        col("header.sender.type").alias("_sender_type"),
        col("header.senderCorrelationId").alias("_sender_correlation_id"),
        col("header.source.id").alias("_source_id"),
        col("header.source.type").alias("_source_type"),
        col("header.source.contextId").alias("_source_context_id"),
        col("domain_req.type").alias("_domain_request_type"),
        col("domain_req.version").alias("_domain_request_version"),
        col("domain_req.timestamp")
          .cast("timestamp")
          .alias("_domain_request_timestamp"),
        col("domain_req.senderCorrelationId")
          .alias("_domain_request_sender_correlation_id"),

        // Kafka metadata fields
        col("offset").alias("kafka_offset"),
        col("partition").cast("bigint").alias("kafka_partition"),
        col("topic").alias("kafka_topic"),
        col("timestamp").alias("kafka_timestamp"),
        current_timestamp().alias("pipeline_processed_timestamp"),
        col("domain_req.content.schemaEvoTestPlain")     .alias("schema_evo_test_plain"),
        col("domain_req.content.schemaEvoTestPlainNull") .alias("schema_evo_test_plain_null"),
        col("domain_req.content.schemaEvoTestPlainBlank").alias("schema_evo_test_plain_blank"),
        col("domain_req.content.schemaEvoTestStruct")    .alias("schema_evo_test_struct"),
        col("domain_req.content.schemaEvoTestStructNull").alias("schema_evo_test_struct_null"),
        col("header.source.context.sapPlantId").alias("sap_plant_id"),
        current_date().cast("string").alias("pipeline_processed_date")
      )
  }

  /** Takes a nested DataFrame (corresponding to the opp_base table) and
    * transforms it into a flattened DataFrame representing the
    * opp_measurement_series table.
    */
  def nested2MeasurementSeries(nestedDF: DataFrame): DataFrame = {

    nestedDF
      .withColumn("m", explode(col("measurements_array")))
      .withColumn("s", explode(col("m.series")))
      .select(
        baseFields.map(col) ++
          Seq(
            col("m.name").alias("measurement_name"),
            col("m.phaseId").alias("measurement_phase_id"),
            col("m.result").alias("measurement_result"),
            col("m.timestamp").cast("timestamp").alias("measurement_timestamp"),
            col("m.duration").alias("measurement_duration"),
            col("m.period").alias("measurement_period"),
            col("m.processType").alias("measurement_process_type"),
            col("m.previousMeasurement").alias("measurement_previous"),
            col("m.specialValues").alias("measurement_special_values"),
            col("s.name").alias("series_name"),
            col("s.unit").alias("series_unit"),
            col("s.scaleMin").alias("series_scale_min"),
            col("s.scaleMax").alias("series_scale_max"),
            col("s.xAxis").alias("series_is_x_axis"),
            col("s.values").alias("series_values"),
            coalesce(size(col("s.values")), lit(0)).alias("series_value_count")
          ) ++ tailFields.map(col): _*
      )
  }

  /** Takes a nested DataFrame (corresponding to the opp_base table) and
    * transforms it into a flattened DataFrame representing the
    * opp_process_values table.
    *
    * Ensures process_value_double is nullable to match expected schema and
    * properly includes tailFields in both numerical and string DataFrames
    */
  def nested2ProcessValues(nestedDF: DataFrame): DataFrame = {
    val numericalDF = nestedDF
      .withColumn("pv", explode(col("process_values_array")))
      .select(
        baseFields.map(col) ++
          Seq(
            col("pv.name").alias("process_value_name"),
            col("pv.timestamp")
              .cast("timestamp")
              .alias("process_value_timestamp"),
            coalesce(col("pv.value").cast("double"), lit(null).cast("double"))
              .alias("process_value_double"),
            coalesce(
              col("pv.stringValue").cast("string"),
              lit(null).cast("string")
            )
              .alias("process_value_string"),
            col("pv.value").cast("string").alias("process_value"),
            col("pv.unit").alias("process_value_unit"),
            col("pv.phaseId").alias("process_value_phase_id")
          ) ++ tailFields.map(col): _*
      )

    val stringDF = nestedDF
      .select(
        (baseFields.map(col) ++ tailFields.map(col)) :+ col(
          "content_custom_extension"
        ): _*
      )
      .withColumn(
        "params",
        from_json(
          col("content_custom_extension")("parameters"),
          MapType(StringType, StringType)
        )
      )
      .selectExpr(
        (baseFields ++ tailFields) :+ "params" :+ "explode(params) as (process_value_name, process_value_string)": _*
      )
      .select(
        baseFields.map(col) ++
          Seq(
            col("process_value_name"),
            functions
              .lit(null)
              .cast("timestamp")
              .alias("process_value_timestamp"),
            functions.lit(null).cast("double").alias("process_value_double"),
            col("process_value_string"),
            col("process_value_string").alias("process_value"),
            functions.lit("String").alias("process_value_unit"),
            functions.lit(null).cast("string").alias("process_value_phase_id")
          ) ++ tailFields.map(col): _*
      )

    numericalDF.union(stringDF)
  }

}
