 # Sistema Mercadito

Proyecto Final de Algorítmica II: app de escritorio en Kotlin + Compose Multiplatform (Material 3) con SQLite.
Gestiona el inventario, los envíos y las sedes de un mercadito con tres algoritmos vistos en clase.
Cada módulo anima la ejecución real de su algoritmo paso a paso.

## Requisitos
- JDK 21 o posterior, o el JBR que trae Android Studio (`C:\Program Files\Android\Android Studio\jbr`).
- No hace falta instalar Gradle: el proyecto trae el Gradle Wrapper (`gradlew.bat`).

## Cómo ejecutar
```powershell
.\gradlew.bat run
```
La base de datos se crea sola en `~/.mercadito/mercadito.db` con datos de ejemplo.

## Cómo correr los tests
```powershell
.\gradlew.bat test
```

## Integrantes
| Integrante | Módulo | Algoritmo |
|---|---|---|
| A | Inventario por rangos (y base del proyecto) | Segment Tree (suma y mínimo) |
| B | Envíos: capacidad mínima del camión | Búsqueda binaria sobre la respuesta |
| C | Sedes: distancias mínimas | Dijkstra con `set<pair>` (TreeSet) |
