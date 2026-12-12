@AGENTS.md

## Notas para Claude Code
- La shell es PowerShell en Windows. Para verificar, usa `.\gradlew.bat build` y `.\gradlew.bat test`. Nunca ejecutes `.\gradlew.bat run`: abre la ventana y bloquea la sesión. La prueba visual la hace la persona.
- Si Gradle falla por la versión de Java, usa un JDK 21 o posterior. El de Android Studio sirve: `C:\Program Files\Android\Android Studio\jbr`.
- No hagas commit ni push. La persona revisa y los hace, para que su autoría quede en el historial.
- Antes de escribir mucho código, propone un plan breve.
