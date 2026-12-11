package com.biblioteca.principal.dto;

// Respuesta de un libro. multaPorDia y multaTotal las da el servicio
// de multas; si el auxiliar no responde, quedan en null.
public record LibroDTO(
        Long id,
        String titulo,
        String seccion,
        Integer diasAtraso,
        Long autorId,
        String autor,
        Integer multaPorDia,
        Integer multaTotal) {
}
