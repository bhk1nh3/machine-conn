# Rexroth Tightening

# Requirements


| Version | Type                      | Title                                          | Description                                                                                                                                                                                     | References                                                                    |
|---------|---------------------------|------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------|
| 1.0.0   | Functional/Non-Functional | Data requirements                              | [Data Requirements Tightening](https://inside-docupedia.bosch.com/confluence/spaces/AEDataManagement/pages/3078182499/scr+Tightening+Curves)                                                    | Epic:[PJASC-10040](https://rb-tracker.bosch.com/tracker01/browse/PJASC-10040) |
| 1.0.0   | Functional                | Initial Machine Data Ingestion to MAP platform | The pipeline must support ingestion of machine data from all supported plant locations.                                                                                                         |                                                                               |
| 1.0.0   | Functional                | Provide data with short latency ( < 15 min )   | Some use cases need to access data with lower latency to take corrective actions in production. Since these use cases are still human-centered (a person needs to take action).                 |                                                                               |
| 1.0.0   | Non-Functional            | Data Quality Monitoring                        | As per data requirements, this pipeline requires a data completeness check. It should be measured and reported continuously how well the pipeline does with regard to this data quality metric. | [PJASC-15866](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15866)      |
| 2.0.0   | Functional                | Onboard OPP data to MAP                        | Ingest machine data into MAP in OPP format.                                                                                                                                                     | [PJASC-15005](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15005)      |
| 2.9.1   | Functional                | create user view on top of OPP tables          | For process such as HOB, atlas copco, zwick , etc., derive view as per user requirement.                                                                                                        | [PJASC-15591 ](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15591)     |





# Logical Design

<a href="rexroth_architecture.png" target="_blank">
  <img src="rexroth_architecture.png" alt="Rexorth Architecture " width="1300" />
</a>

