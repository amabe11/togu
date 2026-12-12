# Plan de pruebas manuales: Sistema Mercadito

Antes de empezar, presiona **"Restaurar datos de ejemplo"** en la pantalla de inicio. Los casos de cada módulo se ejecutan en orden. Donde dice *(Restaurar)*, hay que volver a restaurar antes del caso.

**QA cruzado (mié 16/12, 20:00–22:00):**

| Quién | Prueba el módulo |
|---|---|
| A | Envíos |
| B | Sedes |
| C | Inventario |

Cada falla se reporta como *Issue* en GitHub, con el ID del caso, lo que pasó y una captura.

| ID | Módulo | Pasos | Resultado esperado | OK |
|---|---|---|---|---|
| INV-01 | Inventario | Consulta **Suma** [2,5] | 100 unidades. La animación visita 7 nodos: [0,7] P, [0,3] P, [0,1] F, [2,3] D=42, [4,7] P, [4,5] D=58, [6,7] F | ☐ |
| INV-02 | Inventario | Consulta **Mínimo** [2,5] | 8 (Arroz 1 kg), con aviso de "reponer" | ☐ |
| INV-03 | Inventario | Chip "Bebidas" + Suma | El rango pasa a [2,3] y el resultado es 42 | ☐ |
| INV-04 | Inventario | Vender 3 de Arroz (pos. 4) | Stock 5. Mínimo [2,5] = 5 y Suma [0,7] = 199. Movimiento VENTA en el historial. La animación baja por [0,7], [4,7], [4,5], [4,4] y recalcula hacia arriba | ☐ |
| INV-05 | Inventario | A continuación, reponer 20 de Gaseosa (pos. 2) | Suma [0,7] = 219 y Mínimo [0,3] = 25 | ☐ |
| INV-06 | Inventario | Vender 100 de Leche | Error "No hay stock suficiente" y nada cambia | ☐ |
| INV-07 | Inventario | *(Restaurar)* Agregar Bebidas / Agua 2 L / 18 | Queda en la pos. 4 y n = 9. Chip Bebidas = [2,4], con Suma = 60 y Mínimo = 12 | ☐ |
| ENV-01 | Envíos | D = 5 → Calcular | 150 kg en 9 iteraciones (mids 325, 212, 156, 128, 142, 149, 153, 151, 150). Plan: D1 paq. 1–5 (150), D2 6–7 (130), D3 8 (80), D4 9 (90), D5 10 (100) | ☐ |
| ENV-02 | Envíos | D = 1, 2, 3, 4, 10, 20 | 550, 280, 210, 170, 100, 100 | ☐ |
| ENV-03 | Envíos | Subir "Cajones de verdura" (100 kg) al primer lugar; D = 5 | 130 kg (el orden importa) | ☐ |
| ENV-04 | Envíos | *(Restaurar)* Agregar un paquete de 120 kg al final; D = 5 | 170 kg | ☐ |
| ENV-05 | Envíos | D = 0 o vacío, y eliminar todos los paquetes | Mensaje de error y botón deshabilitado | ☐ |
| ENV-06 | Envíos | Animación con D = 5 | La tabla muestra las 9 iteraciones. Comparación: 9 llamadas contra 51 de la búsqueda lineal | ☐ |
| SED-01 | Sedes | Ruta más corta Almacén Central → Sede Este | 11 km por Almacén Central → Sede Sur → Sede Norte → Sede Centro → Sede Este | ☐ |
| SED-02 | Sedes | Animar desde Almacén Central | Se extraen en orden Almacén, Sur, Norte, Centro, Feria y Este. Hay 3 mejoras (Norte 4→3, Centro 10→8, Feria 12→10). dist final [0,3,2,8,11,10] | ☐ |
| SED-03 | Sedes | Calcular matriz | Igual a la matriz del anexo de resultados (fila de Centro = [8,5,6,0,3,2]) | ☐ |
| SED-04 | Sedes | Agregar ruta Almacén Central – Sede Este de 9 km | Almacén → Este = 9 km, directo | ☐ |
| SED-05 | Sedes | *(Restaurar)* Eliminar Sede Centro | Almacén → Este = 18 km, por Sur → Feria → Este | ☐ |
| SED-06 | Sedes | Agregar la sede aislada "Sede Valle" | "No existe ruta", y ∞ en la matriz | ☐ |
| SED-07 | Sedes | Ruta con distancia 0, o de una sede a sí misma | Se rechaza con un mensaje | ☐ |
| GEN-01 | General | Restaurar datos de ejemplo | Todo vuelve a los valores iniciales | ☐ |
| GEN-02 | General | Cerrar y volver a abrir la app | Los cambios se mantienen (SQLite) | ☐ |
| GEN-03 | General | `.\gradlew.bat test` | Todos los tests en verde | ☐ |

Abreviaturas de INV-01: P = parcial, F = fuera de rango, D = totalmente dentro.
