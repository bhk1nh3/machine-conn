/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.curvedata.model

import org.apache.spark.sql.types._

/** Defines the schema structure for OPP (Open Production Protocol) messages.
  *
  * Currently not used. Can be used later to replace SQL templates with more
  * modular pipeline code.
  *
  * The schema follows this hierarchy:
  *
  * {{{
  * OPP Message
  * ├── header
  * │   ├── type: String
  * │   ├── sender
  * │   │   ├── id: String
  * │   │   └── type: String
  * │   ├── senderCorrelationId: String
  * │   ├── source
  * │   │   ├── id: String
  * │   │   ├── type: String
  * │   │   ├── context
  * │   │   │   ├── area, sapPlantId, processPrefix, fuNo, lineNo, etc.
  * │   │   ├── contextId: String
  * │   │   └── customExtension: Map[String, String]
  * │   ├── timestamp: String
  * │   └── version: String
  * │
  * └── body
  *     ├── domainRequests: Array
  *     │   ├── type: String
  *     │   ├── content
  *     │   │   ├── customExtension: Map[String, String]
  *     │   │   ├── externalId: String
  *     │   │   ├── measurements: Array
  *     │   │   │   ├── evaluationObjects: Array
  *     │   │   │   │   ├── curveOffset: Array
  *     │   │   │   │   ├── edges: Array
  *     │   │   │   │   ├── lineSeries: Array
  *     │   │   │   │   └── limits: Struct
  *     │   │   │   ├── series: Array
  *     │   │   │   └── specialValues: Array
  *     │   │   │       └── seriesValues: Array
  *     │   │   │           └── limits: Struct
  *     │   │   ├── multiPartProcess: Struct
  *     │   │   ├── processValues: Array
  *     │   │   │   └── limits: Struct
  *     │   │   ├── program: Struct
  *     │   │   ├── schemaEvoTestNewField: String   ← added for schema evolution test
  *     │   │   └── schemaEvoTestConfig: Struct     ← added for schema evolution test
  *     │   │       ├── testMode: String
  *     │   │       └── testVersion: String
  *     │   ├── groupContent: Array
  *     │   ├── senderCorrelationId: String
  *     │   ├── timestamp: String
  *     │   └── version: String
  *     │
  *     ├── group
  *     │   ├── items: Array
  *     │   ├── alsoKnownAs: Array
  *     │   ├── identifier: Struct
  *     │   └── signals: Array
  *     │
  *     ├── item
  *     │   ├── alsoKnownAs: Array
  *     │   ├── identifier: Struct
  *     │   └── signals: Array
  *     │
  *     └── progress
  *         ├── processId: String
  *         ├── processName: String
  *         ├── state: String
  *         └── step: String
  * }}}
  */
object OppSparkSchema {

  val sourceStruct: StructField =
    StructField(
      "source",
      StructType(
        Seq(
          StructField("id", StringType, nullable = true),
          StructField("type", StringType, nullable = true),
          StructField(
            "context",
            StructType(
              Seq(
                StructField("area", StringType, nullable = true),
                StructField("sapPlantId", StringType, nullable = true),
                StructField("processPrefix", StringType, nullable = true),
                StructField("fuNo", StringType, nullable = true),
                StructField("lineNo", StringType, nullable = true),
                StructField("processNumber", StringType, nullable = true),
                StructField("plant", StringType, nullable = true),
                StructField("product", StringType, nullable = true),
                StructField("statIdx", StringType, nullable = true),
                StructField("statNo", StringType, nullable = true),
                StructField("toolPos", StringType, nullable = true),
                StructField("workPos", StringType, nullable = true),
                StructField("messageName", StringType, nullable = true)
              )
            ),
            nullable = true
          ),
          StructField("contextId", StringType, nullable = true),
          StructField(
            "customExtension",
            MapType(StringType, StringType),
            nullable = true
          )
        )
      ),
      nullable = true
    )

  val headerStruct: StructField =
    StructField(
      "header",
      StructType(
        Seq(
          StructField("type", StringType, nullable = true),
          StructField(
            "sender",
            StructType(
              Seq(
                StructField("id", StringType, nullable = true),
                StructField("type", StringType, nullable = true)
              )
            ),
            nullable = true
          ),
          StructField("senderCorrelationId", StringType, nullable = true),
          sourceStruct,
          StructField("timestamp", StringType, nullable = true),
          StructField("version", StringType, nullable = true)
        )
      ),
      nullable = true
    )

  val limitsStruct: StructType =
    StructType(
      Seq(
        StructField("lowerError", DoubleType, nullable = true),
        StructField("lowerWarn", DoubleType, nullable = true),
        StructField("upperError", DoubleType, nullable = true),
        StructField("upperWarn", DoubleType, nullable = true)
      )
    )

