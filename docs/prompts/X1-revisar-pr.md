# X1 · Revisar un Pull Request de un compañero
Responsable: el revisor del día (B revisa a A, C revisa a B, A revisa a C) · Herramienta: cualquiera · Cuándo: cada noche, antes de integrar
Adjuntar: los archivos que cambió la rama (en GitHub: pestaña "Files changed" del PR)

---

Revisa los cambios de la rama <rama> respecto a main. Archivos: <lista de archivos, o pega el diff del Pull Request>.

Verifica:
1. Que compile y que los tests cubran los casos importantes.
2. Que cumpla AGENTS.md: traducción fiel del .cpp, lógica pura sin UI, pasos registrados desde la ejecución real y que solo toque su paquete.
3. Errores de lógica y casos borde: listas vacías, n = 1, rangos, valores ∞ y entradas inválidas.
4. La claridad de los nombres y los comentarios.

Dame una lista priorizada de problemas: archivo y línea, por qué es un problema y cómo corregirlo. Al final, agrega una explicación sencilla de cómo funciona este código, para que yo también pueda defenderlo. No modifiques archivos.
