package com.biblioteca.principal.service;

import com.biblioteca.principal.dto.*;
import com.biblioteca.principal.model.Autor;
import com.biblioteca.principal.model.Libro;
import com.biblioteca.principal.repository.AutorRepository;
import com.biblioteca.principal.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BibliotecaService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final MultaClient multaClient;

    public BibliotecaService(LibroRepository libroRepository, AutorRepository autorRepository,
                             MultaClient multaClient) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.multaClient = multaClient;
    }

    public List<LibroDTO> listarLibros() {
        return libroRepository.findAll().stream().map(this::aDTO).toList();
    }

    public Optional<LibroDTO> buscarLibro(Long id) {
        return libroRepository.findById(id).map(this::aDTO);
    }

    // Optional vacio si el autor no existe (el controller responde 404).
    public Optional<List<LibroDTO>> librosDeAutor(Long autorId) {
        if (!autorRepository.existsById(autorId)) {
            return Optional.empty();
        }
        return Optional.of(libroRepository.findByAutorId(autorId).stream().map(this::aDTO).toList());
    }

    public List<AutorDTO> listarAutores() {
        return autorRepository.findAll().stream()
                .map(a -> new AutorDTO(a.getId(), a.getNombre(),
                        libroRepository.findByAutorId(a.getId()).stream().map(this::aDTO).toList()))
                .toList();
    }

    // Optional vacio si el autor no existe (el controller responde 400).
    public Optional<LibroDTO> crearLibro(LibroRequest req) {
        Optional<Autor> autor = autorRepository.findById(req.autorId());
        if (autor.isEmpty()) {
            return Optional.empty();
        }
        Libro libro = new Libro();
        libro.setTitulo(req.titulo());
        libro.setSeccion(req.seccion());
        libro.setDiasAtraso(req.diasAtraso());
        libro.setAutor(autor.get());
        return Optional.of(aDTO(libroRepository.save(libro)));
    }

    public AutorDTO crearAutor(AutorRequest req) {
        Autor autor = new Autor();
        autor.setNombre(req.nombre());
        autor = autorRepository.save(autor);
        return new AutorDTO(autor.getId(), autor.getNombre(), List.of());
    }

    // Convierte la entidad a DTO y le agrega la multa que da el auxiliar.
    private LibroDTO aDTO(Libro l) {
        Integer multaPorDia = null;
        Integer multaTotal = null;
        Map multa = multaClient.consultar(l.getSeccion(), l.getDiasAtraso());
        if (multa != null) {
            multaPorDia = (Integer) multa.get("multaPorDia");
            multaTotal = (Integer) multa.get("multaTotal");
        }
        return new LibroDTO(l.getId(), l.getTitulo(), l.getSeccion(), l.getDiasAtraso(),
                l.getAutor().getId(), l.getAutor().getNombre(), multaPorDia, multaTotal);
    }
}
