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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.induztek.protocolos.ui.components.PasswordOutlinedTextField
import com.induztek.protocolos.ui.components.ReglasContrasenaCard
import com.induztek.protocolos.util.ValidadorContrasena

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrimerLoginScreen(
    cargando: Boolean = false,
    mensajeError: String? = null,
    onGuardarPrimerLogin: (pregunta: String, respuesta: String, nuevaClave: String, confirmacion: String) -> Unit
) {
    var preguntaSeguridad by remember { mutableStateOf("¿Ciudad de nacimiento?") }
    var respuestaSeguridad by remember { mutableStateOf("") }
    var nuevaClave by remember { mutableStateOf("") }
    var confirmacionClave by remember { mutableStateOf("") }

    var menuPreguntaExpandido by remember { mutableStateOf(false) }

    val estadoReglas = remember(nuevaClave, confirmacionClave) {
        ValidadorContrasena.evaluar(nuevaClave, confirmacionClave)
    }

    val preguntasDisponibles = listOf(
        "¿Ciudad de nacimiento?",
        "¿Nombre de tu primera mascota?",
        "¿Nombre de tu escuela primaria?",
        "¿Modelo de tu primer vehículo?"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Configuración Inicial Requerida",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = "Este es tu primer inicio de sesión. Por seguridad debes configurar tu pregunta secreta y cambiar tu clave inicial.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = menuPreguntaExpandido,
                    onExpandedChange = { menuPreguntaExpandido = !menuPreguntaExpandido },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = preguntaSeguridad,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pregunta de Seguridad") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuPreguntaExpandido) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = menuPreguntaExpandido,
                        onDismissRequest = { menuPreguntaExpandido = false }
                    ) {
                        preguntasDisponibles.forEach { pregunta ->
                            DropdownMenuItem(
                                text = { Text(pregunta) },
                                onClick = {
                                    preguntaSeguridad = pregunta
                                    menuPreguntaExpandido = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = respuestaSeguridad,
                    onValueChange = { respuestaSeguridad = it },
                    label = { Text("Respuesta de Seguridad") },
                    placeholder = { Text("Ingresa tu respuesta secreta") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                PasswordOutlinedTextField(
                    value = nuevaClave,
                    onValueChange = { nuevaClave = it },
                    label = "Nueva Contraseña Personal",
                    modifier = Modifier.fillMaxWidth()
                )

                PasswordOutlinedTextField(
                    value = confirmacionClave,
                    onValueChange = { confirmacionClave = it },
                    label = "Confirmar Nueva Contraseña",
                    modifier = Modifier.fillMaxWidth()
                )

                ReglasContrasenaCard(estado = estadoReglas)

                AnimatedVisibility(visible = mensajeError != null, enter = fadeIn(), exit = fadeOut()) {
                    if (mensajeError != null) {
                        Text(text = mensajeError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        onGuardarPrimerLogin(preguntaSeguridad, respuestaSeguridad, nuevaClave, confirmacionClave)
                    },
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (cargando) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text("Guardar y Continuar al Sistema")
                    }
                }
            }
        }
    }
}
