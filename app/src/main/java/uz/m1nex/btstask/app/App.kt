package uz.m1nex.btstask.app

import android.app.Application
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App : Application(){

    override fun onCreate() {
        super.onCreate()

        MapKitFactory.setApiKey("175b6833-1638-402f-b181-f0182e54f4b9")
        MapKitFactory.initialize(this)
    }
}