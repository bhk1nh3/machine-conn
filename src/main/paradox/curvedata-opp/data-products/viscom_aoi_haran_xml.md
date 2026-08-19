# Viscom AOI Haran 

# Requirements


| Version | Type                      | Title                                          | Description                                                                                                                                                                                     | References                                                                                                                  |
|---------|---------------------------|------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------|
| 1.0.0   | Functional/Non-Functional | Data requirements                              | Pipeline related info like retention,data source and it's update frequency,data governence and data volume needs to be defined clearly.                                                         | [PM5 - VISCOM XML](https://inside-docupedia.bosch.com/confluence/spaces/AEDataManagement/pages/3088370150/PM5+-+VISCOM+XML) |
| 1.0.0   | Functional                | Initial Machine Data Ingestion to MAP platform | The pipeline must support ingestion of machine data from all supported plant locations.                                                                                                         |                                                                                                                             |
| 1.0.0   | Functional                | Provide data with short latency ( < 5 min )    | Some use cases need to access data with lower latency to take corrective actions in production. Since these use cases are still human-centered (a person needs to take action).                 |                                                                                                                             |
| 1.0.0   | Non-Functional            | Data Quality Monitoring                        | As per data requirements, this pipeline requires a data completeness check. It should be measured and reported continuously how well the pipeline does with regard to this data quality metric. | [PJASC-15866](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15866)                                                    |
| 2.0.0   | Functional                | Onboard OPP data to MAP                        | Ingest machine data into MAP in OPP format.                                                                                                                                                     | [PJASC-14972 ](https://rb-tracker.bosch.com/tracker01/browse/PJASC-14972)                                                   |
| 2.9.1   | Functional                | create user view on top of OPP tables          | Created views by filtering data from OPP tables with prefix "aoi"                                                                                                                               | [PJASC-16111](https://rb-tracker.bosch.com/tracker01/browse/PJASC-16111)                                                    |




# Logical Design

### (0)  Machine Configuration

Source machine:

| Name                         | value                                                                                                                                                                                             |
|------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Data source mes location     | 153.58.454 (Haran Sintering PM5)<br>154.115.440 (Haran Bonding PM5)<br>152.206.440 (Haran Laserbonding Cooler)<br>173.220.454 (Haran Sintering PM6)<br>166.550.440 (Haran Bonding PM6)            |
| Data source Imagepipeline    | 153.57.419 (AOI Sintering PM5 - not yet connected!)<br>154.114.430 (AOI Bonding PM5)<br>152.205.430 (AOI Laserbonding Cooler)<br>173.215.419 (AOI Sintering PM6)<br>166.545.430 (AOI Bonding PM6) |
| Data source machine supplier | Viscom                                                                                                                                                                                            |
| Data source type             | .JSON (processed by machine application)                                                                                                                                                          |
| Process prefix               | aoi  <br/>                                                                                                                                                                                        |

Follows General architecture as shown in @ref:[architecture](../../architecture.md)