# Estado del proyecto (para continuar con otro asistente)

Última actualización: 13/12/2026. Lee primero `AGENTS.md` (reglas del equipo) y luego este archivo.

## Quién soy
Soy **A**, líder técnico: hago la base, el framework de animación, Inventario (Segment Tree) y la integración. B hace Envíos (búsqueda binaria) y C hace Sedes (Dijkstra).

## Estado actual
- `main` al día; PRs #1–#9 fusionados. Build en verde y **71 tests, 0 fallos**.
- Prompts ejecutados: A1–A6 (todos los míos), X1 (revisé el PR de C).
- C7 (matriz de distancias) ya está en `main` (PR #7).
- PR #8: corregí los errores de Sedes que cerraban la app y la animación de Dijkstra (camino final, colores, líneas de código).
- PR #9: corregí la superposición del grafo en la animación (alto mínimo con desplazamiento, márgenes adaptativos).
- Ejecutable de respaldo: `.\gradlew.bat createDistributable` → `build/compose/binaries/main/app/Mercadito/Mercadito.exe` (hay que copiar toda la carpeta `Mercadito/`). **Hay que regenerarlo**: `main` cambió desde la última vez.

## Pendientes (detalle en `docs/reporte-integracion.md`, sección 3)
- **A:** poner los nombres reales de los integrantes en `app/PantallaInicio.kt` (`SeccionIntegrantes`, hoy dice "Integrante A/B/C").
- **A:** regenerar el ejecutable y probarlo en otra PC sin JDK.
- **A:** prueba visual de Sedes con `.\gradlew.bat run` después de los PR #8 y #9.
- **B:** letras de 10–12 sp en `envios/VistaBusquedaBinaria.kt` y `PanelIteraciones.kt` (subir a 13 sp), leyenda con ACEPTADO repetido, título, `anchoPanelLateral = 300.dp`, aviso del compilador en `PanelIteraciones.kt:263`, README final y guion (B7).
- **C:** hacer pull de `main` antes de seguir en `feature/sedes` (los PR #8 y #9 cambiaron sus archivos).
- **Todos:** `docs/plan-pruebas.md` completo y simulacro de defensa (`docs/prompts/X4-simulacro-defensa.md`).

## Simulacro de defensa (X4) en curso
Módulo: Inventario / Segment Tree. Pregunta 1 respondida (puntaje 0,5/1: faltó decir qué rango cubre cada hijo y justificar 4n). Seguir con la **pregunta 2**: los dos casos base de `consulta` y por qué el neutro es 0 en la suma e `Int.MAX_VALUE` en el mínimo.

## Cómo trabajar
- Windows + PowerShell. Verificar con `.\gradlew.bat build` y `.\gradlew.bat test`. **Nunca** `.\gradlew.bat run` (lo hago yo).
- JDK 21 por toolchain (foojay). No volver a crear `gradle/gradle-daemon-jvm.properties`.
- Rama nueva por cambio (`feature/...`), PR a `main`. Commits en español e imperativo. El asistente solo hace commit/push/PR si se lo pido.
- Proponer un plan breve antes de escribir mucho código.
