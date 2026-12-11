package com.biblioteca.principal.dto;

import jakarta.validation.constraints.NotBlank;

// Lo que llega en el POST /api/autores. Si falta el nombre -> 400.
public record AutorRequest(@NotBlank String nombre) {
}
