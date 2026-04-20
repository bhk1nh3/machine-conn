<!---

    Copyright (c) 2024 Robert Bosch GmbH and its subsidiaries.
    This program and the accompanying materials are made available under
    the terms of the Bosch Internal Open Source License v4
    which accompanies this distribution, and is available at
    http://bios.intranet.bosch.com/bioslv4.txt

-->

# User Documentation for MAP

## Data Access

This chapter helps users find, understand, and use data provided by this pipeline.
You can find generic information on required IdM roles for MAP [here](https://pages.github.boschdevcloud.com/TPE7RT/map_tutorial/index.html).

---

## Rollout Status

**Legend:**

- ✓ – done
- ★ – planned
- ✖ – not planned
- – – not applicable (e.g. value stream does not exist)

**Rollout overview:**

| MAP‑Databricks    | Plant | Status | Available since version |
|-------------------|-------|--------|------------------------|
| dbw-me-bmlp-d4s-p | RtP2  | ✓      | v2.0.0                 |
| dbw-me-bmlp-d4s-p | BrgP  | ✓      | v2.0.0                 |
| dbw-me-bmlp-d4s-p | SzP   | ✓      | v2.0.0                 |
| dbw-me-bmlp-d4s-p | AnP   | ✓      | v2.0.0                 |
| dbw-me-bmlp-d4s-p | HtvP  | ✓      | v2.0.0                 |
| dbw-me-bmlp-d4s-p | CeaP  | ✓      | v2.0.0                 |
| dbw-me-bmlp-d4s-p | SzhP1 | ✓      | v2.0.0                 |
| dbw-me-bmlp-d4s-p | Nh3P  | ✓      | v2.0.0                 |
| dbw-me-bmlp-d4s-p | MdP   | ✖      |                        |
| dbw-me-bmlp-d4s-p | CljP  | ✖      |                        |
| dbw-me-bmlp-d4s-p | JuP1  | ✓      | v2.0.0                 |
| dbw-me-bmlp-d4s-p | PgP   | ✓      | v2.0.0                 |
| dbw-me-bmlp-d4s-p | WuJ   | ✖      |                        |

**Pipeline/Data Product wise Rollout Overview:**

| Pipeline / Data Product                 | RtP2 | BrgP | SzP | AnP | HtvP | CeaP | SzhP1 | Nh3P | MdP | CljP | JuP1 | PgP | WuJ |
|-----------------------------------------|:----:|:----:|:---:|:---:|:----:|:----:|:-----:|:----:|:---:|:----:|:----:|:---:|:---:|
| Hybrid Optical Bonding                  |      |      |     |     |      |      |       |      |     |      |      | ✓   |     |
| Viscom AOI XML (VPC)                    | ✓    |      |     |     |      |      |       |      |     |      |      |     |     |
| Atlas Copco Tightening Data             |      |      |     |     |      |      |       |      |     |      |      | ✓   |     |
| Rexroth Tightening Data                 |      |      | ✓   | ✓   | ✓    |      |       | ✓    |     |      |      |     |     |
| Cluster 2 Data Pipelines                |      |      |     | ✓   |      |      |       |      |     |      |      |     |     |
| Viscom AOI Haran XML                    | ✓    |      |     |     | ✓    |      |       |      |     |      |      |     |     |
| Automold Transfermolding                | ✓    |      |     |     | ✓    |      |       |      |     |      |      |     |     |
| Pressin Servopress Machine Connectivity |      |      |     | ✓   |      |      |       |      |     |      |      |     |     |
| CCS XML Radar                           | ✓    | ✓    |     |     | ✓    |      |       | ✓    |     |      | ✓    |     |     |
| Curvedata Generic Pipeline              |      |      |     | ✓   |      |      |       |      |     |      |      |     |     |
| Curvedata OPP pipeline                  | ✓    | ✓    | ✓   | ✓   | ✓    |      |       | ✓    |     | ✓    | ✓    | ✓   |     |
| Ultrasonic Pin welding                  | ✓    |      |     |     |      |      |       |      |     |      |      |     |     |
| PROSI Wire Bonding                      | ✓    |      |     |     |      |      |       |      |     |      |      |     |     |
| Wire(kns) Bonding                       | ✓    |      |     |     |      |      |       |      |     |      |      |     |     |
| Short circuit test process curves       | ✓    |      |     |     |      |      |       |      |     |      |      |     |     |
| Laser beam welding(PMoC)                | ✓    |      |     |     |      |      |       |      |     |      |      |     |     |
| Zwick Tool Measurement                  | ✓    |      |     |     |      |      |       |      |     |      |      |     |     |

---

## Data Model

In this section, an entity‑relationship-like model should be given, showing how this data can be related to other data available via standard pipelines (if at all).

---

## Data Structure

The tables below are created and optimized for analytical purposes.

---

## Available Delta Tables / Views

| Pipeline/Source                    | Catalog/Database                              | Table/View (Live)                     | Historic Data                             | End User Access | Comment                                                                                  |
|------------------------------------|-----------------------------------------------|---------------------------------------|--------------------------------------------|----------------|------------------------------------------------------------------------------------------|
| Hybrid Optical Bonding             | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `hob_locationresults_loader`          | `hob_locationresults_loader_historic`      | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `hob_locationresults_mitsplc`         | `hob_locationresults_mitsplc_historic`     | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `hob_locationresults_unloader`        | `hob_locationresults_unloader_historic`    | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Viscom AOI XML (former VPC)        | `bmlpdp_x_me_emea_p.x_machine_harmonization`  |                                       | `oi_viscom_vpc_historic`                  | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Atlas Copco Tightening             | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `scr_atlas_copco_tightening`          | `scr_atlas_copco_tightening_historic`      | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Rexroth Tightening Data            | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `scr_tightening_rexroth_controller`   | `scr_tightening_rexroth_controller_historic`| ✓              | Row-level security; partition: `sap_plant_id`                                            |
| CLDA                               | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `xts_cycletime`                       | `xts_cycletime`                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `twa_laserwelding_process_clda`       |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `environment_cabinet`                 | `environment_cabinet_historic`             | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `adt_2kscrewpump_pumpusage_clda`      |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `adt_2kscrewpump_needlecheck_clda`    |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `adt_2kscrewpump_dispensing_clda`     |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `adt_2kscrewpump_weightcheck_clda`    |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `smp_performancedata_clda`            |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `twa_laserwelding_process_pre_clda`   |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `twa_laserwelding_process_post_clda`  |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| VISCOM AOI HARAN XML               | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `oi_viscom_xml_events`                | `oi_viscom_xml_events_historic`            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Automold transfermolding           | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `tfm_asmpt_aoi`                       | `tfm_asmpt_aoi_historic`                   | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `tfm_asmpt_media`                     | `tfm_asmpt_media_historic`                 | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `tfm_asmpt_error`                     | `tfm_asmpt_error_historic`                 | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `tfm_asmpt_degating`                  | `tfm_asmpt_degating_historic`              | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `tfm_asmpt_cleaning`                  | `tfm_asmpt_cleaning_historic`              | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `tfm_asmpt_preheating`                | `tfm_asmpt_preheating_historic`            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `tfm_asmpt_performance`               | `tfm_asmpt_performance_historic`           | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `tfm_asmpt_parameterchange`           | `tfm_asmpt_parameterchange_historic`       | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `tfm_asmpt_molding`                   | `tfm_asmpt_molding_historic`               | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Pressin Servopromess               | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `servopress_promess_cycle`            |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `servopress_promess_curves`           |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `servopress_promess_variables`        |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Radar                              | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `ccs_xml`                             | `ccs_xml_historic`                         | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `mrr_xml_raw_vasapi`                  | `mrr_xml_raw_vasapi_historic`              | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Curvedata Generic                  | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `curvedata_generic`                   |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Curvedata OPP                      | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `opp_base`                            |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `opp_process_values`                  |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
|                                    |                                               | `opp_measurement_series`              |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Ultrasonic Pin welding             | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | Currently Available in OPP            |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| PROSI Wire Bonding                 | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | Currently Available in OPP            |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Wire Bonding                       | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | Currently Available in OPP            |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Short circuit test                 | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | Currently Available in OPP            |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| PMoC Schiller (laser beam welding) | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | Currently Available in OPP            |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Zwick measurement tool             | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `tfm_zwickmeasurement`                |                                            | ✓              | Row-level security; partition: `sap_plant_id`                                            |
| Q-DAS                              | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `qdas_shear_bww`                             |                                            | ✓       | Row-level security; partition: `sap_plant_id`                                            |
| Q-DAS                              | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `qdas_wli_ssa`                             |                                            | ✓       | Row-level security; partition: `sap_plant_id`                                            |
| Q-DAS                              | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `qdas_wli_bww`                             |                                            | ✓       | Row-level security; partition: `sap_plant_id`                                            |
| Q-DAS                              | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `qdas_pull_lsb`                             |                                            | ✓       | Row-level security; partition: `sap_plant_id`                                            |
| Q-DAS                              | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `qdas_wli_ldf`                             |                                            | ✓       | Row-level security; partition: `sap_plant_id`                                            |
| Q-DAS                              | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `qdas_wli_lsb`                             |                                            | ✓       | Row-level security; partition: `sap_plant_id`                                            |
| Q-DAS                              | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `qdas_pull_bww`                             |                                            | ✓       | Row-level security; partition: `sap_plant_id`                                            |
| Q-DAS                              | `bmlpdp_x_me_emea_p.x_machine_harmonization`  | `qdas_shear_lsb`                             |                                            | ✓       | Row-level security; partition: `sap_plant_id`                                            |
| All Pipeline                       | `bmlpdp_x_me_emea_p.x_machine_raw_structured` |                         |                       | ✖               | Above views are generated based on tables in raw structured, not to be used by end user. |


---

## Contacts Us

- **Operations:** [Shanjeev Rajendran (ME/MSD-DA2-IN)](mailto:rajendran.shanjeev@in.bosch.com)
- **New requirements & enhancements:** [Durgappa Naik Poornima (ME/MSD-DA2-IN)](mailto:PoornimaDurgappa.Naik@in.bosch.com)
- **Overall product ownership:** [Kreitschmann Andreas (ME/MSD-DA1-IN)](mailto:andreas.kreitschmann@de.bosch.com), [Kumar Rahul (ME/MSD-DA2-IN)](mailto:rahul.kumar2@in.bosch.com)
