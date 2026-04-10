package ariel.hinova.oficinas.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import ariel.hinova.oficinas.core.extensions.Colors


@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.loginSuccess) {
        if (uiState.loginSuccess) onLoginSuccess()
    }

    LoginScreenContent(
        uiState = uiState,
        onCpfChange = viewModel::onCpfChange,
        onSenhaChange = viewModel::onSenhaChange,
        onLoginClick = viewModel::onLoginClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreenContent(
    uiState: LoginUiState,
    onCpfChange: (TextFieldValue) -> Unit,
    onSenhaChange: (String) -> Unit,
    onLoginClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var senhaVisivel by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.height(180.dp),
                title = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Hinova Oficinas",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(15.dp))
                        Text(
                            text = "Acesse sua conta",
                            fontSize = 17.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Colors.AzulCorp
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(Colors.BlancoAzulado)
                .padding(innerPadding)
                .padding(horizontal = 33.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,

        ) {

            Spacer(modifier = Modifier.height(40.dp))

            OutlinedTextField(
                value = uiState.cpf,
                onValueChange = onCpfChange,
                label = { Text("CPF") },
                placeholder = { Text("000.000.000-00") },
                isError = uiState.cpfError != null,
                supportingText = uiState.cpfError?.let { { Text(it) } },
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
                value = uiState.senha,
                onValueChange = onSenhaChange,
                label = { Text("Senha") },
                isError = uiState.senhaError != null,
                supportingText = uiState.senhaError?.let { { Text(it) } },
                visualTransformation = if (senhaVisivel) VisualTransformation.None
                else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                        Icon(
                            imageVector = if (senhaVisivel) Icons.Default.VisibilityOff
                            else Icons.Default.Visibility,
                            contentDescription = if (senhaVisivel) "Ocultar senha" else "Mostrar senha"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onLoginClick()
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

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Colors.AzulCorp,
                    contentColor = Colors.BlancoAzulado
                ),
                onClick = onLoginClick,
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)

            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Colors.AzulCorp,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Entrar", fontSize = 20.sp, color = Color.White)
                }
            }
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    MaterialTheme {
        LoginScreenContent(
            uiState = LoginUiState(),
            onCpfChange = {},
            onSenhaChange = {},
            onLoginClick = {}
        )
    }
}