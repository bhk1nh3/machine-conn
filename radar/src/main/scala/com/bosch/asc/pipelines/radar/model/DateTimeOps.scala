/*
 * Copyright (c) 2026. Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

package com.bosch.asc.pipelines.radar.model

import java.time.{LocalDate, ZoneOffset}
import java.time.format.DateTimeParseException
import java.time.format.DateTimeFormatter

object DateTimeOps {

  /** Returns the UTC epoch millisecond range for the given date strings.
    *
    * @param fromDate
    *   the start date in yyyy-MM-dd format
    * @param toDate
    *   the end date in yyyy-MM-dd format
    * @return
    *   a tuple containing the start and end times in milliseconds since epoch
    *   (UTC)
    * @throws IllegalArgumentException
    *   if the input dates are not in the expected yyyy-MM-dd format
    */
  def dateRangeUtc(fromDate: String, toDate: String): (Long, Long) = {
    try {
      val start = LocalDate
        .parse(fromDate)
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant
        .toEpochMilli

      val end = LocalDate
        .parse(toDate)
        .atTime(23, 59, 59)
        .atZone(ZoneOffset.UTC)
        .toInstant
        .toEpochMilli

      (start, end)
    } catch {
      case e: DateTimeParseException =>
        throw new IllegalArgumentException(
          s"Unable to cast to UTC fromDate and toDate '${e.getMessage}'",
          e
        )
    }
  }

  /** Attempts to parse the input string as a date and returns it in yyyy-MM-dd
    * format. If parsing fails, throws exception.
    *
    * @param dateStr
    *   the date string to validate
    * @return
    *   the date string in yyyy-MM-dd format if it is successfully parsed
    */
  def normalizeToDateFormat(dateStr: String): String = {
    try {
      val date = LocalDate.parse(dateStr)
      date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    } catch {
      case _: DateTimeParseException =>
        throw new IllegalArgumentException(
          s"Invalid date format: '$dateStr'. Expected yyyy-MM-dd."
        )
    }
  }

}
