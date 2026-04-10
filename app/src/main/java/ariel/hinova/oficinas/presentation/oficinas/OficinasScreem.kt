package ariel.hinova.oficinas.presentation.oficinas

import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import ariel.hinova.oficinas.core.extensions.Colors
import ariel.hinova.oficinas.domain.model.Oficina
import androidx.compose.material3.pulltorefresh.PullToRefreshBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OficinasScreen(
    onOficinaClick: (String) -> Unit,
    viewModel: OficinasViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(Colors.BlancoAzulado)) {

        FiltroRow(
            filtroAtual = uiState.filtro,
            onFiltroChange = viewModel::onFiltroChange
        )



        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Colors.AzulCorp)
                }
            }

            uiState.error != null -> {
                ErrorState(
                    mensaje = uiState.error!!,
                    onRetry = viewModel::carregarOficinas
                )
            }

            uiState.oficinasExibidas.isEmpty() -> {
                EmptyState()
            }

            else -> {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.recargar() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = uiState.oficinasExibidas, key = { it.id }) { oficina ->
                            OficinaCard(
                                oficina = oficina,
                                onClick = { onOficinaClick(oficina.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}


// Filtro
@Composable
private fun FiltroRow(
    filtroAtual: FiltroStatus,
    onFiltroChange: (FiltroStatus) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Colors.FondoClaro)
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = Colors.AzulMuyClaro,
                    start = Offset(0f, size.height - strokeWidth / 2),
                    end   = Offset(size.width, size.height - strokeWidth / 2),
                    strokeWidth = strokeWidth
                )
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FiltroStatus.entries.forEach { filtro ->
            FilterChip(
                title    = when (filtro) {
                    FiltroStatus.ATIVAS -> "Ativas"
                    FiltroStatus.TODAS  -> "Todas"
                },
                isActive = filtroAtual == filtro,
                onClick  = { onFiltroChange(filtro) }
            )
        }
    }
}

@Composable
private fun FilterChip(title: String, isActive: Boolean, onClick: () -> Unit) {
    val bgColor   by animateColorAsState(if (isActive) Colors.AzulCorp else Colors.FondoClaro, label = "chip_bg")
    val textColor by animateColorAsState(if (isActive) Colors.FondoClaro else Colors.AzulAcero, label = "chip_text")

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, Colors.AzulPastel, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text      = title,
            fontSize  = 12.sp,
            fontWeight = FontWeight.Medium,
            color     = textColor
        )
    }
}

// Card
@Composable
private fun OficinaCard(oficina: Oficina, onClick: () -> Unit) {
    val alpha = if (oficina.isAtiva) 1f else 0.55f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha)
            .clip(RoundedCornerShape(12.dp))
            .background(Colors.FondoClaro)
            .border(1.dp, Colors.AzulMuyClaro, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Foto
            OficinaPhotoView(
                base64 = oficina.fotoBas64,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            // Textos
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(0.5.dp)
            ) {
                // Linha 1 – nome
                Text(
                    text       = oficina.nome,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color      = Colors.AzulAcero,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis
                )
                // Linha 2 – descrição curta
                Text(
                    text     = oficina.descricaoCurta,
                    fontSize = 11.sp,
                    color    = Colors.AzulAcero,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Linha 3 – estrelas + nota + badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StarRatingView(rating = oficina.avaliacao.toDouble())
                    Text(
                        text       = "%.1f".format(oficina.avaliacao),
                        fontSize   = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color      = Colors.AzulAcero
                    )
                    SituacaoBadge(isAtiva = oficina.isAtiva)
                }
            }

            // Chevron
            Icon(
                imageVector        = Icons.AutoMirrored.Default.KeyboardArrowRight,
                contentDescription = null,
                tint               = Colors.AzulPastel,
                modifier           = Modifier.size(16.dp)
            )
        }
    }
}

// Foto
@Composable
private fun OficinaPhotoView(base64: String?, modifier: Modifier = Modifier) {
    val bitmap = remember(base64) {
        base64?.let {
            try {
                val bytes = android.util.Base64.decode(it, android.util.Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            } catch (e: Exception) { null }
        }
    }

    Box(
        modifier          = modifier.background(Colors.FondoClaro),
        contentAlignment  = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap             = bitmap,
                contentDescription = null,
                contentScale       = ContentScale.Fit,
                modifier           = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector        = Icons.Default.Build,
                contentDescription = null,
                tint               = Colors.FondoClaro,
                modifier           = Modifier.size(20.dp)
            )
        }
    }
}

// Estrelas
@Composable
private fun StarRatingView(rating: Double) {
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        for (star in 1..5) {
            Icon(
                imageVector        = if (star <= rating) Icons.Default.Star else Icons.Outlined.Star,
                contentDescription = null,
                tint               = Colors.Naranja,
                modifier           = Modifier.size(9.dp)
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
            fontSize   = 8.sp,
            fontWeight = FontWeight.SemiBold,
            color      = textColor
        )
    }
}

// Empty / Error
@Composable
private fun EmptyState() {
    Column(
        modifier              = Modifier.fillMaxSize(),
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.Center
    ) {
        Icon(
            imageVector        = Icons.Default.Build,
            contentDescription = null,
            tint               = Colors.AzulPastel,
            modifier           = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("Nenhuma oficina encontrada", fontSize = 14.sp, color = Colors.AzulConGris)
    }
}

@Composable
private fun ErrorState(mensaje: String, onRetry: () -> Unit) {
    Column(
        modifier              = Modifier.fillMaxSize(),
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.Center
    ) {
        Icon(
            imageVector        = Icons.Default.Warning,
            contentDescription = null,
            tint               = Colors.AzulPastel,
            modifier           = Modifier.size(36.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text              = mensaje,
            fontSize          = 13.sp,
            color             = Colors.AzulConGris,
            textAlign         = TextAlign.Center,
            modifier          = Modifier.padding(horizontal = 40.dp)
        )
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onRetry) {
            Text("Tentar novamente", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Colors.AzulCorp)
        }
    }
}
