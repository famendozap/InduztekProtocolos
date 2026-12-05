package com.induztek.protocolos.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.induztek.protocolos.ui.components.PasswordOutlinedTextField
import com.induztek.protocolos.ui.components.ReglasContrasenaCard
import com.induztek.protocolos.util.ValidadorContrasena
import com.induztek.protocolos.viewmodel.auth.FormularioRecuperarState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarClaveScreen(
    cargando: Boolean = false,
    mensajeError: String? = null,
    recuperarState: FormularioRecuperarState = FormularioRecuperarState(),
    onRecuperarClick: (username: String, respuestaSeguridad: String, nuevaClave: String, confirmacion: String) -> Unit,
    onVolver: () -> Unit
) {
    var pasoActual by remember { mutableIntStateOf(1) } // Paso 1, 2 o 3

    var username by remember { mutableStateOf("") }
    var respuestaSeguridad by remember { mutableStateOf("") }
    var nuevaClave by remember { mutableStateOf("") }
    var confirmacionClave by remember { mutableStateOf("") }

    val estadoReglas = remember(nuevaClave, confirmacionClave) {
        ValidadorContrasena.evaluar(nuevaClave, confirmacionClave)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar Contraseña (Paso $pasoActual de 3)") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (pasoActual > 1) pasoActual-- else onVolver()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = when (pasoActual) {
                        1 -> "Paso 1: Identifica tu cuenta de usuario"
                        2 -> "Paso 2: Responde tu pregunta de seguridad"
                        else -> "Paso 3: Crea tu nueva contraseña"
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            when (pasoActual) {
                1 -> {
                    Text("Ingresa tu nombre de usuario para buscar tu cuenta", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Nombre de Usuario") },
                        singleLine = true,
                        isError = recuperarState.usernameError != null,
                        supportingText = recuperarState.usernameError?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { if (username.isNotBlank()) pasoActual = 2 },
                        enabled = username.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Siguiente: Pregunta de Seguridad")
                    }
                }

                2 -> {
                    Text("Responde la pregunta de seguridad configurada en tu cuenta", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = "¿Ciudad de nacimiento?",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pregunta de Seguridad") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = respuestaSeguridad,
                        onValueChange = { respuestaSeguridad = it },
                        label = { Text("Respuesta de Seguridad") },
                        placeholder = { Text("Ej. Santiago") },
                        singleLine = true,
                        isError = recuperarState.respuestaError != null,
                        supportingText = recuperarState.respuestaError?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { if (respuestaSeguridad.isNotBlank()) pasoActual = 3 },
                        enabled = respuestaSeguridad.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Siguiente: Nueva Contraseña")
                    }
                }

                3 -> {
                    Text("Crea y confirma tu nueva contraseña segura", style = MaterialTheme.typography.bodyMedium)

                    PasswordOutlinedTextField(
                        value = nuevaClave,
                        onValueChange = { nuevaClave = it },
                        label = "Nueva Contraseña",
                        isError = recuperarState.nuevaContrasenaError != null,
                        supportingText = recuperarState.nuevaContrasenaError,
                        modifier = Modifier.fillMaxWidth()
                    )

                    PasswordOutlinedTextField(
                        value = confirmacionClave,
                        onValueChange = { confirmacionClave = it },
                        label = "Confirmar Nueva Contraseña",
                        isError = recuperarState.confirmacionError != null,
                        supportingText = recuperarState.confirmacionError,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ReglasContrasenaCard(estado = estadoReglas)

                    AnimatedVisibility(visible = mensajeError != null, enter = fadeIn(), exit = fadeOut()) {
                        if (mensajeError != null) {
                            Text(text = mensajeError, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            onRecuperarClick(username, respuestaSeguridad, nuevaClave, confirmacionClave)
                        },
                        enabled = !cargando && estadoReglas.esValida,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Text("Restablecer Contraseña")
                        }
                    }
                }
            }

            if (pasoActual > 1) {
                OutlinedButton(
                    onClick = { pasoActual-- },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Paso Anterior")
                }
            }
        }
    }
}
