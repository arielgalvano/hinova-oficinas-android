package ariel.hinova.oficinas.presentation.detalheOficina

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import ariel.hinova.oficinas.core.extensions.Colors
import ariel.hinova.oficinas.presentation.camera.QrCodeScanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalheOficinaScreen(
    oficinaId: String,
    onBack: () -> Unit,
    viewModel: DetalheOficinaViewModel = hiltViewModel()
) {
    var mostrarQr by remember { mutableStateOf(false) }

    LaunchedEffect(oficinaId) {
        viewModel.carregarOficina(oficinaId)
    }

    val oficina by viewModel.oficina.collectAsState()


    if (mostrarQr) {
        QrCodeScanner(onClose = { mostrarQr = false })
        //  return
    } else {

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(oficina?.nome ?: "Detalhes") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Colors.AzulCorp,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            }
        ) { innerPadding ->

            if (oficina == null) {
                Box(
                    Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }

            val o = oficina!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .background(Colors.BlancoAzulado)
                    .fillMaxSize()
            ) {

                // 1. Foto (base64)
                if (o.fotoBas64.isNotEmpty()) {
                    val bitmap = remember(o.fotoBas64) {
                        runCatching {
                            val bytes = Base64.decode(o.fotoBas64, Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                        }.getOrNull()
                    }
                    bitmap?.let {
                        Image(
                            bitmap = it,
                            contentDescription = "Foto da oficina",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .background(Colors.BlancoAzulado),
                            contentScale = ContentScale.Fit
                        )
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(20.dp)) {

                    // 2. Avaliação
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(5) { index ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (index < o.avaliacao.toInt())
                                    Colors.Naranja
                                else Colors.AzulClaro,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            color = Colors.AzulCorp,
                            text = "%.1f".format(o.avaliacao),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                        SituacaoBadge(oficina!!.isAtiva)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3. Nome
                    Text(
                        color = Colors.AzulCorp,
                        text = o.nome,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 4. Descrição curta
                    Text(
                        color = Colors.AzulCorp,
                        text = o.descricaoCurta,
                        style = MaterialTheme.typography.titleSmall
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))

                    // 5. Descrição completa
                    Text(
                        text = o.descricaoCompleta,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Colors.AzulCorp,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 6. Telefone
                    InfoRow(icon = Icons.Default.Phone, label = "Telefone", valor = o.telefone)

                    // 7. Email
                    InfoRow(icon = Icons.Default.Email, label = "E-mail", valor = o.email)

                    // 8. Endereço
                    InfoRow(icon = Icons.Default.LocationOn, label = "Endereço", valor = o.endereco)

                    Spacer(modifier = Modifier.height(24.dp))

                    // Botao QR Code
                    OutlinedButton(
                        onClick = { mostrarQr = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Colors.BlancoAzulado,
                            contentColor = Colors.AzulCorp
                        ),
                        border = BorderStroke(1.dp, Colors.AzulCorp)
                    ) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = Colors.AzulCorp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Leitor de QR Code", color = Colors.AzulCorp)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    valor: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(

            imageVector = icon,
            contentDescription = null,
            tint = Colors.AzulCorp,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Colors.AzulCorp
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.bodyMedium,
                color = Colors.AzulCorp
            )
        }
    }
}

@Composable
private fun SituacaoBadge(isAtiva: Boolean) {
    val textColor = if (isAtiva)Colors.VerdeOscuro else Colors.RojoOscuro
    val bgColor   = if (isAtiva) Colors.VerdeClaro  else Colors.RosaClaro
    val label     = if (isAtiva) "● Ativa"   else "Inativa"

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 0.dp)
    ) {
        Text(
            text       = label,
            fontSize   = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color      = textColor
        )
    }
}