  val curveOffsetStruct: StructType =
    StructType(
      Seq(
        StructField("type", StringType, nullable = true),
        StructField("seriesName", StringType, nullable = true),
        StructField("value", DoubleType, nullable = true),
        StructField("specialValueName", DoubleType, nullable = true)
      )
    )

  val edgesStruct: StructType =
    StructType(
      Seq(
        StructField("rule", StringType, nullable = true),
        StructField("seriesName", StringType, nullable = true),
        StructField("values", ArrayType(DoubleType), nullable = true)
      )
    )

  val lineSeriesStruct: StructType =
    StructType(
      Seq(
        StructField("seriesName", StringType, nullable = true),
        StructField("values", ArrayType(DoubleType), nullable = true)
      )
    )

  val evaluationObjectsStruct: StructType =
    StructType(
      Seq(
        StructField("type", StringType, nullable = true),
        StructField(
          "curveOffset",
          ArrayType(curveOffsetStruct),
          nullable = true
        ),
        StructField("name", StringType, nullable = true),
        StructField("result", StringType, nullable = true),
        StructField("severity", StringType, nullable = true),
        StructField("edgeRules", ArrayType(StringType), nullable = true),
        StructField("edges", ArrayType(edgesStruct), nullable = true),
        StructField("lineSeries", ArrayType(lineSeriesStruct), nullable = true),
        StructField("limits", limitsStruct, nullable = true),
        StructField("seriesName", StringType, nullable = true)
      )
    )

  val seriesStruct: StructType =
    StructType(
      Seq(
        StructField("name", StringType, nullable = true),
        StructField("description", StringType, nullable = true),
        StructField("scaleMax", DoubleType, nullable = true),
        StructField("scaleMin", DoubleType, nullable = true),
        StructField("unit", StringType, nullable = true),
        StructField("values", ArrayType(DoubleType), nullable = true),
        StructField("xAxis", BooleanType, nullable = true)
      )
    )

  val seriesValuesStruct: StructType =
    StructType(
      Seq(
        StructField("limits", limitsStruct, nullable = true),
        StructField("result", StringType, nullable = true),
        StructField("seriesName", StringType, nullable = true),
        StructField("value", DoubleType, nullable = true)
      )
    )

  val specialValuesStruct: StructType =
    StructType(
      Seq(
        StructField("group", StringType, nullable = true),
        StructField("name", StringType, nullable = true),
        StructField(
          "seriesValues",
          ArrayType(seriesValuesStruct),
          nullable = true
        )
      )
    )

  val measurementsStruct: StructType =
    StructType(
      Seq(
        StructField(
          "customExtension",
          MapType(StringType, StringType),
          nullable = true
        ),
        StructField("duration", DoubleType, nullable = true),
        StructField(
          "evaluationObjects",
          ArrayType(evaluationObjectsStruct),
          nullable = true
        ),
        StructField("name", StringType, nullable = true),
        StructField("period", DoubleType, nullable = true),
        StructField("phaseId", StringType, nullable = true),
        StructField("previousMeasurement", StringType, nullable = true),
        StructField("processType", StringType, nullable = true),
        StructField("result", StringType, nullable = true),
        StructField("series", ArrayType(seriesStruct), nullable = true),
        StructField(
          "specialValues",
          ArrayType(specialValuesStruct),
          nullable = true
        ),
        StructField("timestamp", StringType, nullable = true)
      )
    )

  val multiPartProcessStruct: StructType =
    StructType(
      Seq(
        StructField("type", StringType, nullable = true),
        StructField("complete", BooleanType, nullable = true),
        StructField("correlationId", StringType, nullable = true)
      )
    )

  val processValuesStruct: StructType =
    StructType(
      Seq(
        StructField("limits", limitsStruct, nullable = true),
        StructField("name", StringType, nullable = true),
        StructField("phaseId", StringType, nullable = true),
        StructField("result", StringType, nullable = true),
        StructField("timestamp", StringType, nullable = true),
        StructField("unit", StringType, nullable = true),
        StructField("value", DoubleType, nullable = true),
        StructField("stringValue", StringType, nullable = true)
      )
    )

  val programStruct: StructType =
    StructType(
      Seq(
        StructField("id", StringType, nullable = true),
        StructField("lastChangedTimestamp", StringType, nullable = true),
        StructField("name", StringType, nullable = true)
      )
    )

  // ── Schema Evolution Test: new struct for schemaEvoTestConfig ──────────────
  val schemaEvoTestConfigStruct: StructType =
    StructType(
      Seq(
        StructField("testMode", StringType, nullable = true),
        StructField("testVersion", StringType, nullable = true)
      )
    )

