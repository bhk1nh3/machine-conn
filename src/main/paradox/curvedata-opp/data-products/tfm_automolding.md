# TFM Automolding


# Requirements


| Version | Type                      | Title                                 | Description                                                                                                                                                                                     | References                                                                                                                                    |
|---------|---------------------------|---------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------|
| 1.0.0   | Functional/Non-Functional | Data requirements                     | Pipeline related info like retention,data source and it's update frequency,data governence and data volume is maintained here.                                                                  | [TFM - ASM Transfermolding](https://inside-docupedia.bosch.com/confluence/spaces/AEDataManagement/pages/2947059580/TFM+-+ASM+Transfermolding) |
| 1.0.0   | Functional                | Initial Machine Data Ingestion to MAP platform | The pipeline must support ingestion of machine data from all supported plant locations.                                                                                                         |                                                                                                                                               |
| 1.0.0   | Functional                |Provide data with short latency ( < 5 min ) | Some use cases need to access data with lower latency to take corrective actions in production. Since these use cases are still human-centered (a person needs to take action).                 |                                                                                                                                               |
| 1.0.0   | Non-Functional            | Data Quality Monitoring               | As per data requirements, this pipeline requires a data completeness check. It should be measured and reported continuously how well the pipeline does with regard to this data quality metric. | [PJASC-15866](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15866)                                                                      |
| 2.0.0   | Functional                | Onboard OPP data to MAP               | Ingest machine data into MAP in OPP format.                                                                                                                                                     | [PJASC-14305](https://rb-tracker.bosch.com/tracker01/browse/PJASC-14305)                                                                      |
| 2.9.1   | Functional                | create user view on top of OPP tables | For this pipeline views are created filtering prefix tfm.                                                                                                                                       | [PJASC-16119](https://rb-tracker.bosch.com/tracker01/browse/PJASC-16119)                                                                      |



# Logical Design
### (0)  Machine Configuration

Source machine:

| Name                         | value                                                                                                                                    |
|------------------------------|------------------------------------------------------------------------------------------------------------------------------------------|
| Data source mes location     | 167.690.84 (PreHeating)<br>167.690.606 (Molden)<br>167.690.294 (Degating)<br>167.690.459 (AOI)                                           |
| Data source machine supplier | Soft-sps (MAE control based on C++)<br>Paho MQTT library<br>IP: 10.13.127.6 (HMI)<br>IP: 10.13.127 (Vision)<br>IP: 10.13.127.8 (SPS/PLC) |
| Data source type             | .JSON (processed by machine application)                                                                                                 |
| Process prefix               | tfm  <br/>                                                                                                                                    |

### (1) Source Configuration

| Version | Type | Title                                          | Description | References                                                                                                                                    |
|---------|------|------------------------------------------------|-------------|-----------------------------------------------------------------------------------------------------------------------------------------------|
| 1.0.0   |Functional/Non-Functional    | Data Requirements                              |    Pipeline related info like retention,data source and it’s update frequency,data governence and data volume is maintained here.         | [TFM - ASM Transfermolding](https://inside-docupedia.bosch.com/confluence/spaces/AEDataManagement/pages/2947059580/TFM+-+ASM+Transfermolding) |
| 1.0.0   | Functional     | Initial Machine Data Ingestion to MAP platform | The pipeline must support ingestion of machine data from all supported plant locations.             |                                                                                                                                               |
| 1.0.0   | Functional     | Provide data with short latency ( < 5 min )    |  Some use cases need to access data with lower latency to take corrective actions in production. Since these use cases are still human-centered (a person needs to take action).            |                                                                                                                                               |
| 1.0.0   |   Non-Functional   | Data Quality Monitoring                        | As per data requirements, this pipeline requires a data completeness check. It should be measured and reported continuously how well the pipeline does with regard to this data quality metric.             | [PJASC-15866](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15866)                                                                      |
| 2.0.0   | Functional     |  Onboard OPP data to MAP                                               | Ingest machine data into MAP in OPP format.             | [PJASC-14305](https://rb-tracker.bosch.com/tracker01/browse/PJASC-14305)                                                                      |
| 2.9.1   | Functional     |  create user view on top of OPP tables                                               |    For this pipeline views are created filtering prefix tfm.          | [PJASC-16119](https://rb-tracker.bosch.com/tracker01/browse/PJASC-16119)                                                                      |


### (2) Message Definition

Specifications:

  | Name  | Value                                                                                             |
|-------|---------------------------------------------------------------------------------------------------|
|Data source mes location      | 167.690.84 (PreHeating)</br>167.690.606 (Molden)</br>167.690.294 (Degating)</br>167.690.459 (AOI) |
| Data source machine supplier      |  Soft-sps (MAE control based on C++)</br>Paho MQTT library</br>IP: 10.13.127.6 (HMI)</br>IP: 10.13.127 (Vision)</br>IP: 10.13.127.8 (SPS/PLC)                                                                                                  |
| Data source type      |       .JSON (processed by machine application)                                                                                             |
| Process prefix       | tfm                                                                                               |



<b>Note: Follows General architecture as shown in<b>  @ref:[architecture](../../architecture.md) 
