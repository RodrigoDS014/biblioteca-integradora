package com.biblioteca.principal.controller;

import com.biblioteca.principal.dto.LibroDTO;
import com.biblioteca.principal.dto.LibroRequest;
import com.biblioteca.principal.service.BibliotecaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final BibliotecaService service;

    public LibroController(BibliotecaService service) {
        this.service = service;
    }

    // GET /api/libros -> 200 con la lista
    @GetMapping
    public List<LibroDTO> listar() {
        return service.listarLibros();
    }

    // GET /api/libros/{id} -> 200, o 404 si no existe
    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable Long id) {
        return service.buscarLibro(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Libro no encontrado")));
    }

    // POST /api/libros -> 201 creado, o 400 si falta un dato (con @Valid)
    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody LibroRequest req) {
        return service.crearLibro(req)
                .<ResponseEntity<?>>map(l -> ResponseEntity.status(HttpStatus.CREATED).body(l))
                .orElse(ResponseEntity.badRequest()
                        .body(Map.of("message", "El autor con id " + req.autorId() + " no existe")));
    }
}