  val contentStruct: StructType =
    StructType(
      Seq(
        StructField(
          "customExtension",
          MapType(StringType, StringType),
          nullable = true
        ),
        StructField("externalId", StringType, nullable = true),
        StructField(
          "measurements",
          ArrayType(measurementsStruct),
          nullable = true
        ),
        StructField(
          "multiPartProcess",
          multiPartProcessStruct,
          nullable = true
        ),
        StructField("processEndTimestamp", StringType, nullable = true),
        StructField("processStartTimestamp", StringType, nullable = true),
        StructField("processTypeId", StringType, nullable = true),
        StructField(
          "processValues",
          ArrayType(processValuesStruct),
          nullable = true
        ),
        StructField("program", programStruct, nullable = true),
        StructField("referenceId", StringType, nullable = true),
        StructField("result", StringType, nullable = true),
        // ── Schema Evolution Test fields ──────────────────────────────────────
        StructField("schemaEvoTestNewField", StringType, nullable = true),
        StructField(
          "schemaEvoTestConfig",
          schemaEvoTestConfigStruct,
          nullable = true
        )
      )
    )

  val groupContentStruct: StructType =
    StructType(
      Seq(
        StructField("position", IntegerType, nullable = true)
      )
    )

  val domainRequestsStruct: StructType =
    StructType(
      Seq(
        StructField("type", StringType, nullable = true),
        StructField("content", contentStruct, nullable = true),
        StructField(
          "groupContent",
          ArrayType(groupContentStruct),
          nullable = true
        ),
        StructField("senderCorrelationId", StringType, nullable = true),
        StructField("timestamp", StringType, nullable = true),
        StructField("version", StringType, nullable = true)
      )
    )

  val itemsStruct: StructType =
    StructType(
      Seq(
        StructField("id", StringType, nullable = true),
        StructField("position", IntegerType, nullable = true),
        StructField("resultCode", IntegerType, nullable = true)
      )
    )

  val alsoKnownAsStruct: StructType =
    StructType(
      Seq(
        StructField("id", StringType, nullable = true),
        StructField("type", StringType, nullable = true)
      )
    )

  val identifierStruct: StructType =
    StructType(
      Seq(
        StructField("id", StringType, nullable = true),
        StructField("type", StringType, nullable = true)
      )
    )

  val signalsStruct: StructType =
    StructType(
      Seq(
        StructField("type", StringType, nullable = true),
        StructField("code", StringType, nullable = true),
        StructField("message", StringType, nullable = true),
        StructField("position", IntegerType, nullable = true)
      )
    )

  val groupStruct: StructField =
    StructField(
      "group",
      StructType(
        Seq(
          StructField("items", ArrayType(itemsStruct), nullable = true),
          StructField(
            "alsoKnownAs",
            ArrayType(alsoKnownAsStruct),
            nullable = true
          ),
          StructField("batch", StringType, nullable = true),
          StructField(
            "customExtension",
            MapType(StringType, StringType),
            nullable = true
          ),
          StructField("identifier", identifierStruct, nullable = true),
          StructField("processingCode", IntegerType, nullable = true),
          StructField("resultCode", IntegerType, nullable = true),
          StructField("signals", ArrayType(signalsStruct), nullable = true),
          StructField("typeNumber", StringType, nullable = true),
          StructField("typeVariant", StringType, nullable = true),
          StructField("typeVersion", StringType, nullable = true)
        )
      ),
      nullable = true
    )

  val itemSignalsStruct: StructType =
    StructType(
      Seq(
        StructField("type", StringType, nullable = true),
        StructField("code", StringType, nullable = true),
        StructField("message", StringType, nullable = true)
      )
    )

  val itemStruct: StructField =
    StructField(
      "item",
      StructType(
        Seq(
          StructField(
            "alsoKnownAs",
            ArrayType(alsoKnownAsStruct),
            nullable = true
          ),
          StructField("batch", StringType, nullable = true),
          StructField(
            "customExtension",
            MapType(StringType, StringType),
            nullable = true
          ),
          StructField("identifier", identifierStruct, nullable = true),
          StructField("processingCode", LongType, nullable = true),
          StructField("resultCode", LongType, nullable = true),
          StructField("signals", ArrayType(itemSignalsStruct), nullable = true),
          StructField("typeNumber", StringType, nullable = true),
          StructField("typeVariant", StringType, nullable = true),
          StructField("typeVersion", StringType, nullable = true)
        )
      ),
      nullable = true
    )

  val progressStruct: StructField =
    StructField(
      "progress",
      StructType(
        Seq(
          StructField("processId", StringType, nullable = true),
          StructField("processName", StringType, nullable = true),
          StructField("state", StringType, nullable = true),
          StructField("step", StringType, nullable = true)
        )
      ),
      nullable = true
    )

  val bodyStruct: StructField =
    StructField(
      "body",
      StructType(
        Seq(
          StructField(
            "domainRequests",
            ArrayType(domainRequestsStruct),
            nullable = true
          ),
          groupStruct,
          itemStruct,
          progressStruct
        )
      ),
      nullable = true
    )

  val fullSchema: StructType = StructType(
    Seq(
      headerStruct,
      bodyStruct
    )
  )
}
