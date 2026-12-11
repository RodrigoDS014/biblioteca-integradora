package com.biblioteca.principal.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Lo que llega en el POST /api/libros. Si falta un dato -> 400.
public record LibroRequest(
        @NotBlank String titulo,
        @NotBlank String seccion,
        @NotNull @Min(0) Integer diasAtraso,
        @NotNull Long autorId) {
}
