-- Copyright (c) 2026 Robert Bosch GmbH and its subsidiaries.
-- This program and the accompanying materials are made available under
-- the terms of the Bosch Internal Open Source License v4
-- http://bios.intranet.bosch.com/bioslv4.txt

-- Required parameters:
--   databricks_catalog_name
--   databricks_bundle_suffix

SET
STATEMENT_TIMEOUT = 43200;

CREATE
TEMPORARY TABLE machine_conn_opp_table_tuning_parameters (
  table_path STRING,
  is_optimize_table_enabled STRING DEFAULT 'true',
  filter_query STRING DEFAULT '',
  zorder_columns STRING DEFAULT '',
  is_vacuum_table_enabled STRING DEFAULT 'false',
  is_vacuum_lited STRING DEFAULT 'false',
  is_analyze_table_enabled STRING DEFAULT 'false',
  is_delta_statistic_enabled STRING DEFAULT 'false',
  is_column_statistic_enabled STRING DEFAULT 'true',
  statistic_columns STRING DEFAULT ''
)
TBLPROPERTIES ('delta.feature.allowColumnDefaults' = 'supported');

INSERT
OVERWRITE machine_conn_opp_table_tuning_parameters (table_path) VALUES
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.curvedata_generic_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.opp_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.environment_cabinet_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.adt_2kscrewpump_dispensing_clda_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.adt_2kscrewpump_pumpusage_clda_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.adt_2kscrewpump_weightcheck_clda_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.adt_2kscrewpump_needlecheck_clda_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.smp_performancedata_clda_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.twa_laserwelding_process_clda_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.twa_laserwelding_process_pre_clda_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.twa_laserwelding_process_post_clda_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.xts_cycletime_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_unstructured', '.lbw_vision_dbc_eps_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_energydata_raw_unstructured', '.plc_energydata_archive', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.opp_base', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.opp_process_values', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.opp_measurement_series', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.curvedata_generic', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.environment_cabinet', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.adt_2kscrewpump_dispensing_clda', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.adt_2kscrewpump_pumpusage_clda', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.adt_2kscrewpump_weightcheck_clda', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.adt_2kscrewpump_needlecheck_clda', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.smp_performancedata_clda', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.twa_laserwelding_process_clda', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.twa_laserwelding_process_pre_clda', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.twa_laserwelding_process_post_clda', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.xts_cycletime', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_machine_raw_structured', '.lbw_vision_dbc_eps', :databricks_bundle_suffix)),
  (concat(:databricks_catalog_name, '.x_energydata_raw_structured', '.plc_energydata', :databricks_bundle_suffix));

SELECT table_path,
       is_optimize_table_enabled,

       CASE
           WHEN contains(table_path, 'curvedata_generic_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'opp_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'environment_cabinet_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'adt_2kscrewpump_dispensing_clda_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'adt_2kscrewpump_pumpusage_clda_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'adt_2kscrewpump_weightcheck_clda_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'adt_2kscrewpump_needlecheck_clda_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'smp_performancedata_clda_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'twa_laserwelding_process_clda_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'twa_laserwelding_process_pre_clda_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'twa_laserwelding_process_post_clda_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'xts_cycletime_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'plc_energydata_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'lbw_vision_dbc_eps_archive') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'opp_base') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'opp_process_values') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'opp_measurement_series') THEN
               'date(pipeline_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'curvedata_generic') THEN
               'date(machine_processed_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'environment_cabinet') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'adt_2kscrewpump_dispensing_clda') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'adt_2kscrewpump_pumpusage_clda') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'adt_2kscrewpump_weightcheck_clda') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'adt_2kscrewpump_needlecheck_clda') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'smp_performancedata_clda') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'twa_laserwelding_process_clda') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'twa_laserwelding_process_pre_clda') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'twa_laserwelding_process_post_clda') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'xts_cycletime') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'plc_energydata') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           WHEN contains(table_path, 'lbw_vision_dbc_eps') THEN
               'date(result_date) BETWEEN date_sub(current_date(), 31) AND date_sub(current_date(), 1)'

           ELSE filter_query
           END AS filter_query,

       zorder_columns,

       CASE
           WHEN extract(DAY FROM current_date()) = 3 THEN 'true'
           ELSE is_vacuum_table_enabled
           END AS is_vacuum_table_enabled,

       is_vacuum_lited,

       CASE
           WHEN extract(DAY FROM current_date()) = 3 THEN 'true'
           ELSE is_analyze_table_enabled
           END AS is_analyze_table_enabled,

       is_delta_statistic_enabled,
       is_column_statistic_enabled,
       statistic_columns

FROM machine_conn_opp_table_tuning_parameters;
