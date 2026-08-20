# Atlas Copco

# Requirements


| Version | Type                      | Title                                          | Description                                                                                                                                                                                     | References                                                                    |
|---------|---------------------------|------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------|
| 1.0.0   | Functional/Non-Functional | Data requirements                              | [Atlas Copco](https://inside-docupedia.bosch.com/confluence/spaces/AEDataManagement/pages/5222649043/Atlas+Copco)                                                                               | Epic:[PJASC-10040](https://rb-tracker.bosch.com/tracker01/browse/PJASC-10040) |
| 1.0.0   | Functional                | Initial Machine Data Ingestion to MAP platform | The pipeline must support ingestion of machine data from all supported plant locations.                                                                                                         |                                                                               |
| 1.0.0   | Functional                | Provide data with short latency ( < 15 min )   | Some use cases need to access data with lower latency to take corrective actions in production. Since these use cases are still human-centered (a person needs to take action).                 |                                                                               |
| 1.0.0   | Non-Functional            | Data Quality Monitoring                        | As per data requirements, this pipeline requires a data completeness check. It should be measured and reported continuously how well the pipeline does with regard to this data quality metric. | [PJASC-15866](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15866)      |
| 2.0.0   | Functional                | Onboard OPP data to MAP                        | Ingest machine data into MAP in OPP format.                                                                                                                                                     | [PJASC-14986](https://rb-tracker.bosch.com/tracker01/browse/PJASC-14986)      |
| 2.9.1   | Functional                | create user view on top of OPP tables          | created view by capturing records with prefix src                                                                                                                                               | [PJASC-15607 ](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15607)     |






# Logical Design

* The process is a brownfield machine (not running on Nexeed MES, but a similar one called CM-MES)
* This single machine has MT400 PLC systems for operation.
* Our target activity could be carried out by accessing PLC data over a web-Scada interface which outputs JSON files.

<b>Note: Follows General architecture as shown in<b>  @ref:[architecture](../../architecture.md)