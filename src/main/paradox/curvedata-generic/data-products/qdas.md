# Q-DAS

Q-DAS GmbH is a company providing several solutions for SW based technical statistics. It is widely used within Bosch for various applications such as general statistics, machine capability calculations (cmk/ cpk values), SPC measurement and tracking (Statistical process control) or measurement equipment capability calculations.

All calculation backgrounds such as statistically allowed distribution models etc. are centrally defined in collaboration with the central quality departments and pre-defined and pre-selected for all RB users.
# Requirements

| Version | Type                      | Title                                 | Description                                                                                                                                                                                     | References                                                                                                                                             |
|---------|---------------------------|---------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|
| 1.0.0   | Functional/Non-Functional | Data requirements                     | Pipeline related info like retention,data source and it's update frequency,data governence and data volume needs to be defined clearly.                                                          | [PM5-Q-DAS](https://inside-docupedia.bosch.com/confluence/spaces/AEDataManagement/pages/2345220150/PM5+-+Q-DAS)                                        |
| 1.0.0   | Functional                | Initial Machine Data Ingestion to MAP platform | The pipeline must support ingestion of machine data from all supported plant locations.                  |                                                                                                                                                        |
| 1.0.0   | Functional                |Provide data with short latency ( < 15 min ) |  Some use cases need to access data with lower latency to take corrective actions in production. Since these use cases are still human-centered (a person needs to take action).                                                                                                                                                                                               |                                                                                                                                                        |
| 1.0.0   | Non-Functional            | Data Quality Monitoring               | As per data requirements, this pipeline requires a data completeness check. It should be measured and reported continuously how well the pipeline does with regard to this data quality metric. | [PJASC-15866](https://rb-tracker.bosch.com/tracker01/browse/PJASC-15866)                                                                               |
| 2.0.0   | Functional                | Onboard OPP data to MAP               | Ingest machine data into MAP in OPP format.                                                                                                                                                     | [PJASC-14843 ](https://rb-tracker.bosch.com/tracker01/browse/PJASC-14843)<br>[PJASC-14851 ](https://rb-tracker.bosch.com/tracker01/browse/PJASC-14851) |
| 2.9.1   | Functional                | create user view on top of OPP tables | For process such as HOB, atlas copco, zwick , etc., derive view as per user requirement.                                                                                                        | [PJASC-16345 ](https://rb-tracker.bosch.com/tracker01/browse/PJASC-16345)                                                                              |






# Logical Design
### (0)  Machine Configuration

Source Database:

|Q-DAS  || |
|---|-|---|
|Q-DAS plant Overview | P0074(RtP2)|https://inside-docupedia.bosch.com/confluence/x/Ki5dSQ   |
|Database Details RtP2 |Name/ No.: "DB_SPC_PROD_10155_SQL" |   |
|   Get access for user|	Step by step tutorial by CI available|	https://inside-docupedia.bosch.com/confluence/x/As0Qi |


### (1) architecture
* doobie utils is used to connect to qdas (postgres) database
* application will be deployed to central p instance in FLOW environment
* different source/program/recipe are combined to one target table (qdas_wli)

<a href="qdas_architecture.png" target="_blank">
  <img src="qdas_architecture.png" alt="QDAS Architecture " width="1300" />
</a>