package bot;

// ============================================================
//  LogicaBot.java  ->  EL ARCHIVO DEL ALUMNO
//  Aqui va la logica de TU bot. La diferencia con otros bots:
//  este bot NO trae los datos adentro. Cada respuesta se la
//  pregunta a TU API usando ClienteApi, y el JSON que vuelve
//  se acomoda como texto para Telegram.
//
//  Ya trae UN comando resuelto como ejemplo: listar.
//  Ese ejemplo espera que tu API responda un arreglo de
//  objetos con los campos id y nombre, asi:
//
//      [ {"id": 1, "nombre": "Ejemplo"}, ... ]
//
//  Si tu API usa otros nombres de campo u otras rutas,
//  ajustas las lineas marcadas y listo.
//
//  Tu trabajo en este archivo:
//    1. Cambiar la ruta del ejemplo por la ruta de TU recurso.
//    2. Completar el comando buscar (patron marcado abajo).
//    3. Completar el comando agregar (patron marcado abajo).
//    4. Escribir el menu con TUS comandos.
// ============================================================

import org.json.JSONArray;
import org.json.JSONObject;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        String texto = mensaje.trim();
        String minusculas = texto.toLowerCase();

        try {
            if (minusculas.equals("hola") || minusculas.equals("menu") || minusculas.equals("/start")) {
                return menu();
            }
            if (minusculas.equals("listar")) {
                return listar();
            }
            if (minusculas.startsWith("buscar")) {
                return buscar(texto);
            }
            if (minusculas.equals("autores")) {
                return autores();
            }
            if (minusculas.startsWith("agregar")) {
                return agregar(texto);
            }
            return "No entendi. Escribe menu para ver lo que puedo hacer.";
        } catch (Exception e) {
            return "No pude conectar con la API. Revisa que este en linea e intentalo de nuevo.";
        }
    }

    private String menu() {
        return "Hola, soy el bot de la Biblioteca. Esto puedo hacer:\n"
                + "- listar: ver todos los libros\n"
                + "- buscar 1: ver un libro por su id\n"
                + "- autores: ver los autores con sus libros\n"
                + "- agregar Titulo, Seccion, DiasAtraso, IdAutor: crear un libro\n"
                + "  ejemplo: agregar El Principito, Infantil, 3, 1\n"
                + "Secciones: Infantil, General, Referencia, Revistas";
    }

    // Arma el texto de un libro. multaPorDia y multaTotal las calculo
    // el servicio de multas y la API las incluyo en la respuesta.
    private String textoLibro(JSONObject l) {
        String texto = l.getInt("id") + ". " + l.getString("titulo")
                + " (" + l.getString("seccion") + ", " + l.getInt("diasAtraso") + " dias de atraso)";
        if (!l.isNull("multaPorDia")) {
            texto += " - multa: $" + l.getInt("multaPorDia") + "/dia, total $" + l.getInt("multaTotal");
        } else {
            texto += " - multa: no disponible";
        }
        return texto;
    }

    private String listar() throws Exception {
        String json = api.get("/api/libros");
        if (json == null) {
            return "La API no encontro esa ruta. Revisa que la ruta de listar sea la de tu API.";
        }
        JSONArray libros = new JSONArray(json);
        if (libros.isEmpty()) {
            return "Todavia no hay libros.";
        }

        StringBuilder sb = new StringBuilder("Libros:\n");
        for (int i = 0; i < libros.length(); i++) {
            JSONObject l = libros.getJSONObject(i);
            sb.append(textoLibro(l)).append(" - ").append(l.getString("autor")).append("\n");
        }
        return sb.toString();
    }

    // El usuario escribe: buscar 1
    private String buscar(String texto) throws Exception {
        String[] partes = texto.split(" ");
        if (partes.length < 2 || !partes[1].matches("\\d+")) {
            return "Escribe el id del libro, por ejemplo: buscar 1";
        }
        String id = partes[1];
        String json = api.get("/api/libros/" + id);
        if (json == null) {
            return "No existe un libro con el id " + id + ".";
        }
        JSONObject l = new JSONObject(json);
        return textoLibro(l) + "\nAutor: " + l.getString("autor");
    }

    // La vista de la relacion 1 a muchos: cada autor con sus libros.
    private String autores() throws Exception {
        String json = api.get("/api/autores");
        if (json == null) {
            return "La API no encontro esa ruta.";
        }
        JSONArray autores = new JSONArray(json);
        if (autores.isEmpty()) {
            return "Todavia no hay autores.";
        }

        StringBuilder sb = new StringBuilder("Autores:\n");
        for (int i = 0; i < autores.length(); i++) {
            JSONObject a = autores.getJSONObject(i);
            sb.append(a.getInt("id")).append(". ").append(a.getString("nombre")).append("\n");
            JSONArray libros = a.getJSONArray("libros");
            if (libros.isEmpty()) {
                sb.append("   (sin libros)\n");
            }
            for (int j = 0; j < libros.length(); j++) {
                sb.append("   - ").append(textoLibro(libros.getJSONObject(j))).append("\n");
            }
        }
        return sb.toString();
    }

    // El usuario escribe: agregar El Principito, Infantil, 3, 1
    private String agregar(String texto) throws Exception {
        String[] datos = texto.substring("agregar".length()).split(",");
        if (datos.length != 4) {
            return "Formato: agregar Titulo, Seccion, DiasAtraso, IdAutor\n"
                    + "ejemplo: agregar El Principito, Infantil, 3, 1";
        }

        JSONObject json = new JSONObject();
        try {
            json.put("titulo", datos[0].trim());
            json.put("seccion", datos[1].trim());
            json.put("diasAtraso", Integer.parseInt(datos[2].trim()));
            json.put("autorId", Long.parseLong(datos[3].trim()));
        } catch (NumberFormatException e) {
            return "Los dias de atraso y el id del autor deben ser numeros.";
        }

        int estado = api.post("/api/libros", json.toString());
        if (estado == 201) {
            return "Libro creado: " + datos[0].trim();
        }
        if (estado == 401) {
            return "No autorizado: revisa el usuario y contrasena de credenciales.txt.";
        }
        if (estado == 400) {
            return "Datos malos o incompletos (revisa que el autor exista).";
        }
        return "La API respondio con estado " + estado + ".";
    }
}
