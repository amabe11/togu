# B2 · Tests de capacidad mínima y explicación para estudiar
Responsable: B · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: dom 13/12, 10:00–12:30
Adjuntar: @src/main/kotlin/mercadito/envios/CapacidadMinima.kt @docs/referencia-cpp/BusquedaBinaria.cpp

---

1) Crea src/test/kotlin/mercadito/envios/CapacidadMinimaTest.kt (kotlin.test con JUnit 5) para la clase CapacidadMinima adjunta. Casos:
- Pesos [10, 20, 30, 40, 50, 60, 70, 80, 90, 100]:

  | D | Respuesta |
  |---|---|
  | 1 | 550 |
  | 2 | 280 |
  | 3 | 210 |
  | 4 | 170 |
  | 5 | 150 |
  | 10 | 100 |
  | 20 | 100 |
- [30, 20, 20, 40, 10, 40] con D = 3 → 60.
- [10, 20, 30, 10, 10] con D = 4 → 30.
- El orden importa: [100, 10, 20, 30, 40, 50, 60, 70, 80, 90] con D = 5 → 130, no 150.
- asignacionDias(150) con los pesos 10..100 = [1, 1, 1, 1, 1, 2, 2, 3, 4, 5].
- Historial de iteraciones de resolver(pasos) con los pesos 10..100 y D = 5 (usa pasos.last().iteraciones): 9 iteraciones.

  | Iteración | mid | ¿Factible? |
  |---|---|---|
  | 1 | 325 | sí |
  | 2 | 212 | sí |
  | 3 | 156 | sí |
  | 4 | 128 | no |
  | 5 | 142 | no |
  | 6 | 149 | no |
  | 7 | 153 | sí |
  | 8 | 151 | sí |
  | 9 | 150 | sí |
- Prueba aleatoria: 500 casos con semilla fija. Compara resolver() con una búsqueda lineal que prueba capacidades desde max hasta sum y devuelve la primera factible.
- Monotonía: con los pesos 10..100 y D = 5, para todo c en [100, 549], si factibilidad(c) es true, factibilidad(c + 1) también lo es.
- Con pasos y sin pasos se obtiene la misma respuesta, y el último paso tiene respuesta = 150.
- Validaciones: una lista vacía o D = 0 lanzan IllegalArgumentException.

2) Crea docs/explicacion-busqueda-binaria.md (para estudiar), con:
- el problema;
- la relación con el problema de las ánforas de la clase (la misma plantilla: factibilidad + búsqueda en el universo de soluciones);
- por qué factibilidad es monótona;
- por qué los límites son A = máx y B = suma;
- el invariante "la respuesta siempre está en [izq, der]";
- por qué der = mid y no mid − 1, y por qué el ciclo termina;
- por qué la complejidad es O(n · log(suma − máx)): cada factibilidad es O(n) y hay unas log₂(B − A + 1) iteraciones;
- por qué no se pueden ordenar los paquetes;
- la tabla de las 9 iteraciones del ejemplo (izq, der, mid, días, ¿factible?).

Si no puedes editar archivos, entrega ambos archivos completos. Dime también cómo correr los tests desde Android Studio.
