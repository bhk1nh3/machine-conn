<!---

	Copyright (c) 2026 Robert Bosch GmbH and its subsidiaries.
	This program and the accompanying materials are made available under
	the terms of the Bosch Internal Open Source License v4
	which accompanies this distribution, and is available at
	http://bios.intranet.bosch.com/bioslv4.txt

-->

# Design and Architecture

The following sections show a high-level design of the PLC energydata pipeline and how it evolved over time.
Not every version introduced architectural changes, so only selected versions are depicted here.

---

## Detailed Design

<a href="plc_energydata.png" target="_blank">
<img src="plc_energydata.png" alt="PLC Energydata Architecture" width="1500" />
</a>

- There are multiple options to connect energy consumption sensors / meters to the (analytical) data landscape
- Many existing lines do either not contain energy consumption sensors or do not offer any way to expose / connect this data 
- The basic requirement is that lines / machines / devices provide data in the structure depicted below. If that is not possible, a pre-processing step can be added to bring data into this structure, before further sending it to MAP
