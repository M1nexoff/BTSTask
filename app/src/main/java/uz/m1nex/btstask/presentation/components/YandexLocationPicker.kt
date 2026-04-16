package uz.m1nex.btstask.presentation.components

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.Map
import com.yandex.mapkit.mapview.MapView

@Composable
fun YandexLocationPickerMap(
    modifier: Modifier = Modifier,
    selectedPoint: Point?,
    onMapTap: (Point) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember { MapView(context) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    MapKitFactory.getInstance().onStart()
                    mapView.onStart()
                }
                Lifecycle.Event.ON_STOP -> {
                    mapView.onStop()
                    MapKitFactory.getInstance().onStop()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(mapView) {
        val inputListener = object : InputListener {
            override fun onMapTap(map: Map, point: Point) {
                onMapTap(point)
            }
            override fun onMapLongTap(map: Map, point: Point) {}
        }
        mapView.mapWindow.map.addInputListener(inputListener)
        onDispose { mapView.mapWindow.map.removeInputListener(inputListener) }
    }

    LaunchedEffect(selectedPoint) {
        val mapObjects = mapView.mapWindow.map.mapObjects
        mapObjects.clear()
        selectedPoint?.let { point ->
            mapObjects.addPlacemark(point)
        }
    }

    AndroidView(factory = { mapView }, modifier = modifier)
}