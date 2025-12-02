package com.bosch.asc.pipelines.curvedata

import com.bosch.asc.pipelines.curvedata.model.OppSparkSchema
import org.apache.spark.sql.functions.{col, from_json}
import org.apache.spark.sql.{DataFrame, SparkSession}

/**
 * Object containing transformation functions for OPP data processing.
 *
 * Currently not used, can be utilized for modularizing transformations
 * instead of vasapi SQL templates.
 */
object OppTransformation {

  /**
   * Parses the source DataFrame containing raw OPP messages in JSON format.
   * Extracts the 'header' and 'body' fields into separate columns.
   *
   * @param df Input DataFrame with raw OPP messages
   * @return transformed [[DataFrame]]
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

  /**
   * Selects everything from a source that is available in the current SparkContext by name
   * (i.e. a temp view, table or DataFrame).
   * Then passes it through the parseSource transformation and creates a temp view
   * called "parsedSourceView".
   * @param sourceName temp view / table / DataFrame name of the raw source
   * @param targetName temp view name for the parsed output
   * @param spark implicit [[SparkSession]]
   */
  def rawSource2ParsedView(sourceName: String, targetName: String)(implicit spark: SparkSession): Unit = {

    spark
      .sql(s"SELECT * FROM $sourceName")
      .transform(OppTransformation.parseSource)
      .createOrReplaceTempView(targetName)
  }

}
