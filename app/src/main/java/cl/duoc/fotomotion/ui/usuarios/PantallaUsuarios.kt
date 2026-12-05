package cl.duoc.fotomotion.ui.usuarios

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.fotomotion.domain.model.Cuenta
import cl.duoc.fotomotion.ui.components.AvisoHuerto
import cl.duoc.fotomotion.ui.components.ConfirmarBorrado

// Administración de usuarios (solo el administrador llega a esta pantalla).
@Composable
fun PantallaUsuarios(viewModel: UsuariosViewModel, cuentaActual: Cuenta) {
    val uiState by viewModel.uiState.collectAsState()
    var codigoPorBorrar by rememberSaveable { mutableStateOf<String?>(null) }
    // Al abrir la pantalla se traen las cuentas del microservicio de usuarios.
    LaunchedEffect(Unit) { viewModel.actualizar() }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Cuentas del huerto", style = MaterialTheme.typography.titleLarge)
            Text("Cambia el rol de cada persona o elimina cuentas que ya no se usan.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { AvisoHuerto(uiState.aviso) }
        item { AnimatedVisibility(visible = uiState.guardando) { LinearProgressIndicator(Modifier.fillMaxWidth()) } }
        items(uiState.usuarios, key = { usuario -> usuario.codigo }) { usuario ->
            TarjetaUsuario(usuario, esLaCuentaActual = usuario.codigo == cuentaActual.codigo, habilitado = !uiState.guardando,
                alCambiarRol = { rolNuevo -> viewModel.cambiarRol(cuentaActual, usuario, rolNuevo) },
                alEliminar = { codigoPorBorrar = usuario.codigo })
        }
    }
    uiState.usuarios.find { usuario -> usuario.codigo == codigoPorBorrar }?.let { usuario ->
        ConfirmarBorrado("la cuenta de ${usuario.nombre}", alBorrar = {
            viewModel.eliminarUsuario(cuentaActual, usuario)
            codigoPorBorrar = null
        }, alCancelar = { codigoPorBorrar = null })
    }
}
