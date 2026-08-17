<!---

	Copyright (c) 2026 Robert Bosch GmbH and its subsidiaries.
	This program and the accompanying materials are made available under
	the terms of the Bosch Internal Open Source License v4
	which accompanies this distribution, and is available at
	http://bios.intranet.bosch.com/bioslv4.txt

-->

@@@ index

* [User Documentation](user-documentation.md)
* [Use case overview](use-case-overview.md)
* [Requirements](requirements.md)
* [Design and Architecture](architecture.md)
* [Testing strategy](testing-strategy.md)
* [Releases](releases.md)
* [Operations](operations.md)
* [Customer Reviews](customer-reviews.md)
* [Developer reference](developer-reference.md)

@@@

# Machine Connectivity pipeline

The pipelines where in machine data from ME(Mobility Electronics) plants is forwarded to message broker(kafka) is grouped as Machine Connectivity Pipeline.


<div>
  <div class="meta-badge meta-badge--success">
    <div class="meta-label">Status</div>
    <div class="meta-value">Production Ready</div>
  </div>
  <div class="meta-badge">
    <div class="meta-label">Environment</div>
    <div class="meta-value">
      <a href="https://inside-docupedia.bosch.com/confluence/spaces/AEProjectHouseDesignTest/pages/4925588371/flow+ME+Edge+Platform" target="_blank" rel="noopener noreferrer"> Flow /</a>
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

## Pipeline Modules

<div class="bottom-cards">
  <div class="wide-card">
    <h3> Curvedata Generic</h3>
    <p><a href="curvedata-generic/index.html"><strong>View Overview</strong></a></p>
  </div>
  <div class="wide-card">
    <h3> Curvedata OPP</h3>
    <p><a href="curvedata-opp/index.html"><strong>View Overview</strong></a></p>
  </div>
  <div class="wide-card">
    <h3> CLDA</h3>
    <p><a href="clda/index.html"><strong>View Overview</strong></a></p>
  </div>
  <div class="wide-card">
    <h3> PLC Energydata</h3>
    <p><a href="plc-energydata/index.html"><strong>View Overview</strong></a></p>
  </div>
</div>

### Quick Navigation

<div class="callout tip">
  <div class="callout-title">Quick Start</div>
  <p>Use the navigation menu on the left to explore user documentation, architecture, and lifecycle guides.</p>
</div>

<div class="bottom-cards">
  <div class="wide-card">
    <h3>Quick Access</h3>
    <ul>
      <li><a href="user-documentation.html">User documentation</a></li>
      <li><a href="user-documentation.html#data-access">Data Access</a></li>
      <li><a href="user-documentation.html#rollout-status">Rollout status</a></li>
      <li><a href="testing-strategy.html">Testing Strategy</a></li>
      <li><a href="releases.html">Releases & Changelog</a></li>
    </ul>
  </div>
  <div class="wide-card">
    <h3>Further Resources</h3>
    <ul>
      <li><a href="scaladoc-index.html">API documentation</a></li>
      <li><a href="architecture.html">Architecture Guide</a></li>
      <li><a href="https://pages.github.boschdevcloud.com/bios-asc/flow-connectors/machine-process-converters/opp/index.html" target="_blank" rel="noopener noreferrer">OPP Converter</a></li>
      <li><a href="operations.html">Operational Guides</a></li>
      <li><a href="developer-reference.html">Developer Reference</a></li>
    </ul>
  </div>
</div>

---

## Pipeline Responsible

| Role                        | Name                                                                                                                                                              |
|-----------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Product Owner**           | TBD                                                                                                                                                               |
| **Technical Product Owner** | [Durgappa Naik Poornima (ME/MSD-DA2-IN)](mailto:poornimadurgappa.naik@in.bosch.com)|
| **Contributors**            | [Mansoor Beig Muskan](mailto:MansoorBeig.Muskan@in.bosch.com)|
| **Pipeline Architect**      | [Kreitschmann Andreas (ME/MSD-DA1-IN)](mailto:andreas.kreitschmann@de.bosch.com)       |
| **Operations Responsible**  | [Shanjeev Rajendran (ME/MSD-DA2-IN)](mailto:rajendran.shanjeev@in.bosch.com)                                                                                      |
| **ME Global Pipeline**      | Yes                                                                                                                                                               |