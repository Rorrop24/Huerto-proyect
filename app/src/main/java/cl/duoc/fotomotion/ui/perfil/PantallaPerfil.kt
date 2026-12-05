package cl.duoc.fotomotion.ui.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.fotomotion.domain.model.Cuenta
import cl.duoc.fotomotion.ui.components.AvisoHuerto
import cl.duoc.fotomotion.ui.components.CampoHuerto
import cl.duoc.fotomotion.ui.components.TarjetaFormulario

// Modificación de perfil: nombre, correo y contraseña.
@Composable
fun PantallaPerfil(viewModel: PerfilViewModel, cuentaActual: Cuenta, alActualizarCuenta: (Cuenta) -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val habilitado = !uiState.guardando
    // Al abrir la pantalla (o cambiar de cuenta) se cargan los datos actuales.
    LaunchedEffect(cuentaActual.codigo) { viewModel.cargar(cuentaActual) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(cuentaActual.nombre, style = MaterialTheme.typography.headlineSmall)
            Text("${cuentaActual.tipo.etiqueta} · ${cuentaActual.codigo}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { AvisoHuerto(uiState.aviso) }
        item {
            TarjetaFormulario(visible = true, titulo = "Datos personales", guardando = uiState.guardando) {
                CampoHuerto(uiState.textoNombre, "Nombre completo", uiState.errorNombre, viewModel::escribirNombre,
                    habilitado, icono = Icons.Default.Person)
                CampoHuerto(uiState.textoCorreo, "Correo", uiState.errorCorreo, viewModel::escribirCorreo,
                    habilitado, tipoTeclado = KeyboardType.Email, icono = Icons.Default.Email)
                Button(onClick = { viewModel.guardarPerfil(cuentaActual, alActualizarCuenta) }, enabled = habilitado,
                    modifier = Modifier.fillMaxWidth()) { Text("Guardar perfil") }
            }
        }
        item {
            TarjetaFormulario(visible = true, titulo = "Cambiar contraseña", guardando = false) {
                CampoHuerto(uiState.textoActual, "Contraseña actual", uiState.errorActual, viewModel::escribirActual,
                    habilitado, esContrasena = true, icono = Icons.Default.Lock)
                CampoHuerto(uiState.textoNueva, "Contraseña nueva", uiState.errorNueva, viewModel::escribirNueva,
                    habilitado, esContrasena = true, icono = Icons.Default.Lock)
                CampoHuerto(uiState.textoConfirmacion, "Repetir contraseña nueva", uiState.errorConfirmacion,
                    viewModel::escribirConfirmacion, habilitado, esContrasena = true, icono = Icons.Default.Lock)
                Button(onClick = { viewModel.cambiarContrasena(cuentaActual) }, enabled = habilitado,
                    modifier = Modifier.fillMaxWidth()) { Text("Cambiar contraseña") }
            }
        }
    }
}
