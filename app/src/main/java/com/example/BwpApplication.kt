package com.example

import android.app.Application
import android.preference.PreferenceManager
import com.example.data.local.BwpDatabase
import com.example.data.local.DemoDataSeeder
import com.example.data.remote.OpenMeteoAqiApi
import com.example.data.remote.OpenMeteoWeatherApi
import com.example.data.remote.PoliceJurisdictionService
import com.example.data.repository.AqiRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.ComplaintRepository
import com.example.data.repository.LocalAuthRepository
import com.example.data.repository.OpenMeteoAqiRepository
import com.example.data.repository.RoomComplaintRepository
import com.example.data.repository.RoomTheftRepository
import com.example.data.repository.TheftRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.osmdroid.config.Configuration
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(application: Application) {
    val database: BwpDatabase = BwpDatabase.getInstance(application)

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val aqiApi: OpenMeteoAqiApi = Retrofit.Builder()
        .baseUrl("https://air-quality-api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoAqiApi::class.java)

    private val weatherApi: OpenMeteoWeatherApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoWeatherApi::class.java)

    val authRepository: AuthRepository = LocalAuthRepository(
        userDao = database.userDao(),
        auditLogDao = database.auditLogDao()
    )

    val complaintRepository: ComplaintRepository = RoomComplaintRepository(
        complaintDao = database.complaintDao(),
        notificationDao = database.notificationDao(),
        auditLogDao = database.auditLogDao()
    )

    val theftRepository: TheftRepository = RoomTheftRepository(
        theftDao = database.theftDao(),
        notificationDao = database.notificationDao(),
        auditLogDao = database.auditLogDao()
    )

    val aqiRepository: AqiRepository = OpenMeteoAqiRepository(
        aqiApi = aqiApi,
        weatherApi = weatherApi
    )

    val policeJurisdictionService: PoliceJurisdictionService = PoliceJurisdictionService(okHttpClient)
}

class BwpApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        @Suppress("DEPRECATION")
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this))
        Configuration.getInstance().userAgentValue = packageName
        container = AppContainer(this)
        appScope.launch {
            DemoDataSeeder.seedIfEmpty(container.database)
        }
    }
}
