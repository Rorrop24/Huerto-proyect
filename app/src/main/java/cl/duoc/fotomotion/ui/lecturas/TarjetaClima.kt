package cl.duoc.fotomotion.ui.lecturas

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.fotomotion.domain.model.Clima
import cl.duoc.fotomotion.ui.components.ErrorHuerto

// Clima actual desde la API externa Open-Meteo, con un consejo de riego para el huerto.
@Composable
internal fun TarjetaClima(clima: Clima?, cargando: Boolean, aviso: String, alActualizar: () -> Unit) {
    Card(Modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Clima ahora", style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("Fuente: API pública Open-Meteo", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                IconButton(onClick = alActualizar, enabled = !cargando) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar clima")
                }
            }
            AnimatedVisibility(visible = cargando) { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            ErrorHuerto(aviso, "Error del clima")
            AnimatedContent(targetState = clima, label = "clima") { datos ->
                if (datos == null) {
                    if (!cargando) Text("Toca actualizar para consultar el clima.", color = MaterialTheme.colorScheme.onPrimaryContainer)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(Modifier.width(4.dp))
                            Text(datos.lugar, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Text("${datos.temperatura} °C · ${datos.descripcion}", style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("Humedad: ${datos.humedad}% · Lluvia: ${datos.precipitacion} mm · Viento: ${datos.viento} km/h",
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface) {
                            Text(datos.recomendacionRiego, modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
