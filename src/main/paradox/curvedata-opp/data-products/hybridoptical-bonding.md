# Hybrid Optical Bonding


# Requirements

| Version | Type                      | Title                                 | Description                                                                                                                                                                                     | References                                                                                                                                                                                                              |
|---------|---------------------------|---------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 1.0.0   | Functional/Non-Functional | Data requirements                     | Pipeline related info like retention,data source and it's update frequency,data governence and data volume needs to be defined clearly.                                                          | [Hybrid Optical Bonding](https://inside-docupedia.bosch.com/confluence/spaces/AEDataManagement/pages/2580952403/Hybrid+Bonding+-+PgP1)<br> Epic: [PJASC-7273](https://rb-tracker.bosch.com/tracker01/browse/PJASC-7273) |
| 1.0.0   | Functional                | Initial Machine Data Ingestion to MAP platform | The pipeline must support ingestion of machine data from all supported plant locations.                  |                                                                                                                                                                                                                         |
| 1.0.0   | Functional                |Provide data with short latency ( < 15 min ) |  Some use cases need to access data with lower latency to take corrective actions in production. Since these use cases are still human-centered (a person needs to take action).                                                                                                                                                                                               |                                                                                                                                                                                                                         |
| 1.0.0   | Non-Functional            | Data Quality Monitoring               | As per data requirements, this pipeline requires a data completeness check. It should be measured and reported continuously how well the pipeline does with regard to this data quality metric. | [PJASC-15866](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15866)                                                                                                                                                |
| 2.0.0   | Functional                | Onboard OPP data to MAP               | Ingest machine data into MAP in OPP format.                                                                                                                                                     | [PJASC-15512 ](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15512)                                                                                                                                               |
| 2.9.1   | Functional                | create user view on top of OPP tables | For process such as HOB, atlas copco, zwick , etc., derive view as per user requirement.                                                                                                        | [PJASC-16144 ](https://rb-tracker.bosch.com/tracker01/browse/PJASC-16144)                                                                                                                                               |






# Logical Design
### (0)  Machine Configuration

Source machine:

| Name                         | value                |
|------------------------------|----------------------|
| Data source mes location     | L216_14620           |           |
| Data source machine supplier | prematec             |
| Data source type             | .JSON (via WebScada) |
| Process prefix               | OPB                  |
* Configuration of machine for json file: NodeRed
    * File share as input for Webscada:

       *  "\\pg0vm00021\00 software\HOB : Access Controlled vm in PgP1"

### (1) WebScada
This machine cannot send data directly to a message broker which is why a a process / application / tool is required to take care of this → NodeRed as AE standard is chosen

<a href="hob_nodered.png" target="_blank">
  <img src="hob_nodered.png" alt="NodeRed Flow " width="1300" />
</a>

### (2) architecture
<b>Note: Follows General architecture as shown in<b>  @ref:[architecture](../../architecture.md)