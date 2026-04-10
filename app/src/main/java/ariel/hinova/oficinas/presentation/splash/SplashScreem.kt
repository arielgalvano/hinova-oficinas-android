package ariel.hinova.oficinas.presentation.splash


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ariel.hinova.oficinas.core.extensions.Colors
import ariel.hinova.oficinas.domain.model.Usuario
import kotlinx.coroutines.delay


@Composable
fun SplashScreen(
    isLoggedIn: Boolean?,
    currentUser: Usuario?,
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    LaunchedEffect(isLoggedIn) {
        when (isLoggedIn) {
            true  -> {
                delay(2000L)       // ← so logueado
                onNavigateToHome()
            }
            false -> onNavigateToLogin()  // ← direto, sem espera
            null  -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Colors.AzulCorp),
        contentAlignment = Alignment.Center
    ) {
        when (isLoggedIn) {
            null -> CircularProgressIndicator(color = Colors.AzulCorp)

            false -> Unit

            true -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentUser?.nome?.firstOrNull()?.toString() ?: "H",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(currentUser?.nome ?: "", fontSize = 22.sp, fontWeight = FontWeight.Medium, color = Color.White)
                        Text(currentUser?.cpf ?: "", fontSize = 18.sp, color = Colors.AzulClaro)
                        Text(currentUser?.email ?: "", fontSize = 18.sp, color = Colors.AzulClaro)
                        Text(currentUser?.telefone ?: "", fontSize = 18.sp, color = Colors.AzulClaro)

                        Text(
                            text = currentUser?.situacao ?: "",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier
                                .background(Colors.VerdeOscuro, shape = CircleShape)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        )

                        Text("Cód. ${currentUser?.codigoMobile ?: ""}", fontSize = 15.sp, color = Colors.AzulClaro)
                    }

                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            }
        }
    }
}


