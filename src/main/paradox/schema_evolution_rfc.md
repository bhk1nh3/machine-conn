<!---

	Copyright (c) 2026 Robert Bosch GmbH and its subsidiaries.
	This program and the accompanying materials are made available under
	the terms of the Bosch Internal Open Source License v4
	which accompanies this distribution, and is available at
	http://bios.intranet.bosch.com/bioslv4.txt

-->

# RFC: Schema Evolution

**Proposer:** Sweta Kumari Rawani (SwetaKumari.Rawani@in.bosch.com)

## Problem Statement

VASAPI streaming pipelines read JSON from Kafka and write to Delta Lake. The Delta table schema is fixed at creation
time. When a new field appears in the Kafka message, the pipeline throws `AnalysisException: schema mismatch` and the
stream **stops immediately** — causing data loss until the pipeline is fixed and restarted.

Adding `mergeSchema=true` alone is a common misconception. VASAPI pipelines have 4 independent stages — each must
explicitly declare the new column. Missing any single layer results in either silent NULL (data loss with no error) or a
stream crash.

## Goals

- Enable safe addition of new columns to any VASAPI pipeline without stream interruption
- Define the **4-layer rule** that must be followed for every schema change
- Document implementation steps for both pipeline types (Custom Scala and Config-Only)
- Validate end-to-end on real deployed pipelines with real Kafka data

## Non Goals

- Column type changes (INT→LONG, STRING→INT) — not supported by mergeSchema
- Column renaming or removal
- Changes to upstream Kafka producers
- Auto Loader / schemaEvolution rescue mode (separate feature)

## Proposed Solution

Update **4 layers** in the pipeline configuration when adding a new column:

| Layer             | File                                                  | If missing               |
|-------------------|-------------------------------------------------------|--------------------------|
| 1. Schema         | `spark_schema_*.json` or `*SparkSchema.scala`         | Column = NULL (silent)   |
| 2. Transformation | `transformations.conf` SQL or `*Transformation.scala` | Column = NULL (silent)   |
| 3. Table DDL      | `tables.conf`                                         | Column absent from table |
| 4. mergeSchema    | `raw.conf` → `mergeSchema: "true"`                    | Stream crash             |

Data flow: `Kafka message → Schema extracts field → Transformation passes it → Delta stores it`

If the Kafka message does NOT have the field → column = `NULL` (no error). Data flows automatically once Kafka starts
sending the field.

## Architecture

### Two Pipeline Types

| Pipeline                                    | Type                      | How to identify                                    |
|---------------------------------------------|---------------------------|----------------------------------------------------|
| machine-conn OPP                            | **Type A** — Custom Scala | Has `*SparkSchema.scala` + `*Transformation.scala` |
| smt, mws, mes-matdb, mes-tooldb, mes-dp-qdb | **Type B** — Config-Only  | Has `spark_schema_*.json` + `transformations.conf` |

### Type A — Custom Scala (machine-conn OPP)

4 source files + test files. Requires Scala compilation + CI.

| Step | File                    | Add                                                              |
|------|-------------------------|------------------------------------------------------------------|
| 1    | `*SparkSchema.scala`    | `StructField("field_name", StringType, nullable = true)`         |
| 2    | `*Transformation.scala` | `col("domain_req.content.field_name").alias("field_name")`       |
| 3    | `tables.conf`           | `field_name STRING COMMENT '...'` (backtick if reserved keyword) |
| 4    | `raw.conf`              | `mergeSchema: "true"` in options block                           |

### Type B — Config-Only (smt, mws, mes-matdb)

4 config files only. No Scala compilation needed.

| Step | File                        | Add                                                            |
|------|-----------------------------|----------------------------------------------------------------|
| 1    | `spark_schema_<table>.json` | `{ "name": "FIELD_NAME", "type": "string", "nullable": true }` |
| 2    | `transformations.conf`      | `field_name,` in SQL SELECT                                    |
| 3    | `tables.conf`               | `field_name STRING COMMENT '...'`                              |
| 4    | `raw.conf`                  | `mergeSchema: "true"` in options block                         |

## Key Design Decisions

| Decision                                    | Reasoning                                                                      |
|---------------------------------------------|--------------------------------------------------------------------------------|
| All 4 layers mandatory                      | Any single missing layer causes silent NULL or crash. No shortcut possible.    |
| Always `nullable = true`                    | Existing rows cannot retroactively satisfy NOT NULL constraint.                |
| mergeSchema in `raw.conf`                   | Sink-level option — only place where Delta write happens.                      |
| StructField name = JSON key (Type A)        | `from_json` matches by field name, not alias. Mismatch = silent NULL.          |
| UPPERCASE in schema JSON (Type B)           | Kafka producer sends UPPERCASE keys. Spark SQL is case-insensitive for SELECT. |
| Reserved keywords use backticks in DDL only | Scala `col()` API does not need backticks; SQL DDL does.                       |

## Risks and Mitigations

| Risk                                    | Impact                          | Mitigation                                         |
|-----------------------------------------|---------------------------------|----------------------------------------------------|
| Incomplete 4-layer change (silent NULL) | Data loss with no error         | Code review checklist: verify all 4 files          |
| JSON key mismatch (Type A)              | `FIELD_NOT_FOUND` runtime error | StructField name must match JSON key exactly       |
| Type conflict (INT→LONG)                | `DELTA_FAILED_TO_MERGE_FIELDS`  | Only add new columns; never change existing types  |
| Reserved keyword in DDL                 | SQL parse error                 | Check if column name is SQL keyword; use backticks |
| NOT NULL on evolution column            | Write fails for existing rows   | Always use `nullable = true`                       |

## Future Work

- Type widening support via `delta.feature.typeWidening` table property
- Column rename/drop via `delta.columnMapping.mode = name`
- Auto Loader `schemaEvolutionMode = rescue` integration for source-side schema detection
- Automated 4-layer validation in CI (lint check that all 4 files are updated together)

---

## Validation Results

| Pipeline                  | Table                              | Columns Added                   | Result                          |
|---------------------------|------------------------------------|---------------------------------|---------------------------------|
| machine-conn OPP (Type A) | `opp_base_e2103ca82532d25d`        | `order` STRING, `select` STRUCT | 55→57 cols, no data loss        |
| mes-matdb (Type B)        | `mes_job_control_2ed2cfb7661383e9` | `name` STRING                   | Column present, NULL (expected) |

