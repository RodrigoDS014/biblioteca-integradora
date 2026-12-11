package com.biblioteca.multas;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

// ============================================================
//  SERVICIO AUXILIAR: MULTAS POR ATRASO
//  Una sola responsabilidad: calcular la multa de un libro
//  segun su seccion y los dias de atraso. Sin base de datos.
// ============================================================
@RestController
public class MultaController {

    // Tarifa por dia de cada seccion (en pesos).
    private static final Map<String, Integer> TARIFAS = Map.of(
            "Infantil", 3,
            "General", 5,
            "Referencia", 10,
            "Revistas", 2
    );

    // Ruta de salud.
    @GetMapping("/")
    public Map<String, String> salud() {
        return Map.of("servicio", "multas", "estado", "ok");
    }

    // EJEMPLO: GET /api/multas?seccion=Infantil&dias=3
    //   -> { seccion: "Infantil", dias: 3, multaPorDia: 3, multaTotal: 9 }
    @GetMapping("/api/multas")
    public ResponseEntity<Map<String, Object>> calcular(
            @RequestParam(required = false) String seccion,
            @RequestParam(required = false) Integer dias) {

        if (seccion == null || !TARIFAS.containsKey(seccion) || dias == null || dias < 0) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Datos invalidos. Secciones validas: " + TARIFAS.keySet()
                            + "; dias debe ser un numero mayor o igual a 0"));
        }

        int multaPorDia = TARIFAS.get(seccion);
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("seccion", seccion);
        respuesta.put("dias", dias);
        respuesta.put("multaPorDia", multaPorDia);
        respuesta.put("multaTotal", multaPorDia * dias);
        return ResponseEntity.ok(respuesta);
    }
}
