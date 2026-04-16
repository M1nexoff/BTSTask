package uz.m1nex.btstask.presentation.components

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.RequestPoint
import com.yandex.mapkit.RequestPointType
import com.yandex.mapkit.directions.DirectionsFactory
import com.yandex.mapkit.directions.driving.DrivingOptions
import com.yandex.mapkit.directions.driving.DrivingRoute
import com.yandex.mapkit.directions.driving.DrivingRouter
import com.yandex.mapkit.directions.driving.DrivingRouterType
import com.yandex.mapkit.directions.driving.DrivingSession
import com.yandex.mapkit.directions.driving.VehicleOptions
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.PlacemarkCreatedCallback
import com.yandex.mapkit.map.PlacemarkMapObject
import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.Error
import com.yandex.runtime.image.ImageProvider

@Composable
fun YandexRoutingMap(
    modifier: Modifier = Modifier,
    userLat: Double? = null,
    userLng: Double? = null,
    destLat: Double? = null,
    destLng: Double? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember { MapView(context) }

    val drivingRouter: DrivingRouter = remember { DirectionsFactory.getInstance().createDrivingRouter(
        DrivingRouterType.COMBINED) }
    var drivingSession: DrivingSession? by remember { mutableStateOf(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                MapKitFactory.getInstance().onStart()
                mapView.onStart()
            } else if (event == Lifecycle.Event.ON_STOP) {
                mapView.onStop()
                MapKitFactory.getInstance().onStop()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(userLat, userLng, destLat, destLng) {
        if (userLat != null && userLng != null && destLat != null && destLng != null) {
            val mapObjects = mapView.mapWindow.map.mapObjects
            mapObjects.clear()
            val userLocation = Point(userLat, userLng)
            val destinationLocation = Point(destLat, destLng)

            val userPlacemark = mapObjects.addPlacemark(userLocation)
            userPlacemark.userData = "User Location"
            userPlacemark.setIcon(
                ImageProvider.fromResource(context, android.R.drawable.presence_online)
            )

            val destPlacemark = mapObjects.addPlacemark(destinationLocation)
            destPlacemark.userData = "Destination"
            destPlacemark.setIcon(
                ImageProvider.fromResource(context, android.R.drawable.ic_menu_mylocation)
            )

            mapView.mapWindow.map.move(CameraPosition(userLocation, 14f, 0f, 0f))

            val requestPoints = listOf(
                RequestPoint(userLocation, RequestPointType.WAYPOINT, null, null),
                RequestPoint(destinationLocation, RequestPointType.WAYPOINT, null, null)
            )

            val routeListener = object : DrivingSession.DrivingRouteListener {
                override fun onDrivingRoutes(routes: MutableList<DrivingRoute>) {
                    if (routes.isNotEmpty()) {
                        val routeGeometry = routes.first().geometry
                        val polyline = mapObjects.addPolyline(routeGeometry)
                        polyline.setStrokeColor(Color(0xFF4CAF50).toArgb())
                        polyline.strokeWidth = 3f
                    }
                }
                override fun onDrivingRoutesError(error: Error) {
                    Toast.makeText(context, "Error: $error", Toast.LENGTH_SHORT).show()
                }
            }

            drivingSession?.cancel()
            drivingSession = drivingRouter.requestRoutes(requestPoints, DrivingOptions(), VehicleOptions(), routeListener)
        }
    }

    AndroidView(factory = { mapView }, modifier = modifier)
}