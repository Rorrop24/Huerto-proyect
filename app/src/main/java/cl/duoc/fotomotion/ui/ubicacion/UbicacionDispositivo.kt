package cl.duoc.fotomotion.ui.ubicacion

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper

// Recurso nativo: ubicación del dispositivo (GPS o red), usada para pedir el clima del lugar donde está el huerto.
// Si no hay permiso o no llega una ubicación a tiempo, se usa la ubicación por defecto (Santiago).
object UbicacionDispositivo {
    const val LATITUD_POR_DEFECTO = -33.4489
    const val LONGITUD_POR_DEFECTO = -70.6693
    const val LUGAR_POR_DEFECTO = "Santiago (ubicación por defecto)"
    private const val ESPERA_MAXIMA_MS = 8_000L

    // Debe llamarse solo con el permiso de ubicación concedido (lo revisa la pantalla antes).
    @SuppressLint("MissingPermission")
    fun obtener(contexto: Context, alObtener: (latitud: Double, longitud: Double, lugar: String) -> Unit) {
        val gestor = contexto.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val proveedores = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { proveedor -> runCatching { gestor.isProviderEnabled(proveedor) }.getOrDefault(false) }

        // 1) La última ubicación conocida (respuesta inmediata).
        val conocida = proveedores.mapNotNull { proveedor -> runCatching { gestor.getLastKnownLocation(proveedor) }.getOrNull() }
            .maxByOrNull { ubicacion -> ubicacion.time }
        if (conocida != null) {
            alObtener(conocida.latitude, conocida.longitude, describir(conocida))
            return
        }
        if (proveedores.isEmpty()) {
            alObtener(LATITUD_POR_DEFECTO, LONGITUD_POR_DEFECTO, LUGAR_POR_DEFECTO)
            return
        }

        // 2) Si no hay una conocida, se pide una nueva y se espera como máximo 8 segundos.
        val principal = Handler(Looper.getMainLooper())
        var respondido = false
        val oyente = object : LocationListener {
            override fun onLocationChanged(ubicacion: Location) {
                if (respondido) return
                respondido = true
                gestor.removeUpdates(this)
                alObtener(ubicacion.latitude, ubicacion.longitude, describir(ubicacion))
            }
            // En Android 9 o anterior estos métodos son obligatorios; aquí no hacen nada.
            @Suppress("OVERRIDE_DEPRECATION")
            override fun onStatusChanged(proveedor: String?, estado: Int, extras: Bundle?) { }
            override fun onProviderEnabled(proveedor: String) { }
            override fun onProviderDisabled(proveedor: String) { }
        }
        gestor.requestLocationUpdates(proveedores.first(), 0L, 0f, oyente, Looper.getMainLooper())
        principal.postDelayed({
            if (!respondido) {
                respondido = true
                gestor.removeUpdates(oyente)
                alObtener(LATITUD_POR_DEFECTO, LONGITUD_POR_DEFECTO, LUGAR_POR_DEFECTO)
            }
        }, ESPERA_MAXIMA_MS)
    }

    private fun describir(ubicacion: Location) =
        "Tu ubicación (%.3f, %.3f)".format(ubicacion.latitude, ubicacion.longitude)
}
