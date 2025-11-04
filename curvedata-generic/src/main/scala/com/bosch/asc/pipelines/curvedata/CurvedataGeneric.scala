/*
 * Copyright (c) 2025. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.curvedata

//import com.bosch.asc.pipelines.curvedata.udfs.CurveDataGenericUdf
import com.bosch.asc.pipelines.machineconn.BasePipeline

object CurvedataGeneric extends BasePipeline {

  /*override def registerCustomUDFs(): Unit = {
    CurveDataGenericUdf.register()
  }*/

  /** Main method for the Pipeline.
    *
    * @param args
    *   command line arguments
    */
  def main(args: Array[String]): Unit = {
    run(args.headOption)
  }
}
