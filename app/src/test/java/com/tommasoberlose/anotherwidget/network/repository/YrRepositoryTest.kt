package com.tommasoberlose.anotherwidget.network.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class YrRepositoryTest {
    private val repository = YrRepository()

    @Test
    fun identicalLocationIsThrottledForThreeHoursButNewLocationCanFetch() {
        val now = 12 * 60 * 60 * 1000L
        val interval = 3 * 60 * 60 * 1000L
        assertEquals(false, YrRepository.shouldFetchWeather(now, now - interval + 1, "51.5,-0.1", "51.5,-0.1", interval))
        assertEquals(true, YrRepository.shouldFetchWeather(now, now - interval, "51.5,-0.1", "51.5,-0.1", interval))
        assertEquals(true, YrRepository.shouldFetchWeather(now, now - 60_000, "51.5,-0.1", "37.1,-8.6", interval))
        assertEquals(true, YrRepository.shouldFetchWeather(now, 0, "", "51.5,-0.1", interval))
    }

    @Test
    fun coordinatesAreTruncatedToMetNorwayCachePrecision() {
        assertEquals("37.4219", repository.formatYrCoordinate("37.4219983"))
        assertEquals("-122.0840", repository.formatYrCoordinate("-122.0840575"))
    }
}
