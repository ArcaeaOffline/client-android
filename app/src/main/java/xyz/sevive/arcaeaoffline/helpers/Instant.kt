package xyz.sevive.arcaeaoffline.helpers

import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toJavaLocalTime
import kotlinx.datetime.toLocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.time.Instant as KotlinInstant

fun KotlinInstant.formatAsLocalizedDateTime(): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).format(
        this.toLocalDateTime(TimeZoneContext.System.currentTimeZone()).toJavaLocalDateTime(),
    )

fun KotlinInstant.formatAsLocalizedDate(): String =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).format(
        this.toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date.toJavaLocalDate(),
    )

fun KotlinInstant.formatAsLocalizedTime(): String =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.MEDIUM).format(
        this.toLocalDateTime(TimeZoneContext.System.currentTimeZone()).time.toJavaLocalTime(),
    )
