# Radar

# Requirements

| Version | Type                      | Title                                          | Description                                                                                                                                                                                                    | References                                                                                                                                             |
|---------|---------------------------|------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|
| 1.0.0   | Functional/Non-Functional | Data requirements                              | [CSS XML radar](https://inside-docupedia.bosch.com/confluence/spaces/AEDataManagement/pages/2347580433/CCS+XML+Radar)<br> comment → needs to be revisited (e.g. data completeness 100% does not seem required) | Epic: [PJASC-6096](https://rb-tracker.bosch.com/tracker01/browse/PJASC-6096)<br>[PJASC-9248](https://rb-tracker.bosch.com/tracker01/browse/PJASC-9248) |
| 1.0.0   | Functional                | Initial Machine Data Ingestion to MAP platform | The pipeline must support ingestion of machine data from all supported plant locations.                                                                                                                        |                                                                                                                                                        |
| 1.0.0   | Functional                | Provide data with short latency ( < 5 min )    | Some use cases need to access data with lower latency to take corrective actions in production. Since these use cases are still human-centered (a person needs to take action).                                |                                                                                                                                                        |
| 1.0.0   | Non-Functional            | Data Quality Monitoring                        | As per data requirements, this pipeline requires a data completeness check. It should be measured and reported continuously how well the pipeline does with regard to this data quality metric.                | [PJASC-15866](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15866)<br>[PJASC-15856](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15856)   |
| 2.0.0   | Functional                | Onboard OPP data to MAP                        | Ingest machine data into MAP in OPP format.                                                                                                                                                                    | [PJASC-14563 ](https://rb-tracker.bosch.com/tracker01/browse/PJASC-14563)                                                                              |
| 2.9.1   | Functional                | create user view on top of OPP tables          | Created views by filtering data from OPP tables with prefix CSS                                                                                                                                                | [PJASC-15316](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15316)                                                                               |




# Logical Design
#### Old Architecture
<details>
<summary>RADAR</summary>
<a href="radar_architecture.png" target="_blank">
  <img src="radar_architecture.png" alt="Radar Architecture" width="1300" />
</a></details>

<b>Note: Follows General architecture as shown in<b>  @ref:[architecture](../../architecture.md)
