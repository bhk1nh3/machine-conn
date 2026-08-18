<!---

	Copyright (c) 2026 Robert Bosch GmbH and its subsidiaries.
	This program and the accompanying materials are made available under
	the terms of the Bosch Internal Open Source License v4
	which accompanies this distribution, and is available at
	http://bios.intranet.bosch.com/bioslv4.txt

-->

# PLC Energydata Pipeline

@@@ index

* [User Documentation](user-documentation.md)
* [Use Case overview](use-case-overview.md)
* [Requirements and Operations](requirements.md)
* [Architecture Overview](architecture.md)
* [Customer Reviews](customer-reviews.md)

@@@

The PLC Energydata Pipeline module persists plc energy data from Kafka into Databricks Iceberg tables.

---


<div>
  <div class="meta-badge meta-badge--success">
    <div class="meta-label">Status</div>
    <div class="meta-value">Production Ready</div>
  </div>
  <div class="meta-badge">
    <div class="meta-label">Environment</div>
    <div class="meta-value">
      <a href="https://adb-4236431387455605.5.azuredatabricks.net/editor/queries/2504148702471419?o=4236431387455605&contextId=sql-editor" target="_blank" rel="noopener noreferrer">MAP</a>
    </div>
  </div>
  <div class="meta-badge">
    <div class="meta-label">Support</div>
    <div class="meta-value">
      <a href="https://teams.microsoft.com/l/channel/19%3A92d702f4f1514bff940bc50d0ce3314a%40thread.tacv2/%F0%9F%A6%B8%F0%9F%8F%BC%20Support%20Squad?groupId=73ef918f-dd24-4aa6-abdb-56b0ab859c1f&tenantId=0ae51e19-07c8-4e4b-bb6d-648ee58410f4" target="_blank" rel="noopener noreferrer">USC</a>
    </div>
  </div>
</div>

---

## Pipeline Responsible

| Role                        | Name                                                                                                                                          |
|-----------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------|
| **Product Owner**           | TBD                                                                                                                                           |
| **Technical Product Owner** | [Durgappa Naik Poornima(ME/MSD-DA2-IN)](mailto:poornimadurgappa.naik@in.bosch.com) , [Timpe Olaf (AnP/MFD1)](mailto:Olaf.Timpe@de.bosch.com)  |
| **Pipeline Architect**      | [Kreitschmann Andreas (ME/MSD-DA1-IN)](mailto:andreas.kreitschmann@de.bosch.com)                                                              |
| **Operations Responsible**  | [Shanjeev Rajendran(ME/MSD-DA2-IN)](mailto:Rajendran.Shanjeev@in.bosch.com)                                                                   |
| **ME Global Pipeline**      | No                                                                                                                                            |