package cl.duoc.fotomotion.data.remote

import cl.duoc.fotomotion.data.remote.dto.*
import retrofit2.http.*

// Endpoints del microservicio del huerto (backend/ms-huerto). Retrofit genera el código que hace cada llamada HTTP.
interface HuertoApi {
    @GET("sectores") suspend fun listarSectores(): List<SectorDto>
    @POST("sectores") suspend fun crearSector(@Body sector: SectorDto): SectorDto
    @PUT("sectores/{id}") suspend fun actualizarSector(@Path("id") id: Long, @Body sector: SectorDto): SectorDto
    @DELETE("sectores/{id}") suspend fun eliminarSector(@Path("id") id: Long)

    @GET("cultivos") suspend fun listarCultivos(): List<CultivoDto>
    @POST("cultivos") suspend fun crearCultivo(@Body cultivo: CultivoDto): CultivoDto
    @PUT("cultivos/{id}") suspend fun actualizarCultivo(@Path("id") id: Long, @Body cultivo: CultivoDto): CultivoDto
    @DELETE("cultivos/{id}") suspend fun eliminarCultivo(@Path("id") id: Long)

    @GET("tareas") suspend fun listarTareas(): List<TareaDto>
    @POST("tareas") suspend fun crearTarea(@Body tarea: TareaDto): TareaDto
    @PUT("tareas/{id}") suspend fun actualizarTarea(@Path("id") id: Long, @Body tarea: TareaDto): TareaDto
    @PUT("tareas/{id}/entrega") suspend fun entregarTarea(@Path("id") id: Long, @Body entrega: EntregaTareaDto): TareaDto
    @PUT("tareas/{id}/revision") suspend fun revisarTarea(@Path("id") id: Long, @Body revision: RevisionTareaDto): TareaDto
    @DELETE("tareas/{id}") suspend fun eliminarTarea(@Path("id") id: Long)

    @GET("problemas") suspend fun listarProblemas(): List<ProblemaDto>
    @POST("problemas") suspend fun reportarProblema(@Body problema: ProblemaDto): ProblemaDto
    @PUT("problemas/{id}/seguimiento") suspend fun seguimientoProblema(@Path("id") id: Long, @Body seguimiento: SeguimientoProblemaDto): ProblemaDto
}
