package ariel.hinova.oficinas.presentation.home

import android.Manifest
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import ariel.hinova.oficinas.core.extensions.Colors
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LocationFooter(
    viewModel: LocationViewModel = hiltViewModel()
) {
    val locationState by viewModel.locationState.collectAsState()

    val permissionState = rememberPermissionState(
        Manifest.permission.ACCESS_FINE_LOCATION
    ) { granted ->
        if (granted) viewModel.startLocationUpdates()
    }

    LaunchedEffect(Unit) {
        if (permissionState.status.isGranted) {
            viewModel.startLocationUpdates()
        } else {
            permissionState.launchPermissionRequest()
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Colors.AzulClaro,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint =Colors.AzulCorp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = when (val s = locationState) {
                    is LocationState.Available ->
                        s.address ?: "%.6f, %.6f".format(s.lat, s.lng)
                    is LocationState.Loading -> "Obtendo localização..."
                    is LocationState.Denied  -> "Permissão de localização negada"
                    is LocationState.Error   -> "Erro ao obter localização"
                },
                fontSize = 12.sp,
                color = Colors.AzulCorp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

