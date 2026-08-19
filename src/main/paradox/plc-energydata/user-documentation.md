<!---

    Copyright (c) 2024 Robert Bosch GmbH and its subsidiaries.
    This program and the accompanying materials are made available under
    the terms of the Bosch Internal Open Source License v4
    which accompanies this distribution, and is available at
    http://bios.intranet.bosch.com/bioslv4.txt

-->

# User Documentation

## Data Access

This chapter helps users find, understand and use data provided by this pipeline.
You can find generic information related to MAP [here](https://pages.github.boschdevcloud.com/TPE7RT/map_tutorial/index.html).

---


## Rollout Status

Legend:

- ✓ – done
- ★ – planned
- ✖ – not planned
- – – not applicable (e.g. value stream does not exist)

Rollout overview:

| Plant | Status | Available since version |
|-------|--------|-------------------------|
| AnP   | ✓      | v2.0.0                  |

---

## Data Model

- In this section, a small Entity‑Relationship like model should be given, showing how this data
  can be related to other data available via standard pipelines (if at all).

---

## Available Delta Tables / Views

The following views are available for users interested in PLC Energy data.

| Content    | Table / View                                                    |                                                                                                                                                        
|------------|-----------------------------------------------------------------|
| Structured | `bmlpdp_x_me_emea_p.x_energydata_raw_structured.plc_energydata` |
| Views      | `bmlpdp_x_me_emea_p.x_energydata_harmonization.plc_energydata`  |                                                                                                                 

---