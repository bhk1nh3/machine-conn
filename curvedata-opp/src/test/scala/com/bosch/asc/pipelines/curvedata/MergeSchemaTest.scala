/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.curvedata

import com.bosch.asc.map.utils.MapUdf
import com.bosch.asc.vasapi.testing.VasapiSparkSessionHelper
import org.apache.spark.internal.Logging
import org.apache.spark.sql.functions._
import org.apache.spark.sql.types._
import org.apache.spark.sql.{Row, SparkSession}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.{BeforeAndAfter, BeforeAndAfterAll}

class MergeSchemaTest
    extends AnyFlatSpec
    with Matchers
    with BeforeAndAfter
    with BeforeAndAfterAll
    with VasapiSparkSessionHelper
    with Logging {

  override val withDelta: Boolean = true
  implicit lazy val spark: SparkSession = vasapiTestSpark

  override def beforeAll(): Unit = {
    super.beforeAll()
    setupTestSparkSession()
    MapUdf.register()
    spark.sql("CREATE DATABASE IF NOT EXISTS db").show()
  }

  override def afterAll(): Unit = {
    cleanUpSparkSession()
    super.afterAll()
  }

  // ─────────────────────────────────────────────
  // Helper: drop table if exists before each test
  // ─────────────────────────────────────────────
  def dropTable(tableName: String): Unit = {
    spark.sql(s"DROP TABLE IF EXISTS db.$tableName").show()
  }

  // ─────────────────────────────────────────────
  // Helper: create base Delta table with 2 columns
  // name STRING, age INT
  // ─────────────────────────────────────────────
  def createBaseTable(tableName: String): Unit = {
    dropTable(tableName)
    val baseData = Seq(("Alice", 30), ("Bob", 25))
    val baseDF = spark.createDataFrame(baseData).toDF("name", "age")
    baseDF.write
      .format("delta")
      .mode("overwrite")
      .saveAsTable(s"db.$tableName")
  }

  // ─────────────────────────────────────────────
  // SECTION 1: mergeSchema = FALSE scenarios
  // ─────────────────────────────────────────────

  "mergeSchema FALSE - Scenario 1" should
    "fail when adding a non-nullable plain column" in {
      createBaseTable("ms_false_s1")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Charlie", 28, "Engineering"))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField(
              "department",
              StringType,
              nullable = false
            ) // non-nullable
          )
        )
      )

      val ex = intercept[Exception] {
        newDF.write
          .format("delta")
          .mode("append")
          // mergeSchema NOT set = false by default
          .saveAsTable("db.ms_false_s1")
      }

      logInfo(s"[FALSE S1] Expected error: ${ex.getMessage}")
      assert(
        ex.getMessage.toLowerCase.contains("schema") ||
          ex.getMessage.toLowerCase.contains("mismatch")
      )
    }

  "mergeSchema FALSE - Scenario 2" should
    "fail when adding a nullable plain column" in {
      createBaseTable("ms_false_s2")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Charlie", 28, "Engineering"))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField("department", StringType, nullable = true) // nullable
          )
        )
      )

      val ex = intercept[Exception] {
        newDF.write
          .format("delta")
          .mode("append")
          .saveAsTable("db.ms_false_s2")
      }

      logInfo(s"[FALSE S2] Expected error: ${ex.getMessage}")
      assert(
        ex.getMessage.toLowerCase.contains("schema") ||
          ex.getMessage.toLowerCase.contains("mismatch")
      )
    }

  "mergeSchema FALSE - Scenario 3" should
    "fail when adding a column with null value" in {
      createBaseTable("ms_false_s3")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Charlie", 28, null))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField("new_col", StringType, nullable = true) // null value
          )
        )
      )

      val ex = intercept[Exception] {
        newDF.write
          .format("delta")
          .mode("append")
          .saveAsTable("db.ms_false_s3")
      }

      logInfo(s"[FALSE S3] Expected error: ${ex.getMessage}")
      assert(
        ex.getMessage.toLowerCase.contains("schema") ||
          ex.getMessage.toLowerCase.contains("mismatch")
      )
    }

  "mergeSchema FALSE - Scenario 4" should
    "fail when adding a STRUCT column" in {
      createBaseTable("ms_false_s4")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(Row("Charlie", 28, Row("Berlin", "Germany")))
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField(
              "address",
              StructType(
                Seq(
                  StructField("city", StringType, nullable = true),
                  StructField("country", StringType, nullable = true)
                )
              ),
              nullable = true
            )
          )
        )
      )

      val ex = intercept[Exception] {
        newDF.write
          .format("delta")
          .mode("append")
          .saveAsTable("db.ms_false_s4")
      }

      logInfo(s"[FALSE S4] Expected error: ${ex.getMessage}")
      assert(
        ex.getMessage.toLowerCase.contains("schema") ||
          ex.getMessage.toLowerCase.contains("mismatch")
      )
    }

  // ─────────────────────────────────────────────
  // SECTION 2: mergeSchema = TRUE scenarios
  // ─────────────────────────────────────────────

  // Scenario 1: Add nullable column
  "mergeSchema TRUE - Scenario 1" should
    "add nullable column, old rows get NULL" in {
      createBaseTable("ms_true_s1")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Charlie", 28, "Engineering"))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField("department", StringType, nullable = true)
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s1")

      val result = spark.sql("SELECT * FROM db.ms_true_s1")
      result.show(false)

      // new column exists
      result.columns should contain("department")

      // old rows have null for new column
      val oldRows =
        result.filter(col("name") === "Alice" || col("name") === "Bob")
      oldRows.collect().foreach { row =>
        assert(
          row.getAs[String]("department") == null,
          "Old rows should have null for new column"
        )
      }

      // new row has value
      val newRow = result.filter(col("name") === "Charlie").collect().head
      newRow.getAs[String]("department") shouldEqual "Engineering"
    }

  // Scenario 2: Add empty string column
  "mergeSchema TRUE - Scenario 2" should
    "add empty string column successfully" in {
      createBaseTable("ms_true_s2")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Charlie", 28, ""))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField("empty_col", StringType, nullable = true)
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s2")

      val result = spark.sql("SELECT * FROM db.ms_true_s2")
      result.show(false)

      result.columns should contain("empty_col")

      val newRow = result.filter(col("name") === "Charlie").collect().head
      newRow.getAs[String]("empty_col") shouldEqual ""
    }

  // Scenario 3: Column added in middle - should land at end in Delta
  "mergeSchema TRUE - Scenario 3" should
    "add column at the END regardless of position in DataFrame" in {
      createBaseTable("ms_true_s3")

      // deliberately put new column in the middle
      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Charlie", "Engineering", 28))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("department", StringType, nullable = true), // middle
            StructField("age", IntegerType, nullable = true)
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s3")

      val result = spark.sql("SELECT * FROM db.ms_true_s3")
      result.show(false)
      result.printSchema()

      result.columns should contain("department")

      // Delta adds new column at the END
      val lastCol = result.columns.last
      logInfo(s"[TRUE S3] Last column: $lastCol")
      lastCol shouldEqual "department"
    }

  // Scenario 4: Case change Age → age (Delta is case insensitive by default)
  "mergeSchema TRUE - Scenario 4" should
    "treat Age and age as same column (case insensitive)" in {
      createBaseTable("ms_true_s4")

      // use "Age" with capital A
      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Charlie", 28))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("Age", IntegerType, nullable = true) // capital A
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s4")

      val result = spark.sql("SELECT * FROM db.ms_true_s4")
      result.show(false)

      // should NOT create a new column — age and Age are same
      result.columns.map(_.toLowerCase) should contain("age")
      result.columns.length shouldEqual 2
    }

  // Scenario 5: Add + Rename together → 2 new columns created
  "mergeSchema TRUE - Scenario 5" should
    "create 2 new columns when adding and renaming together" in {
      createBaseTable("ms_true_s5")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(Row("Charlie", 28, "new_dept", "renamed_age"))
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField("department", StringType, nullable = true),
            StructField("years_old", StringType, nullable = true) // renamed age
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s5")

      val result = spark.sql("SELECT * FROM db.ms_true_s5")
      result.show(false)

      // both new columns should exist
      result.columns should contain("department")
      result.columns should contain("years_old")
      // original age still exists too
      result.columns should contain("age")
    }

  // Scenario 6: Reserved keywords as column names
  "mergeSchema TRUE - Scenario 6" should
    "handle reserved keyword column names" in {
      createBaseTable("ms_true_s6")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Charlie", 28, "yes"))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField(
              "select",
              StringType,
              nullable = true
            ) // reserved keyword
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s6")

      val result = spark.sql("SELECT * FROM db.ms_true_s6")
      result.show(false)

      result.columns should contain("select")
    }

  // Scenario 7: Special characters in column names
  // Scenario 7: Special characters in column names
  "mergeSchema TRUE - Scenario 7" should
    "handle special characters like hyphen and space in column names" in {
      createBaseTable("ms_true_s7")

      // Column mapping must be enabled before writing columns with spaces or hyphens
      spark.sql(
        "ALTER TABLE db.ms_true_s7 SET TBLPROPERTIES ('delta.columnMapping.mode' = 'name')"
      )

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(Row("Charlie", 28, "Berlin", "Dev"))
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField("home-city", StringType, nullable = true), // hyphen
            StructField("job title", StringType, nullable = true) // space
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s7")

      val result = spark.sql("SELECT * FROM db.ms_true_s7")
      result.show(false)

      result.columns should contain("home-city")
      result.columns should contain("job title")

      // old rows have null for new columns
      val oldRows = result
        .filter(col("name") === "Alice" || col("name") === "Bob")
        .collect()
      oldRows.foreach { row =>
        assert(
          row.getAs[String]("home-city") == null,
          "Old rows should have null for home-city"
        )
        assert(
          row.getAs[String]("job title") == null,
          "Old rows should have null for job title"
        )
      }

      // new row has values
      val newRow = result.filter(col("name") === "Charlie").collect().head
      newRow.getAs[String]("home-city") shouldEqual "Berlin"
      newRow.getAs[String]("job title") shouldEqual "Dev"
    }

  // Scenario 8: Add + Drop simultaneously
  "mergeSchema TRUE - Scenario 8" should
    "add new column but keep dropped column with nulls" in {
      createBaseTable("ms_true_s8")

      // DF without 'age' but with new 'department'
      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Charlie", "Engineering"))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            // age is missing (simulating drop)
            StructField("department", StringType, nullable = true)
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s8")

      val result = spark.sql("SELECT * FROM db.ms_true_s8")
      result.show(false)

      // new column added
      result.columns should contain("department")
      // old column still exists (Delta never drops columns)
      result.columns should contain("age")

      // new row has null for age (it was missing in new DF)
      val newRow = result.filter(col("name") === "Charlie").collect().head
      assert(
        newRow.getAs[Any]("age") == null,
        "Dropped column should be null for new row"
      )
    }

  // Scenario 9: Multiple new columns at once
  "mergeSchema TRUE - Scenario 9" should
    "add multiple new columns in one write" in {
      createBaseTable("ms_true_s9")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(Row("Charlie", 28, "Engineering", "Berlin", "Senior"))
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField("department", StringType, nullable = true),
            StructField("city", StringType, nullable = true),
            StructField("level", StringType, nullable = true)
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s9")

      val result = spark.sql("SELECT * FROM db.ms_true_s9")
      result.show(false)

      result.columns should contain("department")
      result.columns should contain("city")
      result.columns should contain("level")
    }

  // Scenario 10: Schema oscillation — add col, then don't send it
  "mergeSchema TRUE - Scenario 10" should
    "keep column forever even after it stops appearing" in {
      createBaseTable("ms_true_s10")

      // First write: add department
      val df1 = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Charlie", 28, "Engineering"))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField("department", StringType, nullable = true)
          )
        )
      )

      df1.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s10")

      // Second write: department is gone again
      val df2 = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Diana", 32))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true)
            // no department
          )
        )
      )

      df2.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s10")

      val result = spark.sql("SELECT * FROM db.ms_true_s10")
      result.show(false)

      // department column stays forever
      result.columns should contain("department")

      // Diana row has null for department
      val dianaRow = result.filter(col("name") === "Diana").collect().head
      assert(dianaRow.getAs[String]("department") == null)
    }

  // Scenario 11: Add STRUCT column
  "mergeSchema TRUE - Scenario 11" should
    "add a STRUCT column, old rows get NULL struct" in {
      createBaseTable("ms_true_s11")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(Row("Charlie", 28, Row("Berlin", "Germany")))
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField(
              "address",
              StructType(
                Seq(
                  StructField("city", StringType, nullable = true),
                  StructField("country", StringType, nullable = true)
                )
              ),
              nullable = true
            )
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s11")

      val result = spark.sql("SELECT * FROM db.ms_true_s11")
      result.show(false)
      result.printSchema()

      result.columns should contain("address")

      // old rows have null struct
      val oldRow = result.filter(col("name") === "Alice").collect().head
      assert(oldRow.getAs[Row]("address") == null)

      // new row has struct value
      val newRow = result.filter(col("name") === "Charlie").collect().head
      val address = newRow.getAs[Row]("address")
      address.getAs[String]("city") shouldEqual "Berlin"
      address.getAs[String]("country") shouldEqual "Germany"
    }

  // Scenario 12: Add new field INSIDE existing struct
  "mergeSchema TRUE - Scenario 12" should
    "evolve an existing struct by adding a new field inside it" in {
      dropTable("ms_true_s12")

      // Base: has address struct with city only
      val baseDF = spark.createDataFrame(
        spark.sparkContext.parallelize(Seq(Row("Alice", 30, Row("London")))),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField(
              "address",
              StructType(
                Seq(
                  StructField("city", StringType, nullable = true)
                )
              ),
              nullable = true
            )
          )
        )
      )

      baseDF.write
        .format("delta")
        .mode("overwrite")
        .saveAsTable("db.ms_true_s12")

      // New: address struct now has city + country
      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(Row("Charlie", 28, Row("Berlin", "Germany")))
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField(
              "address",
              StructType(
                Seq(
                  StructField("city", StringType, nullable = true),
                  StructField(
                    "country",
                    StringType,
                    nullable = true
                  ) // new field inside struct
                )
              ),
              nullable = true
            )
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s12")

      val result = spark.sql("SELECT * FROM db.ms_true_s12")
      result.show(false)
      result.printSchema()

      // struct should now have country field
      val addressField =
        result.schema("address").dataType.asInstanceOf[StructType]
      addressField.fieldNames should contain("country")

      // old row has null for new field inside struct
      val oldRow = result.filter(col("name") === "Alice").collect().head
      val oldAddress = oldRow.getAs[Row]("address")
      assert(oldAddress.getAs[String]("country") == null)
    }

  // Scenario 13: Nested struct inside struct
  "mergeSchema TRUE - Scenario 13" should
    "handle deeply nested struct evolution" in {
      dropTable("ms_true_s13")

      val baseDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(Row("Alice", 30, Row(Row("London"))))
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField(
              "location",
              StructType(
                Seq(
                  StructField(
                    "address",
                    StructType(
                      Seq(
                        StructField("city", StringType, nullable = true)
                      )
                    ),
                    nullable = true
                  )
                )
              ),
              nullable = true
            )
          )
        )
      )

      baseDF.write
        .format("delta")
        .mode("overwrite")
        .saveAsTable("db.ms_true_s13")

      // Add country inside nested address struct
      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(Row("Charlie", 28, Row(Row("Berlin", "Germany"))))
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField(
              "location",
              StructType(
                Seq(
                  StructField(
                    "address",
                    StructType(
                      Seq(
                        StructField("city", StringType, nullable = true),
                        StructField(
                          "country",
                          StringType,
                          nullable = true
                        ) // deep nested new field
                      )
                    ),
                    nullable = true
                  )
                )
              ),
              nullable = true
            )
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s13")

      val result = spark.sql("SELECT * FROM db.ms_true_s13")
      result.show(false)
      result.printSchema()

      val locationField =
        result.schema("location").dataType.asInstanceOf[StructType]
      val addressField =
        locationField("address").dataType.asInstanceOf[StructType]
      addressField.fieldNames should contain("country")
    }

  // Scenario 14: Add ARRAY column
  "mergeSchema TRUE - Scenario 14" should
    "add an ARRAY column, old rows get NULL" in {
      createBaseTable("ms_true_s14")

      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(Row("Charlie", 28, Seq("Scala", "Spark", "Delta")))
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField("skills", ArrayType(StringType), nullable = true)
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s14")

      val result = spark.sql("SELECT * FROM db.ms_true_s14")
      result.show(false)

      result.columns should contain("skills")

      // old rows have null array
      val oldRow = result.filter(col("name") === "Alice").collect().head
      assert(oldRow.getAs[Seq[String]]("skills") == null)

      // new row has array value
      val newRow = result.filter(col("name") === "Charlie").collect().head
      newRow.getAs[Seq[String]](
        "skills"
      ) should contain allOf ("Scala", "Spark", "Delta")
    }

  // Scenario 15: Add field inside struct that is inside array
  "mergeSchema TRUE - Scenario 15" should
    "evolve struct inside an array" in {
      dropTable("ms_true_s15")

      // Base: array of structs with name only
      val baseDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(Row("Alice", 30, Seq(Row("Scala"), Row("Spark"))))
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField(
              "skills",
              ArrayType(
                StructType(
                  Seq(
                    StructField("skill_name", StringType, nullable = true)
                  )
                )
              ),
              nullable = true
            )
          )
        )
      )

      baseDF.write
        .format("delta")
        .mode("overwrite")
        .saveAsTable("db.ms_true_s15")

      // New: struct inside array now has skill_name + level
      val newDF = spark.createDataFrame(
        spark.sparkContext.parallelize(
          Seq(
            Row("Charlie", 28, Seq(Row("Delta", "Senior"), Row("Kafka", "Mid")))
          )
        ),
        StructType(
          Seq(
            StructField("name", StringType, nullable = true),
            StructField("age", IntegerType, nullable = true),
            StructField(
              "skills",
              ArrayType(
                StructType(
                  Seq(
                    StructField("skill_name", StringType, nullable = true),
                    StructField(
                      "level",
                      StringType,
                      nullable = true
                    ) // new field inside array struct
                  )
                )
              ),
              nullable = true
            )
          )
        )
      )

      newDF.write
        .format("delta")
        .mode("append")
        .option("mergeSchema", "true")
        .saveAsTable("db.ms_true_s15")

      val result = spark.sql("SELECT * FROM db.ms_true_s15")
      result.show(false)
      result.printSchema()

      val skillsType = result.schema("skills").dataType.asInstanceOf[ArrayType]
      val structType = skillsType.elementType.asInstanceOf[StructType]
      structType.fieldNames should contain("level")

      // old row skills have null for level
      val oldRow = result.filter(col("name") === "Alice").collect().head
      val skills =
        oldRow.getAs[scala.collection.mutable.ArraySeq[Row]]("skills")
      skills.foreach { skill =>
        assert(skill.getAs[String]("level") == null)
      }
    }
}
