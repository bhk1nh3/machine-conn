# Bww Kns Bonder

# Requirements

| Version | Type                      | Title                                          | Description                                                                                                                                                                                     | References                                                                                                                                                                                               |
|---------|---------------------------|------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 1.0.0   | Functional/Non-Functional | Data requirements                              | Pipeline related info like retention,data source and it's update frequency,data governence and data volume needs to be defined clearly.                                                         | [PM5 - Cu-Bonder](https://inside-docupedia.bosch.com/confluence/spaces/AEDataManagement/pages/1860279263/PM5+-+Cu-Bonder)<br>Epic:[PJASC-5894](https://rb-tracker.bosch.com/tracker01/browse/PJASC-5894) |
| 1.0.0   | Functional                | Initial Machine Data Ingestion to MAP platform | The pipeline must support ingestion of machine data from all supported plant locations.                                                                                                         |                                                                                                                                                                                                          |
| 1.0.0   | Functional                | Provide data with short latency ( < 5 min )    | Some use cases need to access data with lower latency to take corrective actions in production. Since these use cases are still human-centered (a person needs to take action).                 |                                                                                                                                                                                                          |
| 1.0.0   | Non-Functional            | Data Quality Monitoring                        | As per data requirements, this pipeline requires a data completeness check. It should be measured and reported continuously how well the pipeline does with regard to this data quality metric. | [PJASC-15866](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15866)                                                                                                                                 |
| 2.0.0   | Functional                | Onboard OPP data to MAP                        | Ingest machine data into MAP in OPP format.                                                                                                                                                     | [PJASC-14998](https://rb-tracker.bosch.com/tracker01/browse/PJASC-14998)                                                                                                                                 |
| 2.9.1   | Functional                | create user view on top of OPP tables          | Created views by filtering data from OPP tables with prefix "aoi"                                                                                                                               | [PJASC-16345](https://rb-tracker.bosch.com/tracker01/browse/PJASC-16345)                                                                                                                                 |





# Logical Design

### (0)  Machine Configuration

Source machine:

| Name                         | value                                                                                                                                                                                                                                                                                                                        |
|------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Data source mes location     | 154.60.179 (PM5 spacer-bonding)<br>154.91.181 (PM5 aluminium-bonding I)<br>154.93.181 (PM5 aluminium-bonding II)<br>154.101.187 (PM5 copper-bonding I)<br>154.103.187 (PM5 copper-bonding II)<br>154.105.187 (PM5 copper-bonding III)<br>166.520.181 (PM6 aluminium-bonding I)<br>166.530.181 (PM6 aluminium-bonding II)<br> |
| Data source machine supplier | KnS                                                                                                                                                                                                                                                                                                                          |
| Data source type             | .CSV (processed by machine application)                                                                                                                                                                                                                                                                                      |
| Process prefix               | bww  <br/>                                                                                                                                                                                                                                                                                                                   |



<b>Note: Follows General architecture as shown in<b>  @ref:[architecture](../../architecture.md)