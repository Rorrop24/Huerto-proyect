package cl.duoc.huerto.usuarios.controller.dto;

// En un sistema real el código se envía por correo. Como este proyecto no tiene servidor de correo,
// el código se devuelve en "codigoDemo" para poder probar la recuperación en la presentación.
public record RecuperacionResponse(String mensaje, String codigoDemo) { }
