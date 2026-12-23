package dev.bitacora

import android.content.Context
import androidx.room3.Room
import androidx.work.WorkManager
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.bitacora.database.BitacoraDatabase
import dev.bitacora.data.DataStoreSettingsRepository
import dev.bitacora.network.ObservationApi
import dev.bitacora.data.ObservationRepository
import dev.bitacora.data.RoomObservationRepository
import dev.bitacora.data.SettingsRepository
import dev.bitacora.data.bitacora
import dev.bitacora.network.bitacoraClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import java.io.File
import javax.inject.Singleton

// Lo que antes creaba BitacoraApp. @Singleton: uno para toda la app; sin él, dos DataStore sobre el mismo archivo.
// HiltTest lo cambia por FakeModule.
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // Una sola base de datos para toda la app: dos instancias sobre el mismo archivo no se avisan de los cambios.
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): BitacoraDatabase =
        Room.databaseBuilder<BitacoraDatabase>(context, context.getDatabasePath("bitacora.db").path)
            .bitacora(File(context.filesDir, "observations.json"), Samples.observations)
            .build()

    // Un cliente para toda la app: OkHttp guarda las conexiones abiertas y las reutiliza. La URL, la del flavor.
    // Semana 38: con el token, si lo hay. Lazy: el Keystore se abre en la primera petición, que ya va fuera del hilo
    // principal.
    @Provides
    @Singleton
    fun client(tokens: Lazy<TokenStore>): HttpClient = bitacoraClient(OkHttp.create(), BuildConfig.API_URL) { tokens.get().read() }

    @Provides
    @Singleton
    // Semana 32: con la sincronización detrás de cada cambio.
    fun observations(@ApplicationContext context: Context, database: BitacoraDatabase, client: HttpClient): ObservationRepository =
        SyncingRepository(RoomObservationRepository(database, ObservationApi(client)), WorkManager.getInstance(context))

    @Provides
    @Singleton
    fun settings(@ApplicationContext context: Context): SettingsRepository =
        DataStoreSettingsRepository(File(context.filesDir, "datastore/settings.preferences_pb"))
}

// Semana 38: el token del servidor, cifrado con una clave del Keystore. Aparte de AppModule, que los tests cambian por
// el suyo: este se queda, y quien no vincula el móvil no lo abre nunca (Lazy). Robolectric no tiene Keystore.
@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {
    @Provides
    @Singleton
    fun tokens(@ApplicationContext context: Context): TokenStore =
        TokenStore(File(context.filesDir, "token.bin"), keystoreAead("bitacora_token"))
}
