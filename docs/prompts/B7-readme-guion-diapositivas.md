# B7 · README, guion de exposición y diapositivas
Responsable: B · Herramienta: Gemini o ChatGPT · Cuándo: mié 16/12, 14:00–17:30
Adjuntar: @AGENTS.md @docs/explicacion-segment-tree.md @docs/explicacion-busqueda-binaria.md @docs/explicacion-dijkstra.md

---

Con la información adjunta (AGENTS.md y las explicaciones de los 3 algoritmos), escribe estos 3 archivos:

1. README.md completo (reemplaza el actual), en español:
   - Título y descripción del "Sistema Mercadito".
   - Capturas: deja los enlaces docs/capturas/inicio.png, inventario.png, envios.png y sedes.png. Las tomamos después.
   - Tabla de los 3 módulos: problema, algoritmo, archivo de clase en docs/referencia-cpp/, complejidad y archivo Kotlin principal.
   - Requisitos: JDK 21 o posterior, o el JBR que trae Android Studio. No hace falta instalar Gradle.
   - Cómo ejecutar (.\gradlew.bat run) y cómo correr los tests (.\gradlew.bat test).
   - Estructura de carpetas.
   - Base de datos: diagrama entidad-relación en Mermaid de las 6 tablas.
   - Cómo se generan las animaciones: los pasos se registran durante la ejecución real.
   - Integrantes y responsabilidades (A, B, C).
   - Sección "Uso de asistentes de IA", por transparencia: qué herramientas usamos, y que todo el código fue revisado, probado y entendido por el equipo.
2. docs/guion-exposicion.md: guion de 15 minutos.
   - Reparto del tiempo:

     | Minutos | Parte | Quién |
     |---|---|---|
     | 1 | Introducción | A |
     | 4 | Inventario / Segment Tree | A |
     | 4 | Envíos / Búsqueda binaria | B |
     | 4 | Sedes / Dijkstra | C |
     | 2 | Arquitectura y cierre | B |

   - Para cada parte: qué explicar y qué clic hacer en la demo, usando los datos de ejemplo (Suma [2,5] = 100; D = 5 → 150 kg; Almacén Central → Sede Este = 11 km).
   - Ideas clave en viñetas, NO un texto para memorizar.
3. docs/diapositivas.md: contenido de 9 diapositivas.
   - Temas: título; el problema del mercadito; Segment Tree; Búsqueda binaria; Dijkstra; arquitectura; animaciones; pruebas y resultados; conclusiones.
   - Cada diapositiva lleva título, de 3 a 5 viñetas, y qué imagen o captura poner.

Si no puedes editar archivos, entrega cada archivo completo con su ruta.
