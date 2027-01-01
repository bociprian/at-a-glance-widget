package com.tommasoberlose.anotherwidget.helpers

/** When should the widget next be redrawn for a calendar event? All values are in milliseconds. */
object EventAlarmTimes {
    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE

    /**
     * @param window how long before the start the event appears on the widget
     * @param minuteMarks minutes before the start that need a redraw during the last hour
     * @return the next redraw time, always after [now], or null when the event is over
     */
    fun next(now: Long, start: Long, end: Long, window: Long, minuteMarks: List<Int>): Long? {
        if (end <= now) return null
        if (start <= now) return end

        val remaining = start - now
        if (remaining > window) return start - window
        if (remaining > HOUR) return start - ((remaining - 1) / HOUR) * HOUR

        val mark = minuteMarks.map { it * MINUTE }.filter { it < remaining }.maxOrNull() ?: 0L
        return start - mark
    }
}
