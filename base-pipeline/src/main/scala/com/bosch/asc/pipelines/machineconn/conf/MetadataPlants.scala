/*
 * Copyright (c) 2024. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.machineconn.conf

import com.bosch.asc.pipelines.machineconn.model.Plant
import pureconfig.ConfigSource
import pureconfig.generic.auto._

/** Metadata for all plants
  * @param plants
  *   a collection of [[com.bosch.asc.pipelines.machineconn.model.Plant]]
  *   objects
  */
final case class MetadataPlants(
    plants: Seq[Plant]
)

/** companion object
  */
object MetadataPlants {

  /** convenient constructor for [[MetadataPlants]] loading plant metadata from
    * a config file on the classpath
    * @param confResourcePath
    *   path to the config file on the classpath
    */
  def apply(confResourcePath: String): MetadataPlants = {
    ConfigSource.resources(confResourcePath).load[MetadataPlants] match {
      case Right(value) => value
      case Left(error) =>
        throw new Exception(
          s"Failed to load plant metadata configuration: ${error.toString}"
        )
    }
  }
}
