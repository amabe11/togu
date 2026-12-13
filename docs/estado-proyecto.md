# Estado del proyecto (para continuar con otro asistente)

Última actualización: 13/12/2026 (después del pulido final). Lee primero `AGENTS.md` (reglas del equipo) y luego este archivo.

## Quién soy
Soy **A**, líder técnico: hago la base, el framework de animación, Inventario (Segment Tree) y la integración. B hace Envíos (búsqueda binaria) y C hace Sedes (Dijkstra).

## Estado actual
- `main` al día; PRs #1–#11 fusionados (más `feature/pulido-final`). Build **sin avisos** y **73 tests, 0 fallos**.
- Prompts ejecutados: todos los de A (A1–A6), B (B1–B7) y C (C1–C7), más X1 (revisión del PR de C).
- PR #8 y #9: correcciones de Sedes (errores que cerraban la app, animación de Dijkstra, superposición del grafo).
- PR #11 (B): README final, guion de exposición, diapositivas y capturas.
- `feature/pulido-final`: nombres reales en la app, la portada y el guion; ajustes visuales y aviso del compilador de Envíos; línea del paquete que no cabe visible en el código de Envíos.
- Ejecutable de respaldo: `.\gradlew.bat createDistributable` → `build/compose/binaries/main/app/Mercadito/Mercadito.exe` (hay que copiar toda la carpeta `Mercadito/`). Regenerarlo después de fusionar `feature/pulido-final`.

## Pendientes (detalle en `docs/reporte-integracion.md`, sección 3)
- **Todos:** ejecutar los 23 casos de `docs/plan-pruebas.md` con `.\gradlew.bat run` y marcar la columna OK.
- **A:** regenerar el ejecutable, probarlo en otra PC sin JDK y guardar una copia en USB o en la nube.
- **B y C:** hacer pull de `main` y repasar los cambios que A hizo en sus módulos.
- **Todos:** simulacro de defensa (`docs/prompts/X4-simulacro-defensa.md`).

## Simulacro de defensa (X4) en curso
Módulo: Inventario / Segment Tree. Pregunta 1 respondida (puntaje 0,5/1: faltó decir qué rango cubre cada hijo y justificar 4n). Seguir con la **pregunta 2**: los dos casos base de `consulta` y por qué el neutro es 0 en la suma e `Int.MAX_VALUE` en el mínimo.

## Cómo trabajar
- Windows + PowerShell. Verificar con `.\gradlew.bat build` y `.\gradlew.bat test`. **Nunca** `.\gradlew.bat run` (lo hago yo).
- JDK 21 por toolchain (foojay). No volver a crear `gradle/gradle-daemon-jvm.properties`.
- Rama nueva por cambio (`feature/...`), PR a `main`. Commits en español e imperativo. El asistente solo hace commit/push/PR si se lo pido.
- Proponer un plan breve antes de escribir mucho código.
