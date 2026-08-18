# ServoPromess

Press-in processes with electrical servopresses are used in many AE products.
The detailed process data with xy-curves (e.g. force over distance), sensor data and information about the program steps provide valuable information for the process engineers for optimization of parameters, IDC reduction and anomaly detection.

If data is made available in the analytical platform , many usecases for data analytics and data science can be based on this standardized data.

# Requirements
| Version | Type           | Title                              | Description                                                                                                                                                                                                                                     | References |
|---------|----------------|------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------|
| 1.0     | Functional     | Historical Process Data Ingestion  | Ingest complete Process data for all Promess Servopress results into a centralized analytics platform with historical data retention support up to 2 years. Data should be accessible using SQL interface, Apache Spark, and ODBC connectivity. |            |
| 1.0     | Functional     | Low Latency Data Availability      | Ingest complete Process data for all Promess Servopress results with low latency availability (down to 1 minute) to support near real-time analytics and operational monitoring.                                                                |            |
| 1.0     | Functional     | Standardized Data Structure        | Provide data tables structured similarly to local Promess machine databases, including entities such as Cycle, Curves, Gauges, and Variables.                                                                                                   |            |
| 1.0     | Functional     | MES Data Linkage Support           | Include additional attributes enabling linkage of Servopress data with MES data, including uniquepart_id, location_id, process_number, and referenceKey.                                                                                        |            |
| 1.0     | Functional     | Common Key Based Data Correlation  | Introduce a common key across target tables to enable correlation and querying of all data originating from a single message/event.                                                                                                             |            |
| 1.0     | Non-Functional | Small File Optimization            | Implement a periodic merger job to aggregate small parquet files and optimize Hadoop partitioning and storage efficiency.                                                                                                                       |            |
| 1.0     | Non-Functional | Pipeline Failure Recovery          | Ensure temporary pipeline issues or malfunctions do not result in data loss. Data should remain recoverable for a defined recovery period.                                                                                                      |            |
| 1.0     | Non-Functional | Data Completeness Validation       | Implement a mechanism to validate data completeness between MES data and Servopress pipeline data and continuously monitor discrepancies.                                                                                                       |            |
| 1.0     | Non-Functional | Automated & Scalable Deployment    | Deploy the application and supporting infrastructure using an automated and scalable deployment approach.                                                                                                                                       |            |
| 1.0     | Non-Functional | Dedicated Plant Project Space      | Create a dedicated project space/environment for each AE plant utilizing the machines and pipelines.                                                                                                                                            |            |
| 2.0     | Functional     | Curve Data Standardization         | Transform Curve data according to AE standard format for curve visualization and republish standardized data into the target input topic/pipeline.                                                                                              |            |
| 2.0     | Functional     | Historical Curve Data Reprocessing | Reprocess historical Curve data generated before the introduction of AE standards and load it into standardized target tables.                                                                                                                  |            |


# Logical Design
#### Old Architecture
<details>
<summary>Servopromess</summary>
<a href="servopromess.png" target="_blank">
  <img src="servopromess.png" alt="Servopromess Architecture" width="1300" />
</a></details>

<b>Note: Follows General architecture as shown in<b>  @ref:[architecture](../../architecture.md)
