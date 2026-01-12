package com.bosch.asc.pipelines

import com.holdenkarau.spark.testing.DataFrameSuiteBase
import org.scalatest.funsuite.AnyFunSuite
import org.apache.spark.internal.Logging
import org.apache.spark.sql.DataFrame
import org.apache.spark.sql.functions._
import pureconfig.{ConfigObjectSource, ConfigSource}
import pureconfig.generic.auto._

class PmxViscomXmlEventsGeneratorTest
    extends AnyFunSuite
    with DataFrameSuiteBase
    with Logging {

  override implicit def reuseContextIfPossible: Boolean = true

  trait testInitializer {
    val source: ConfigObjectSource = ConfigSource.string(
      """
        {
      catalog-name: "test",
      schema-name: "sample",
      haran-table-name: "viscom_haran_xml_events",
      aoi-table-name: "viscom_aoi_xml_events",
      final-table-name: "oi_viscom_xml_events",
      input-month-to-consider: "1",
      format: "delta",
      save-mode: "overwrite"
      }"""
    )

    val confFile: PmxViscomXmlEventsGeneratorConf =
      source.loadOrThrow[PmxViscomXmlEventsGeneratorConf]
    val pmxViscomXmlEventsTest =
      new PmxViscomXmlEventsGenerator(spark, log, confFile)
  }

  test("getTableIdentifier should return correct table name with database") {
    new testInitializer {
      private val tableIdentifier: String = pmxViscomXmlEventsTest
        .getTableIdentifier("sample_table_name", "reading")
      assert(tableIdentifier === "test.sample.sample_table_name")
    }
  }

  test(
    "getLatestRecords should return correct latest record for provided input dataframe"
  ) {
    new testInitializer {
      private val sampleData = List(
        ("0120", "2022-12-06 03:54:15.821819000", "1"),
        ("0120", "2022-12-06 04:54:15.821819000", "2"),
        ("0122", "2022-12-06 05:54:15.821819000", "3"),
        ("0123", "2022-12-06 05:54:15.821819000", "7"),
        ("0123", "2022-12-07 05:54:15.821819000", "5")
      )
      private val sampleDf: DataFrame = spark
        .createDataFrame(sampleData)
        .toDF("oiHaranErrorImage", "oiHaranInspectionTime", "oiHaranEventId")
      private val resultDf: DataFrame = pmxViscomXmlEventsTest
        .getLatestRecords(
          sampleDf,
          "oiHaranErrorImage",
          "oiHaranInspectionTime"
        )
      assert(
        resultDf.count() == 3 &&
          resultDf
            .where(col("oiHaranErrorImage").equalTo("0120"))
            .select(col("oiHaranEventId"))
            .take(1)(0)(0) == "2" &&
          resultDf
            .where(col("oiHaranErrorImage").equalTo("0122"))
            .select(col("oiHaranEventId"))
            .take(1)(0)(0) == "3" &&
          resultDf
            .where(col("oiHaranErrorImage").equalTo("0123"))
            .select(col("oiHaranEventId"))
            .take(1)(0)(0) == "5"
      )
    }
  }

  test("getLatestRecords should fail if correct column name is not provided") {
    new testInitializer {
      private val inputData = List(
        ("0120", "2022-12-06 03:54:15.821819000", "1"),
        ("0120", "2022-12-06 04:54:15.821819000", "2")
      )
      private val inputDf: DataFrame = spark
        .createDataFrame(inputData)
        .toDF("oiErrorImage", "oiInspectionTime", "oiEventId")
      assertThrows[org.apache.spark.sql.AnalysisException](
        pmxViscomXmlEventsTest
          .getLatestRecords(
            inputDf,
            "oiHaranErrorImage",
            "oiHaranInspectionTime"
          )
      )
    }
  }

  test("getJoinedDf should return correct no of joined records") {
    new testInitializer {
      private val sampleHaranData = List(
        ("0120", "2022-12-06 03:54:15.821819000", "1"),
        ("0120", "2022-12-06 04:54:15.821819000", "2"),
        ("0122", "2022-12-06 05:54:15.821819000", "3")
      )
      private val sampleHaranDf = spark
        .createDataFrame(sampleHaranData)
        .toDF("oiHaranErrorImage", "oiHaranInspectionTime", "oiHaranEventId")
      private val sampleAoiData = List(
        ("0120", "2022-12-06 03:54:15.821819000", "1"),
        ("0122", "2022-12-06 05:54:15.821819000", "3"),
        ("0123", "2022-12-07 05:54:15.821819000", "5")
      )
      private val sampleAoiDf = spark
        .createDataFrame(sampleAoiData)
        .toDF("oiErrorImage", "oiInspectionTime", "oiEventId")
      private val joinedDf: DataFrame = pmxViscomXmlEventsTest
        .getJoinedDf(sampleAoiDf, sampleHaranDf)
      assert(
        joinedDf.count() == 4 &&
          joinedDf.columns.length == 8 &&
          joinedDf.columns.toList
            .diff(
              List(
                "oiErrorImage",
                "oiInspectionTime",
                "oiEventId",
                "oiHaranErrorImage",
                "oiHaranInspectionTime",
                "oiHaranEventId",
                "insertTimestamp",
                "pipelineProcessedYear"
              )
            )
            .isEmpty
      )
    }
  }

  test("getJoinedDf should fail if joining column is missing") {
    new testInitializer {
      private val inputHaranData = List(
        ("2022-12-06 03:54:15.821819000", "1"),
        ("2022-12-06 04:54:15.821819000", "2"),
        ("2022-12-06 05:54:15.821819000", "3")
      )
      private val inputHaranDf = spark
        .createDataFrame(inputHaranData)
        .toDF("oiHaranInspectionTime", "oiHaranEventId")
      private val inputAoiData = List(
        ("0120", "2022-12-06 03:54:15.821819000", "1"),
        ("0122", "2022-12-06 05:54:15.821819000", "3"),
        ("0123", "2022-12-07 05:54:15.821819000", "5")
      )
      private val inputAoiDf = spark
        .createDataFrame(inputAoiData)
        .toDF("oiErrorImage", "oiInspectionTime", "oiEventId")
      assertThrows[org.apache.spark.sql.AnalysisException](
        pmxViscomXmlEventsTest
          .getJoinedDf(inputAoiDf, inputHaranDf)
      )
    }
  }

  test(
    "generateMesLocationId should add meslocationId and oiUniquepartId columns"
  ) {
    new testInitializer {
      val testData1 = Seq(
        (
          152,
          205,
          1,
          1,
          1,
          1,
          "C:\\Viscom\\Project\\Si\\Data\\Pictures\\20240430\\PM5_900\\NG51031252198004\\LS4-4_WDGE_1101.jpg"
            .replace("\\\\", "\\")
        ),
        (
          154,
          115,
          1,
          1,
          1,
          1,
          "C:\\Viscom\\Project\\Si\\Data\\Pictures\\20240419\\PM5_600\\NG51040386580002\\LS4-2_BOND_2101.jpg"
            .replace("\\\\", "\\")
        )
      )
      val testDataDF: DataFrame = spark
        .createDataFrame(testData1)
        .toDF(
          "meslineno",
          "messtationno",
          "messtationindex",
          "mesFunctionNo",
          "mesworkpos",
          "mestoolpos",
          "oierrorimage"
        )
      val result = pmxViscomXmlEventsTest.generateMesLocationId(testDataDF)
      val resultPairs = result
        .select("meslocationId", "oiUniquepartId")
        .collect()
        .map(r => (r.getString(0), r.getString(1)))
        .toSet
      val expectedPairs = Set(
        ("00000000015202050001100010001", "NG51031252198004"),
        ("00000000015401150001100010001", "NG51040386580002")
      )
      assert(resultPairs == expectedPairs)
    }
  }
}
