package ru.course.cityservices

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.course.cityservices.core.AppGraph
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import android.content.Context
import ru.course.cityservices.ui.theme.CityServicesTheme

class MainActivity : ComponentActivity() {
    private val graph:AppGraph by lazy {
        ViewModelProvider(this,object:ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST") override fun <T:ViewModel> create(modelClass:Class<T>):T=GraphOwner(applicationContext) as T
        })[GraphOwner::class.java].graph
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)


        setContent {
            CityServicesTheme {
                CityServicesApp(graph.controller,graph.synchronizer)
            }
        }
    }
}

class GraphOwner(context:Context):ViewModel() {
    val graph=AppGraph(context)
    override fun onCleared() { graph.close() }
}
