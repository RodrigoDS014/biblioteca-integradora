// ============================================================
//  SERVICIO AUXILIAR: MULTAS POR ATRASO (Express / Node.js)
//
//  Version en Node del servicio de multas (punto extra).
//  Hace lo mismo que servicio-multas (Spring): UNA sola
//  responsabilidad, calcular la multa de un libro segun su
//  seccion y los dias de atraso. NO tiene base de datos.
// ============================================================

const express = require("express");
const app = express();

// Railway asigna el puerto en PORT. En local usamos el 3001
// para no chocar con la API principal.
const PORT = process.env.PORT || 3001;

app.use(express.json());

// Ruta de salud.
app.get("/", (req, res) => {
  res.json({ servicio: "multas (express)", estado: "ok" });
});

// --------------------------------------------------------
//  GET /api/multas?seccion=Infantil&dias=3
//  -> { seccion: "Infantil", dias: 3,
//       multaPorDia: 3, multaTotal: 9 }
//
//  Patron de un endpoint del auxiliar:
//    1. Lee los datos de req.query.
//    2. Si falta un dato o no es valido -> 400.
//    3. Aplica la regla: multa por dia segun la seccion.
//    4. Responde el resultado en JSON.
// --------------------------------------------------------

// Tarifa por dia de cada seccion (en pesos).
const TARIFAS = {
  "Infantil": 3,
  "General": 5,
  "Referencia": 10,
  "Revistas": 2
};

app.get("/api/multas", (req, res) => {
  const seccion = req.query.seccion || "";
  const dias = parseInt(req.query.dias);

  if (!(seccion in TARIFAS) || isNaN(dias) || dias < 0) {
    return res.status(400).json({
      message: "Datos invalidos. Secciones validas: " + Object.keys(TARIFAS).join(", ")
        + "; dias debe ser un numero mayor o igual a 0"
    });
  }

  const multaPorDia = TARIFAS[seccion];

  res.json({
    seccion: seccion,
    dias: dias,
    multaPorDia: multaPorDia,
    multaTotal: multaPorDia * dias
  });
});

app.listen(PORT, () => {
  console.log("Servicio de multas (Express) corriendo en el puerto " + PORT);
});
