/*
 * Copyright (c) 2024. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.machineconn.model

/** Metadata attributes for one plant
  *
  * @param sapPlantId
  *   SAP plant id
  * @param plantName
  *   plant short name, e.g., RtP2
  */
final case class Plant(
    sapPlantId: String,
    plantName: String,
    ianaTimezone: String,
    kafkaClusterName: String
)
