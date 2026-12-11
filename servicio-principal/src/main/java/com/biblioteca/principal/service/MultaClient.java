package com.biblioteca.principal.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

// Le pregunta al servicio auxiliar de multas por HTTP.
// La URL del auxiliar va en la variable de entorno AUX_URL.
@Service
public class MultaClient {

    private final RestTemplate restTemplate;

    @Value("${AUX_URL}")
    private String auxUrl;

    public MultaClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Regresa la respuesta del auxiliar, o null si no respondio.
    public Map consultar(String seccion, Integer dias) {
        try {
            String url = auxUrl + "/api/multas?seccion=" + seccion + "&dias=" + dias;
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            // El auxiliar no respondio: la API responde SIN el dato de la multa.
            // El servicio no debe tronar por culpa del auxiliar.
            return null;
        }
    }
}
