/*
 * Copyright (c) 2026. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.radar.model

import com.bosch.asc.pipelines.radar.model.DateTimeOps.{
  dateRangeUtc,
  normalizeToDateFormat
}
import enumeratum._
import org.apache.spark.internal.Logging

import scala.util.Try

/** Abstract class for reprocessing source types.
 */
sealed abstract class ReprocessingSource(val configFileName: String)
  extends EnumEntry
    with Logging {

  /** Returns the date parameters based on the reprocessing source.
   *
   * @param fromDate
   *   The start date as a string (yyyy-MM-dd)
   * @param toDate
   *   The end date as a string (yyyy-MM-dd)
   * @return
   *   A tuple of (fromDate, toDate) as strings
   */
  def getDateParams(fromDate: String, toDate: String): Try[(String, String)]
}
object ReprocessingSource extends Enum[ReprocessingSource] {
  val values = findValues
  case object Archive
    extends ReprocessingSource(
      "map-mws-xml-pipeline/historic-process.archive-source.application.conf"
    ) {

    // For Archive source, returns the input dates as-is.
    override def getDateParams(
                                fromDate: String,
                                toDate: String
                              ): Try[(String, String)] =
      Try((normalizeToDateFormat(fromDate), normalizeToDateFormat(toDate)))
  }
  case object Kafka
    extends ReprocessingSource(
      "map-mws-xml-pipeline/historic-process.kafka-source.application.conf"
    ) {

    /** For Kafka source, converts the input dates to UTC epoch milliseconds
     * (start of fromDate to end of toDate) as strings. Any parsing/validation
     * errors are handled inside DateTimeOps.dateRangeUtc and may raise
     * IllegalArgumentException.
     */
    override def getDateParams(
                                fromDate: String,
                                toDate: String
                              ): Try[(String, String)] = {
      Try {
        val (startMillis, endMillis) = dateRangeUtc(
          normalizeToDateFormat(fromDate),
          normalizeToDateFormat(toDate)
        )
        (startMillis.toString, endMillis.toString)
      }
    }
  }
}