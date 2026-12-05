package cl.duoc.fotomotion.ui.inicio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import cl.duoc.fotomotion.domain.model.Cuenta
import cl.duoc.fotomotion.ui.navigation.RutasHuerto

private data class OpcionMenu(val titulo: String, val descripcion: String, val icono: ImageVector, val ruta: String)

// Pantalla de bienvenida con el menú principal según el rol.
@Composable
fun PantallaInicio(cuentaActual: Cuenta, cantidadRecordatorios: Int, alNavegar: (String) -> Unit) {
    // Cada rol ve un menú distinto según sus permisos (ver PerfilUsuario).
    val perfil = cuentaActual.perfil
    val opciones = buildList {
        add(OpcionMenu("Sectores del huerto",
            if (perfil.puedeGestionarSectores) "Crear y administrar zonas" else "Ver las zonas del huerto",
            Icons.Default.Place, RutasHuerto.SECTORES))
        add(OpcionMenu("Cultivos sembrados", "Fechas de siembra, riego y cosecha", Icons.AutoMirrored.Filled.List, RutasHuerto.CULTIVOS))
        add(when {
            perfil.puedeGestionarTareas -> OpcionMenu("Tareas y revisiones", "Asignar tareas y revisar evidencias", Icons.Default.Build, RutasHuerto.TAREAS)
            perfil.puedeEntregarTareas -> OpcionMenu("Mis tareas asignadas", "Entregar con foto y comentario", Icons.Default.Build, RutasHuerto.TAREAS)
            else -> OpcionMenu("Tareas de mantenimiento", "Ver el mantenimiento programado", Icons.Default.Build, RutasHuerto.TAREAS)
        })
        add(OpcionMenu("Problemas reportados",
            if (perfil.puedeAtenderProblemas) "Atender y dar seguimiento a problemas" else "Avisar problemas del huerto",
            Icons.Default.Warning, RutasHuerto.PROBLEMAS))
        add(OpcionMenu("Ver recordatorios", "$cantidadRecordatorios pendientes", Icons.Default.Notifications, RutasHuerto.ALERTAS))
        add(OpcionMenu("Clima y lecturas", "Clima real según tu ubicación y lecturas de ejemplo", Icons.Default.Info, RutasHuerto.LECTURAS))
        add(OpcionMenu("Mi perfil", "Cambiar tu nombre, correo o contraseña", Icons.Default.Person, RutasHuerto.PERFIL))
        if (perfil.puedeGestionarUsuarios) {
            add(OpcionMenu("Usuarios", "Ver cuentas, cambiar roles y eliminar", Icons.Default.AccountCircle, RutasHuerto.USUARIOS))
        }
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Hola, ${cuentaActual.nombre}", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                Text("Perfil: ${cuentaActual.tipo.etiqueta}", color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text(perfil.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text("¿Qué quieres hacer hoy?", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(opciones) { opcion ->
            Card(onClick = { alNavegar(opcion.ruta) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(opcion.icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(opcion.titulo, style = MaterialTheme.typography.titleMedium)
                        Text(opcion.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
