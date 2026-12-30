package com.tommasoberlose.anotherwidget.helpers

import com.tommasoberlose.anotherwidget.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GreetingsHelperTest {
    @Test
    fun greetingArrayCoversNightAcrossMidnight() {
        assertEquals(R.array.night_greetings, GreetingsHelper.greetingArrayForHour(22))
        assertEquals(R.array.night_greetings, GreetingsHelper.greetingArrayForHour(23))
        assertEquals(R.array.night_greetings, GreetingsHelper.greetingArrayForHour(0))
        assertEquals(R.array.night_greetings, GreetingsHelper.greetingArrayForHour(4))
    }

    @Test
    fun greetingArrayUsesMorningAndEveningWindows() {
        assertEquals(R.array.morning_greetings, GreetingsHelper.greetingArrayForHour(5))
        assertEquals(R.array.morning_greetings, GreetingsHelper.greetingArrayForHour(8))
        assertEquals(R.array.evening_greetings, GreetingsHelper.greetingArrayForHour(19))
        assertEquals(R.array.evening_greetings, GreetingsHelper.greetingArrayForHour(21))
        assertNull(GreetingsHelper.greetingArrayForHour(9))
        assertNull(GreetingsHelper.greetingArrayForHour(18))
    }
}
