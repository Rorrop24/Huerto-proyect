package cl.duoc.fotomotion.ui.lecturas

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cl.duoc.fotomotion.ui.ubicacion.UbicacionDispositivo

@Composable
fun PantallaLecturas(viewModel: LecturasViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val contexto = LocalContext.current

    // Recurso nativo (GPS): con la ubicación se consulta el clima en la API externa.
    val cargarConUbicacion: () -> Unit = {
        UbicacionDispositivo.obtener(contexto) { latitud, longitud, lugar -> viewModel.cargarClima(latitud, longitud, lugar) }
    }
    val permisoUbicacion = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { respuestas ->
        if (respuestas.values.any { concedido -> concedido }) cargarConUbicacion()
        else viewModel.cargarClima(UbicacionDispositivo.LATITUD_POR_DEFECTO, UbicacionDispositivo.LONGITUD_POR_DEFECTO,
            "Santiago (no se autorizó la ubicación)")
    }
    val pedirClima: () -> Unit = {
        val tienePermiso = ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (tienePermiso) cargarConUbicacion()
        else permisoUbicacion.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
    }
    // La primera vez que se abre la pantalla se pide el clima.
    LaunchedEffect(Unit) { if (uiState.clima == null) pedirClima() }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TarjetaClima(uiState.clima, uiState.cargandoClima, uiState.avisoClima, alActualizar = pedirClima) }
        item {
            Text("Simulación académica", style = MaterialTheme.typography.titleLarge)
            Text("Son valores de ejemplo. No vienen de sensores físicos ni activan riego.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(onClick = viewModel::simularRiego) { Text("Simular cambio de humedad") }
        }
        items(uiState.lecturas) { lectura -> TarjetaLectura(lectura) }
    }
}
