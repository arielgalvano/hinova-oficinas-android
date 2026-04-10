package ariel.hinova.oficinas.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import ariel.hinova.oficinas.core.extensions.Colors
import ariel.hinova.oficinas.presentation.indicacao.IndicacaoScreen
import ariel.hinova.oficinas.presentation.oficinas.OficinasScreen


enum class HomeTab { OFICINAS, INDICACAO }


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOficinaClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    var tabSeleccionada by remember { mutableStateOf(HomeTab.OFICINAS) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hinova Oficinas") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Colors.AzulCorp,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            Column {
                LocationFooter()

                NavigationBar(containerColor = Colors.AzulClaro) {

                    NavigationBarItem(
                        selected = tabSeleccionada == HomeTab.OFICINAS,
                        onClick = { tabSeleccionada = HomeTab.OFICINAS },
                        icon = { Icon(Icons.Default.Build, contentDescription = null) },
                        label = { Text("Oficinas") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Colors.AzulCorp,
                            selectedTextColor = Colors.AzulCorp,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Colors.AzulCorp.copy(alpha = 0.15f)
                        )
                    )
                    NavigationBarItem(
                        selected = tabSeleccionada == HomeTab.INDICACAO,
                        onClick = { tabSeleccionada = HomeTab.INDICACAO },
                        icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                        label = { Text("Indicação") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Colors.AzulCorp,
                            selectedTextColor = Colors.AzulCorp,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                           indicatorColor = Colors.AzulCorp.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (tabSeleccionada) {
                HomeTab.OFICINAS -> OficinasScreen(onOficinaClick = onOficinaClick)
                HomeTab.INDICACAO -> IndicacaoScreen()
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen(
            onOficinaClick = {},
            onLogout = {}
        )
    }
}


