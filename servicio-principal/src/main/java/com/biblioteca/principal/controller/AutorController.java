package com.biblioteca.principal.controller;

import com.biblioteca.principal.dto.AutorDTO;
import com.biblioteca.principal.dto.AutorRequest;
import com.biblioteca.principal.service.BibliotecaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/autores")
public class AutorController {

    private final BibliotecaService service;

    public AutorController(BibliotecaService service) {
        this.service = service;
    }

    // GET /api/autores -> 200, los autores con sus libros
    @GetMapping
    public List<AutorDTO> listar() {
        return service.listarAutores();
    }

    // GET /api/autores/{id}/libros -> 200, o 404 si el autor no existe
    @GetMapping("/{id}/libros")
    public ResponseEntity<?> libros(@PathVariable Long id) {
        return service.librosDeAutor(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Autor no encontrado")));
    }

    // POST /api/autores -> 201 creado, o 400 si falta el nombre
    @PostMapping
    public ResponseEntity<AutorDTO> crear(@Valid @RequestBody AutorRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearAutor(req));
    }
}
