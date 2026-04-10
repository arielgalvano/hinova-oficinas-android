package ariel.hinova.oficinas.presentation.home

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.resume
import java.util.Locale



sealed class LocationState {
    object Loading : LocationState()
    object Denied : LocationState()
    object Error : LocationState()
    data class Available(
        val lat: Double,
        val lng: Double,
        val address: String? = null  // <- campo nuevo
    ) : LocationState()
}


@HiltViewModel
class LocationViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) : ViewModel() {

    private val _locationState = MutableStateFlow<LocationState>(LocationState.Loading)
    val locationState: StateFlow<LocationState> = _locationState

    fun startLocationUpdates() {
        try {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) {
                        viewModelScope.launch {
                            val address = getAddress(location.latitude, location.longitude)
                            _locationState.value = LocationState.Available(
                                lat = location.latitude,
                                lng = location.longitude,
                                address = address
                            )
                        }
                    } else {
                        _locationState.value = LocationState.Error
                    }
                }
                .addOnFailureListener {
                    _locationState.value = LocationState.Error
                }
        } catch (e: SecurityException) {
            _locationState.value = LocationState.Denied
        }
    }

    private suspend fun getAddress(lat: Double, lng: Double): String? {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { continuation ->
                        geocoder.getFromLocation(lat, lng, 1) { addresses ->
                            continuation.resume(formatAddress(addresses.firstOrNull()))
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    formatAddress(addresses?.firstOrNull())
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun formatAddress(address: Address?): String? {
        if (address == null) return null

        return buildString {
            address.thoroughfare?.let { append(it) }
            address.subThoroughfare?.let {
                if (isNotEmpty()) append(", ")
                append(it)
            }
            address.subLocality?.let {
                if (isNotEmpty()) append(" - ")
                append(it)
            }
            address.locality?.let {
                if (isNotEmpty()) append(", ")
                append(it)
            }
            address.adminArea?.let {
                if (isNotEmpty()) append(" - ")
                append(it)
            }
            address.countryName?.let {
                if (isNotEmpty()) append(", ")
                append(it)
            }
        }.ifEmpty { null }
    }
}


