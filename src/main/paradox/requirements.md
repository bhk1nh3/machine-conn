<!---

	Copyright (c) 2026 Robert Bosch GmbH and its subsidiaries.
	This program and the accompanying materials are made available under
	the terms of the Bosch Internal Open Source License v4
	which accompanies this distribution, and is available at
	http://bios.intranet.bosch.com/bioslv4.txt

-->
# Requirements

This page summarizes the functional and non-functional requirements for the machine connectivity pipeline across versions.

---

## Overview

The requirements are grouped by release version. For each version you will find:

- **Type**: functional / non-functional
- **Title**: short name of the requirement
- **Description**: details, rationale and notes
- **References**: related JIRA tickets or external documentation

---

## Requirements Table

| Version | Type           | Title                                          | Description                                                                                                                                                                                     | References                                                                      |
|---------|----------------|------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------|
| 1.0.0   | Functional     | Initial Machine Data Ingestion to MAP platform | The pipeline must support ingestion of machine data from all supported plant locations.                                                                                                         | [PJASC-15238](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15238)        |
| 1.0.0   | Non-Functional | Provide data with short latency ( < 15 min )   | Some use cases need to access data with lower latency to take corrective actions in production. Since these use cases are still human-centered (a person needs to take action).                 | Addressed in individual ticket JIRA                                             |
| 1.0.0   | Non-Functional | Data Quality Monitoring                        | As per data requirements, this pipeline requires a data completeness check. It should be measured and reported continuously how well the pipeline does with regard to this data quality metric. | [PJASC-15017](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15017)        |
| 2.0.0   | Functional     | Onboard OPP data to MAP                        | Ingest machine data into MAP in OPP format.                                                                                                                                                     | [PJASC-15106](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15106)        |
| 2.x.x   | Functional     | create user view on top of OPP tables          | For process such as HOB, atlas copco, zwick , etc., derive view as per user requirement.                                                                                                        | EPIC - [PJASC-15701](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15701) |

## Use Case (Process/Machine) Specific Requirement

@@@ index
* [CurveData Generic](curvedata-generic/index.md)
* [CurveData OPP](curvedata-opp/index.md)
* [CLDA](clda/index.md)
* [PLC-EnergyData](plc-energydata/index.md)
@@@