package cl.duoc.huerto.usuarios.model;

// Los 4 roles del huerto. Cada uno tiene privilegios distintos en la app.
public enum Rol {
    ADMINISTRADOR,  // gestiona usuarios y todo el huerto
    DOCENTE,        // crea sectores, cultivos y tareas; revisa entregas
    ALUMNO,         // entrega sus tareas y reporta problemas
    ENCARGADO       // encargado de mantenimiento: atiende problemas y el estado de los sectores
}
