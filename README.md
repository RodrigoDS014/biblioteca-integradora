# Biblioteca: proyecto integrador

Alumno en Telegram -> **Bot** (Java, en mi computadora) -> **Servicio principal** (Spring + MySQL, Railway) -> **Servicio de multas** (Spring, sin BD, Railway)

| Pieza | Carpeta | URL publica |
|---|---|---|
| Servicio principal | `servicio-principal/` | https://servicio-principal-production.up.railway.app |
| Servicio de multas (auxiliar) | `servicio-multas/` | https://servicio-multas-production.up.railway.app |
| Servicio de multas en Express / Node.js (punto extra) | `servicio-multas-express/` | https://servicio-multas-express-production.up.railway.app |
| Bot de Telegram | `bot-telegram/` | [@Rodrigo_4A_bot](https://t.me/Rodrigo_4A_bot) |

## Dominio

`Autor` 1 -> N `Libro` (un autor tiene muchos libros). Cada libro tiene `titulo`, `seccion`, `diasAtraso` y su autor.

## Tarifa de multa por seccion

| Seccion | Multa por dia |
|---|---|
| Infantil | $3 |
| General | $5 |
| Referencia | $10 |
| Revistas | $2 |

Ejemplo: `GET /api/multas?seccion=Infantil&dias=3` -> `{"seccion":"Infantil","dias":3,"multaPorDia":3,"multaTotal":9}`.
Una seccion que no esta en la tabla, o dias faltantes o negativos, responde 400.

## Punto extra: servicio de multas en Node.js (Express)

`servicio-multas-express/` es el mismo servicio de multas hecho en Node.js con Express, a partir de la
plantilla `servicio-auxiliar/` del material de apoyo. Tiene el mismo endpoint, las mismas tarifas y las
mismas respuestas que la version en Spring:

```
GET /api/multas?seccion=Infantil&dias=3  ->  {"seccion":"Infantil","dias":3,"multaPorDia":3,"multaTotal":9}
```

El servicio principal usa la version en Spring (la que pide la tarea); la de Express esta desplegada
aparte. Para correrla en local:

```
cd servicio-multas-express
npm install
npm start            # puerto 3001
```

## Servicio principal: endpoints

| Endpoint | Auth | Respuestas |
|---|---|---|
| `GET /api/libros` | publico | 200 con la lista (cada libro trae `multaPorDia` y `multaTotal`) |
| `GET /api/libros/{id}` | publico | 200, o 404 si no existe |
| `GET /api/autores` | publico | 200, los autores con sus libros |
| `GET /api/autores/{id}/libros` | publico | 200, o 404 si el autor no existe |
| `POST /api/libros` | Basic Auth | 201, 400 si faltan datos o el autor no existe, 401 sin credenciales o con credenciales malas |
| `POST /api/autores` | Basic Auth | 201, 400 si falta el nombre, 401 sin credenciales o con credenciales malas |

Ejemplo de body para `POST /api/libros`:

```json
{ "titulo": "El Principito", "seccion": "Infantil", "diasAtraso": 3, "autorId": 1 }
```

El principal le pregunta la multa al auxiliar por HTTP (URL en `AUX_URL`). Si el auxiliar
no responde, el principal contesta igual, con `multaPorDia` y `multaTotal` en `null`.

### Variables de entorno del principal

`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS`, `API_USER`, `API_PASS`, `AUX_URL` (y `PORT`, que pone Railway).

## Credenciales de prueba del Basic Auth

- Usuario: `admin`
- Contrasena: `biblioteca2026`

## Como correr el bot

1. Abre la carpeta `bot-telegram` como proyecto Maven en tu IDE.
2. Crea `token.txt` junto al `pom.xml` con el token de BotFather (una sola linea).
3. Crea `credenciales.txt` junto al `pom.xml` con `admin:biblioteca2026`.
4. Corre la clase `bot.Main`. Debe imprimir "Bot encendido".
5. En Telegram, escribele `hola` a [@Rodrigo_4A_bot](https://t.me/Rodrigo_4A_bot).

`token.txt` y `credenciales.txt` no se suben a GitHub (estan en el `.gitignore`).

Comandos del bot:

- `listar`: la lista de libros con su multa
- `buscar 1`: un libro por id
- `autores`: los autores con sus libros
- `agregar Titulo, Seccion, DiasAtraso, IdAutor`, por ejemplo `agregar El Principito, Infantil, 3, 1`

## Correr los servicios en local

```
cd servicio-multas
./mvnw spring-boot:run            # puerto 8081

cd servicio-principal
# con las variables de entorno de arriba (AUX_URL=http://localhost:8081)
./mvnw spring-boot:run            # puerto 8080
```
