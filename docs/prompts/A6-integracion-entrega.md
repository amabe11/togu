# A6 · Integración, pulido y versión de respaldo
Responsable: A · Herramienta: Claude Code · Cuándo: mié 16/12, 14:00–18:00
Adjuntar: nada extra (CLAUDE.md ya importa AGENTS.md)

---

Lee AGENTS.md. Actúa como integrador: los 3 módulos ya están en main.

1. Ejecuta .\gradlew.bat build y .\gradlew.bat test.
   - Si algo falla en un archivo compartido (Main.kt, app/, datos/, animacion/, build.gradle.kts), corrígelo.
   - Si falla dentro de inventario/, envios/ o sedes/, NO lo corrijas: anótalo para su responsable.
2. Quita la demo provisional (DemoAnimacion.kt y su botón) y deja la pantalla de inicio final:
   - Título.
   - 3 tarjetas, cada una con problema, algoritmo, complejidad, responsable y botón para ir al módulo. Complejidades:
     - O(log n) por consulta y actualización;
     - O(n·log(suma − máx));
     - O((V + E)·log V).
   - Botón "Restaurar datos de ejemplo".
   - Integrantes.
3. Revisa la consistencia visual entre módulos: títulos, márgenes, tamaños de letra para proyector, uso de ColoresAnimacion y de PlantillaVisualizacion. Los cambios para los otros módulos van como lista; no los apliques.
4. Revisa el README (lo escribe B) solo para que los comandos y las rutas sean correctos.
5. Empaquetado de respaldo:
   - Ejecuta .\gradlew.bat createDistributable y dime dónde quedó el ejecutable (build/compose/binaries/main/app/).
   - Confirma que build.gradle.kts tiene modules("java.sql").
6. Genera docs/reporte-integracion.md con:
   - el estado de build y tests;
   - los hallazgos por responsable (A, B, C), con archivo y descripción;
   - un checklist de lo que falta para la v1.0.

No hagas commit (lo hago yo). Al final, explícame cada cambio que hiciste.
