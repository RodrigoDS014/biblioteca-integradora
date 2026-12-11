package com.biblioteca.principal.dto;

import java.util.List;

// Respuesta de un autor con sus libros (la vista de la relacion 1 a muchos).
// Se usan DTO para que el JSON no se cicle (Autor -> Libro -> Autor...).
public record AutorDTO(Long id, String nombre, List<LibroDTO> libros) {
}
