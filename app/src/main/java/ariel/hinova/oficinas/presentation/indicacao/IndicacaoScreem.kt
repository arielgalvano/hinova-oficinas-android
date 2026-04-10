package ariel.hinova.oficinas.presentation.indicacao

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ariel.hinova.oficinas.core.extensions.Colors

@Composable
fun IndicacaoScreen(
    viewModel: IndicacaoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    IndicacaoScreenContent(
        uiState = uiState,
        onNomeChange = viewModel::onNomeChange,
        onTelefoneChange = viewModel::onTelefoneChange,
        onEmailChange = viewModel::onEmailChange,
        onObsChange = viewModel::onObsChange,
        onPlacaChange = viewModel::onPlacaChange,
        onEnviarClick = viewModel::onEnviarClick,
        onDismissSuccesso = viewModel::onDismissSuccesso
    )
}

@Composable
fun IndicacaoScreenContent(
    uiState: IndicacaoUiState,
    onNomeChange: (String) -> Unit,
    onTelefoneChange: (TextFieldValue) -> Unit,
    onEmailChange: (String) -> Unit,
    onObsChange: (String) -> Unit,
    onPlacaChange: (TextFieldValue) -> Unit,
    onEnviarClick: () -> Unit,
    onDismissSuccesso: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    if (uiState.enviado) {
        AlertDialog(
            onDismissRequest = onDismissSuccesso,
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Indicação enviada!") },
            text = {
                Text(
                    text = "Seu amigo receberá um contato em breve. Obrigado por indicar!",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissSuccesso) {
                    Text("Fechar")
                }
            }
        )
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Colors.BlancoAzulado)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Text(
            text = "Convide amigos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Colors.AzulCorp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Preencha os dados do seu amigo e envie um convite",
            style = MaterialTheme.typography.bodyMedium,
            color = Colors.AzulCorp
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = uiState.nome,
            onValueChange = onNomeChange,
            label = { Text("Nome completo") },
            leadingIcon = {
                Icon(Icons.Default.Person, contentDescription = null)
            },
            isError = uiState.nomeError != null,
            supportingText = uiState.nomeError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,        // fundo quando focado
                unfocusedContainerColor = Color.White,      // fundo quando sem foco
                focusedLabelColor = Colors.AzulCorp,        // texto quando focado
                unfocusedLabelColor = Colors.GrisSuave,           // texto quando sem foco
                focusedTextColor = Colors.AzulCorp,             // texto digitado quando focado
                unfocusedTextColor = Colors.AzulCorp,           // texto digitado quando sem foco
                selectionColors = TextSelectionColors(
                    handleColor = Colors.AzulCorp,          // alça de seleção
                    backgroundColor = Colors.AzulCorp.copy(alpha = 0.3f) // fundo da seleção
                ),
                focusedBorderColor = Colors.AzulCorp,       // borde quando focado
                unfocusedBorderColor = Color.Gray,          // borde quando sem foco
                errorBorderColor = Colors.RojoOscuro,               // borde quando isError = true
                errorLabelColor = Colors.RojoOscuro,                // label quando isError = true
                errorTextColor = Colors.AzulCorp,               // texto digitado quando erro
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.telefone,
            onValueChange = onTelefoneChange,
            label = { Text("Telefone") },
            placeholder = { Text("00-00000-0000") },
            leadingIcon = {
                Icon(Icons.Default.Phone, contentDescription = null)
            },
            isError = uiState.telefoneError != null,
            supportingText = uiState.telefoneError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,        // fundo quando focado
                unfocusedContainerColor = Color.White,      // fundo quando sem foco
                focusedLabelColor = Colors.AzulCorp,        // texto quando focado
                unfocusedLabelColor = Colors.GrisSuave,           // texto quando sem foco
                focusedTextColor = Colors.AzulCorp,             // texto digitado quando focado
                unfocusedTextColor = Colors.AzulCorp,           // texto digitado quando sem foco
                selectionColors = TextSelectionColors(
                    handleColor = Colors.AzulCorp,          // alça de seleção
                    backgroundColor = Colors.AzulCorp.copy(alpha = 0.3f) // fundo da seleção
                ),
                focusedBorderColor = Colors.AzulCorp,       // borde quando focado
                unfocusedBorderColor = Color.Gray,          // borde quando sem foco
                errorBorderColor = Colors.RojoOscuro,               // borde quando isError = true
                errorLabelColor = Colors.RojoOscuro,                // label quando isError = true
                errorTextColor = Colors.AzulCorp,               // texto digitado quando erro
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = { Text("E-mail") },
            leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = null)
            },
            isError = uiState.emailError != null,
            supportingText = uiState.emailError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onEnviarClick()
                }
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,        // fundo quando focado
                unfocusedContainerColor = Color.White,      // fundo quando sem foco
                focusedLabelColor = Colors.AzulCorp,        // texto quando focado
                unfocusedLabelColor = Colors.GrisSuave,           // texto quando sem foco
                focusedTextColor = Colors.AzulCorp,             // texto digitado quando focado
                unfocusedTextColor = Colors.AzulCorp,           // texto digitado quando sem foco
                selectionColors = TextSelectionColors(
                    handleColor = Colors.AzulCorp,          // alça de seleção
                    backgroundColor = Colors.AzulCorp.copy(alpha = 0.3f) // fundo da seleção
                ),
                focusedBorderColor = Colors.AzulCorp,       // borde quando focado
                unfocusedBorderColor = Color.Gray,          // borde quando sem foco
                errorBorderColor = Colors.RojoOscuro,               // borde quando isError = true
                errorLabelColor = Colors.RojoOscuro,                // label quando isError = true
                errorTextColor = Colors.AzulCorp,               // texto digitado quando erro
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.observacao,
            onValueChange = onObsChange,
            label = { Text("Observação (opcional)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            singleLine = false,
            minLines = 4,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.placa,
            onValueChange = onPlacaChange,
            label = { Text("Placa do veiculo") },
            leadingIcon = {
                Icon(Icons.Default.DirectionsCar, contentDescription = null)
            },
            isError = uiState.placaError != null,
            supportingText = uiState.placaError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onEnviarClick()
                }
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,        // fundo quando focado
                unfocusedContainerColor = Color.White,      // fundo quando sem foco
                focusedLabelColor = Colors.AzulCorp,        // texto quando focado
                unfocusedLabelColor = Colors.GrisSuave,           // texto quando sem foco
                focusedTextColor = Colors.AzulCorp,             // texto digitado quando focado
                unfocusedTextColor = Colors.AzulCorp,           // texto digitado quando sem foco
                selectionColors = TextSelectionColors(
                    handleColor = Colors.AzulCorp,          // alça de seleção
                    backgroundColor = Colors.AzulCorp.copy(alpha = 0.3f) // fundo da seleção
                ),
                focusedBorderColor = Colors.AzulCorp,       // borde quando focado
                unfocusedBorderColor = Color.Gray,          // borde quando sem foco
                errorBorderColor = Colors.RojoOscuro,               // borde quando isError = true
                errorLabelColor = Colors.RojoOscuro,                // label quando isError = true
                errorTextColor = Colors.AzulCorp,               // texto digitado quando erro
            )
        )

        uiState.erroEnvio?.let { erro ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = erro,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                focusManager.clearFocus()
                onEnviarClick()
            },
            enabled = !uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Colors.AzulCorp,
                contentColor = Color.White,
            )
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Enviar indicação", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun IndicacaoScreenPreview() {
    MaterialTheme {
        IndicacaoScreenContent(
            uiState = IndicacaoUiState(),
            onNomeChange = {},
            onTelefoneChange = {},
            onEmailChange = {},
            onObsChange = {},
            onPlacaChange = {},
            onEnviarClick = {},
            onDismissSuccesso = {}
        )
    }
}
