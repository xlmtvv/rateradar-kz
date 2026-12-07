package kz.edu.kbtu.rateradar.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await
import kz.edu.kbtu.rateradar.domain.model.GeoPoint
import kz.edu.kbtu.rateradar.domain.repository.LocationRepository

class LocationRepositoryImpl(
    private val context: Context,
    private val locationClient: FusedLocationProviderClient,
) : LocationRepository {

    @SuppressLint("MissingPermission") // hasLocationPermission() is checked first
    override suspend fun getCurrentLocation(): GeoPoint? {
        if (!hasLocationPermission()) return null
        return try {
            // The last known location is instant and good enough to find a nearby office.
            // Right after a restart there is none, so ask for a fresh one. High accuracy can use GPS,
            // which also works without a network (and on the emulator).
            val location = locationClient.lastLocation.await()
                ?: locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
            location?.let { GeoPoint(it.latitude, it.longitude) }
        } catch (e: SecurityException) {
            null
        } catch (e: ApiException) {
            null
        }
    }

    private fun hasLocationPermission(): Boolean =
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
}
