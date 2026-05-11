<!---

	Copyright (c) 2026 Robert Bosch GmbH and its subsidiaries.
	This program and the accompanying materials are made available under
	the terms of the Bosch Internal Open Source License v4
	which accompanies this distribution, and is available at
	http://bios.intranet.bosch.com/bioslv4.txt

-->

# Architecture

The following sections show a high-level design of the Machine Connectivity pipeline and how it evolved over time.
Not every version introduced architectural changes, so only selected versions are depicted here.

---

## Version 2.0 – Flow + MAP

With this version pipeline was migrated to MAP with Confluent Cloud Kafka and Delta tables on Azure
Databricks. In here , a pre-processing app named [OPP converter](https://pages.github.boschdevcloud.com/bios-asc/flow-connectors/machine-process-converters/index.html) was introduced which handled transforming any source format data into standard OPP format.

For more info OPP Converter, see [here](https://pages.github.boschdevcloud.com/bios-asc/flow-connectors/machine-process-converters/index.html)

<a href="architecture_v2.png" target="_blank">
  <img src="architecture_v2.png" alt="Machine Connectivity 2 Architecture" width="1300" />
</a>

## Version 1.0 – Hadoop

In hadoop, individual process/machine data was processed as depicted below( separate streaming pipeline/process).

<a href="architecture_v1.png" target="_blank">
  <img src="architecture_v1.png" alt="Machine Connectivity Version 1 Architecture" width="1300" />
</a>


### Handling of Date & Time (v2.0)

| Column                    | Time zone | Type      | Description                                                                       |
|---------------------------|-----------|-----------|-----------------------------------------------------------------------------------|
| `process_end_timestamp`   | UTC       | timestamp | Event time as received from the source system, converted to UTC in flow converters.|
| `pipeline_processed_date` | UTC       | string    | Date derived from `current_date()`, used as partition column            |

---
