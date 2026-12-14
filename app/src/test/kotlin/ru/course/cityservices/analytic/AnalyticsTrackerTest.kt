package ru.course.cityservices.analytic
import org.junit.Test
class AnalyticsTrackerTest {
    @Test fun `no op analytics is JVM safe`() { NoOpAnalytics().track("test_event",emptyMap()) }
}
