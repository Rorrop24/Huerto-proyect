package cl.duoc.fotomotion.data.remote

// Direcciones de los servicios que usa la app. Si cambias un puerto en el backend
// (server.port en application.properties), cámbialo también aquí.
//
// 10.0.2.2 es "tu computador" visto desde el emulador de Android.
// En un celular real usa la IP de tu PC en la misma red WiFi, por ejemplo "http://192.168.1.50:8080/api/v1/".
object ConfiguracionApi {
    // Microservicio del huerto: sectores, cultivos, tareas y problemas (backend/ms-huerto).
    const val URL_HUERTO = "http://10.0.2.2:8080/api/v1/"

    // Microservicio de usuarios: login, registro, perfil, roles y recuperación (backend/ms-usuarios).
    const val URL_USUARIOS = "http://10.0.2.2:8081/api/v1/"

    // API externa pública de clima (Open-Meteo). No necesita clave.
    const val URL_CLIMA = "https://api.open-meteo.com/v1/"

    // Segundos que se espera al servidor antes de mostrar "Sin conexión".
    const val SEGUNDOS_ESPERA = 6L
}
