package cl.duoc.fotomotion.ui.usuarios

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.fotomotion.domain.model.Cuenta
import cl.duoc.fotomotion.domain.model.TipoCuenta
import cl.duoc.fotomotion.ui.components.ElegirOpcion
import cl.duoc.fotomotion.ui.components.EtiquetaEstado
import cl.duoc.fotomotion.ui.components.TonoEstado

@Composable
internal fun TarjetaUsuario(usuario: Cuenta, esLaCuentaActual: Boolean, habilitado: Boolean,
    alCambiarRol: (TipoCuenta) -> Unit, alEliminar: () -> Unit) {
    Card(Modifier.fillMaxWidth().animateContentSize()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                    Text("${usuario.correo} · ${usuario.codigo}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                EtiquetaEstado(usuario.tipo.etiqueta,
                    if (usuario.tipo == TipoCuenta.ADMINISTRADOR) TonoEstado.ADVERTENCIA else TonoEstado.NEUTRO)
            }
            if (esLaCuentaActual) {
                Text("Esta es tu cuenta.", style = MaterialTheme.typography.bodySmall)
            } else {
                ElegirOpcion("Rol", TipoCuenta.entries, usuario.tipo, { tipo -> tipo.etiqueta }, alCambiarRol, habilitado)
                TextButton(onClick = alEliminar, enabled = habilitado) { Text("Eliminar cuenta") }
            }
        }
    }
}
