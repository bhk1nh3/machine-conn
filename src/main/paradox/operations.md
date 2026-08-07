<!---

	Copyright (c) 2026 Robert Bosch GmbH and its subsidiaries.
	This program and the accompanying materials are made available under
	the terms of the Bosch Internal Open Source License v4
	which accompanies this distribution, and is available at
	http://bios.intranet.bosch.com/bioslv4.txt

-->

# Operations

This page summarizes the operational setup for the Machine Connectivity pipeline, including available monitoring,
support model, and handover checklist items for sustainable operations.

## Handover checklist

Standard monitoring definitions are documented here: [USC BYOX Monitoring Concept](https://inside-docupedia.bosch.com/confluence/spaces/AEProjectHouseDesignTest/pages/5800958293/USC+BYOX+Monitoring+Concept).

| Topic                     | Element                          | Pipeline implementation                                                                                    | Reference / note                                                                                                                                                                               |
|---------------------------|----------------------------------|------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Monitoring                | Application monitoring           | Application heartbeat is monitored as job run status in BYOX.                                              | Standard definitions in [USC BYOX Monitoring Concept](https://inside-docupedia.bosch.com/confluence/spaces/AEProjectHouseDesignTest/pages/5800958293/USC+BYOX+Monitoring+Concept).             |
| Monitoring                | Tables / data latency            | Alerts are triggered if a table is not updated within 1 hour at `sap_plant_id` level.                      | Standard definitions in [USC BYOX Monitoring Concept](https://inside-docupedia.bosch.com/confluence/spaces/AEProjectHouseDesignTest/pages/5800958293/USC+BYOX+Monitoring+Concept).             |
| Monitoring                | Data completeness                | Missing offsets are computed from incrementing offsets and completeness is calculated in target tables.    | Standard definitions in [USC BYOX Monitoring Concept](https://inside-docupedia.bosch.com/confluence/spaces/AEProjectHouseDesignTest/pages/5800958293/USC+BYOX+Monitoring+Concept).             |
| Monitoring                | Messaging layer (Kafka / Solace) | Incoming and outgoing data is monitored for all Solace and Kafka topics (SMM).                             | Standard definitions in [USC BYOX Monitoring Concept](https://inside-docupedia.bosch.com/confluence/spaces/AEProjectHouseDesignTest/pages/5800958293/USC+BYOX+Monitoring+Concept).             |
| Monitoring                | Data availability                | Freshness data is aggregated day-wise for availability tracking.                                           | Standard definitions in [USC BYOX Monitoring Concept](https://inside-docupedia.bosch.com/confluence/spaces/AEProjectHouseDesignTest/pages/5800958293/USC+BYOX+Monitoring+Concept).             |
| Monitoring                | Monitoring concept               | Monitoring concept covers data loss detection, data availability, and pipeline health.                     | Databricks dashboards.                                                                                                                                                                         |
| Monitoring                | Monitoring tool                  | Monitoring and alerting are available; first version with health and availability checks is implemented.   | For local pipelines, monitoring is not mandatory but recommended. Recommended tool: Databricks.                                                                                                |
| Support                   | Support concept                  | Responsible support unit and communication channel are defined.                                            | Covered under standard MSD support concept: [USC MAP BYOX Operations](https://inside-docupedia.bosch.com/confluence/spaces/AEProjectHouseDesignTest/pages/5880122056/usc+map+byox+operations). |
| Support                   | Support time required            | Support time window is defined and aligned with pipeline requirements.                                     | See standard support concept.                                                                                                                                                                  |
| Resources of SBBs         | Planned needed resources         | Compute, storage, and memory needs are identified and optimized during development based on observations.  | Checked during pipeline development.                                                                                                                                                           |
| Data retention and backup | Retention and backup concept     | Retention policy and cleanup concept are included in requirements; backup needs are covered when required. | Defined as per data requirements (Block 3): 24 months. As of v1.0.0, this is not enforced yet.                                                                                                 |
| Ops - Dev teams           | Further pipeline development     | Ops and Development communication is established to feed operational issues into improvements.             | Covered during regular exchange between Ops and Dev team.                                                                                                                                      |