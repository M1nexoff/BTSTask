package uz.m1nex.btstask.di

import android.app.Application
import androidx.room.Room
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uz.m1nex.btstask.data.local.AppDatabase
import uz.m1nex.btstask.data.local.OrderDao
import uz.m1nex.btstask.data.location.DefaultLocationTracker
import uz.m1nex.btstask.data.repository.OrderRepositoryImpl
import uz.m1nex.btstask.domain.repository.LocationTracker
import uz.m1nex.btstask.domain.repository.OrderRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(app: Application): AppDatabase {
        return Room.databaseBuilder(
            app,
            AppDatabase::class.java,
            "bts_orders_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideOrderDao(db: AppDatabase): OrderDao {
        return db.orderDao
    }

    @Provides
    @Singleton
    fun provideOrderRepository(dao: OrderDao): OrderRepository {
        return OrderRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(app: Application): FusedLocationProviderClient {
        return LocationServices.getFusedLocationProviderClient(app)
    }

    @Provides
    @Singleton
    fun provideLocationTracker(client: FusedLocationProviderClient): LocationTracker {
        return DefaultLocationTracker(client)
    }
}