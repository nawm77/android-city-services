package ru.course.cityservices.analytic

import android.util.Log

fun interface Analytics { fun track(event: String, params: Map<String, String>) }
class AnalyticsTracker : Analytics {
    override fun track(event: String, params: Map<String, String>) { Log.d("CityAnalytics", "$event $params") }
}
class NoOpAnalytics : Analytics {
    override fun track(event: String, params: Map<String, String>) = Unit
}
