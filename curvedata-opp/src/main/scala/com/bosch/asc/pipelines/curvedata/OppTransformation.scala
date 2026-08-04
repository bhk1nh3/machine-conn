package com.bosch.asc.pipelines.curvedata

import org.apache.spark.sql.{Column, DataFrame, SparkSession, functions}
import org.apache.spark.sql.functions._
import org.apache.spark.sql.types.{MapType, StringType}
import com.bosch.asc.pipelines.curvedata.model.OppSparkSchema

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

  /** Number of y-axis series supported per curvedata subset (y1..y10). */
  private val maxYSeries = 10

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
          .try_cast("timestamp")
          .alias("process_start_timestamp"),
        col("domain_req.content.processEndTimestamp")
          .try_cast("timestamp")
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
        col("item.processingCode").try_cast("int").alias("processing_code"),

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
          .try_cast("timestamp")
          .alias("_domain_request_timestamp"),
        col("domain_req.senderCorrelationId")
          .alias("_domain_request_sender_correlation_id"),

        // Kafka metadata fields
        col("offset").alias("kafka_offset"),
        col("partition").cast("bigint").alias("kafka_partition"),
        col("topic").alias("kafka_topic"),
        col("timestamp").alias("kafka_timestamp"),
        current_timestamp().alias("pipeline_processed_timestamp"),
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
            col("m.timestamp")
              .try_cast("timestamp")
              .alias("measurement_timestamp"),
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
              .try_cast("timestamp")
              .alias("process_value_timestamp"),
            coalesce(
              col("pv.value").try_cast("double"),
              lit(null).cast("double")
            )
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

  /** Takes a nested DataFrame (corresponding to the opp_base table, i.e. the
    * output of parsedSource2Nested) and transforms it into the curvedata table
    * shape: one row per measurement ("subset"), with the x-axis series and up
    * to maxYSeries y-axis series zipped into a `curve` array of points.
    *
    * Unlike nested2MeasurementSeries, this reads directly off nestedDF rather
    * than off the flattened opp_measurement_series table, because curvedata
    * needs several columns (kafka_offset, kafka_partition,
    * _domain_request_type, _domain_request_version, content_custom_extension)
    * that nested2MeasurementSeries does not carry through into
    * baseFields/tailFields.
    */
  def nested2Curvedata(nestedDF: DataFrame): DataFrame = {

    // Fields that identify a single measurement ("subset"). One curvedata
    // row is produced per distinct combination of these.
    val measurementFields = Seq(
      "measurement_name",
      "measurement_phase_id",
      "measurement_result",
      "measurement_timestamp",
      "measurement_duration",
      "measurement_period",
      "measurement_process_type",
      "measurement_previous",
      "measurement_special_values"
    )

    val exploded = nestedDF
      .withColumn("m", explode(col("measurements_array")))
      .withColumn("s", explode(col("m.series")))
      .select(
        baseFields.map(col) ++
          tailFields.map(col) ++
          Seq(
            col("_domain_request_type"),
            col("_domain_request_version"),
            col("content_custom_extension"),
            col("kafka_offset"),
            col("kafka_partition"),
            col("pipeline_processed_timestamp"),
            col("m.name").alias("measurement_name"),
            col("m.phaseId").alias("measurement_phase_id"),
            col("m.result").alias("measurement_result"),
            col("m.timestamp")
              .try_cast("timestamp")
              .alias("measurement_timestamp"),
            col("m.duration").alias("measurement_duration"),
            col("m.period").alias("measurement_period"),
            col("m.processType").alias("measurement_process_type"),
            col("m.previousMeasurement").alias("measurement_previous"),
            col("m.specialValues").alias("measurement_special_values"),
            col("s.name").alias("series_name"),
            col("s.unit").alias("series_unit"),
            col("s.xAxis").alias("series_is_x_axis"),
            col("s.values").alias("series_values")
          ): _*
      )

    val seriesStruct = struct(
      col("series_name").alias("name"),
      col("series_unit").alias("unit"),
      col("series_values").alias("values")
    )

    // Group back up to one row per measurement. Only group on scalar
    // identifying columns; the pass-through columns (kafka offsets,
    // content_custom_extension, etc.) are constant within a group, so they
    // ride along via first() rather than being part of the grouping key
    // (content_custom_extension in particular may be a map type, which
    // Spark cannot group by directly).
    val groupKeyFields = baseFields ++ measurementFields

    val aggExprs: Seq[Column] = Seq(
      first(col("_domain_request_type")).alias("_domain_request_type"),
      first(col("_domain_request_version")).alias("_domain_request_version"),
      first(col("content_custom_extension")).alias("content_custom_extension"),
      first(col("kafka_offset")).alias("kafka_offset"),
      first(col("kafka_partition")).alias("kafka_partition"),
      first(col("pipeline_processed_timestamp"))
        .alias("pipeline_processed_timestamp"),
      first(
        when(col("series_is_x_axis") === true, seriesStruct),
        ignoreNulls = true
      )
        .alias("x_s"),
      collect_list(when(col("series_is_x_axis") === false, seriesStruct))
        .alias("y_s")
    ) ++ tailFields.map(f => first(col(f)).alias(f))

    val grouped = exploded
      .groupBy(groupKeyFields.map(col): _*)
      .agg(aggExprs.head, aggExprs.tail: _*)
      // explicitly cap y_s at maxYSeries — any y-series beyond the 10th are
      // dropped here rather than just being silently unreferenced later
      .withColumn("y_s", slice(col("y_s"), 1, maxYSeries))

    val yNameUnitExprs = (1 to maxYSeries)
      .map { y =>
        s"""IF(SIZE(y_s) > ${y - 1}, y_s[${y - 1}].name, CAST(NULL AS STRING)) AS y${y}_name,
         |            IF(SIZE(y_s) > ${y - 1}, y_s[${y - 1}].unit, CAST(NULL AS STRING)) AS y${y}_unit""".stripMargin
      }
      .mkString(",\n            ")

    val yValueExprs = (1 to maxYSeries)
      .map { y =>
        s"IF(SIZE(y_s) > ${y - 1}, y_s[${y - 1}].values[idx], CAST(NULL AS DOUBLE)) AS y${y}"
      }
      .mkString(",\n                ")

    grouped.selectExpr(
      "_domain_request_type                                                     AS message_name",
      "_domain_request_version                                                  AS version",
      "uuid()                                                                   AS unique_id",
      "product                                                                  AS event_category",
      "CAST(NULL AS STRING)                                                     AS global_machine_identifier",
      "uniquepart_id",
      "COALESCE(SUBSTRING(content_custom_extension['mesLocationId'], 9, 4), NULL) AS location_id",
      "location_line_no                                                         AS line_number",
      "location_stat_no                                                         AS station_number",
      "process_number",
      "process_prefix",
      "process_end_timestamp                                                    AS machine_processed_timestamp",
      "CAST(NULL AS STRING)                                                     AS reference_key",
      "CAST(NULL AS STRING)                                                     AS non_parasable",
      "CAST(NULL AS STRING)                                                     AS event_metadata",
      "CAST(NULL AS STRING)                                                     AS event_result_value",
      s"""
      ARRAY(
        STRUCT(
          measurement_name                                                   AS subset_name,
          'plc'                                                              AS data_source_type,
          x_s.name                                                           AS x_name,
          x_s.unit                                                           AS x_unit,
          $yNameUnitExprs,
          TRANSFORM(
            x_s.values,
            (x_val, idx) -> STRUCT(
              x_val AS x,
              $yValueExprs
            )
          )                                                                  AS curve
        )
      ) AS curvedata
      """,
      "kafka_offset",
      "kafka_partition",
      "pipeline_processed_timestamp",
      "sap_plant_id",
      "pipeline_processed_date                                                  AS machine_process_date"
    )
  }

}
