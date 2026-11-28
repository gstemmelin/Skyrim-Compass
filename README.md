# Skyrim Compass (Fabric 26.2)

Mod **client-side** para Minecraft **26.2** (Fabric) que agrega una brújula horizontal estilo Skyrim en la parte superior del HUD, sistema completo de waypoints persistentes y menú de configuración en tiempo real con Mod Menu + YACL.

## Requisitos de compilación y ejecución
- **JDK 25** (Eclipse Temurin / Oracle JDK 25) configurado en `JAVA_HOME`
- **Gradle 9.5.1+** (o Gradle Wrapper)
- Dependencias en runtime (carpeta `mods/`):
  - Fabric Loader `>=0.19.0`
  - Fabric API (`0.167.0+26.2`)
  - YetAnotherConfigLib (`3.9.5+26.2`)
  - Mod Menu (`20.0.0+`, opcional pero recomendado para acceder al menú desde la lista de mods)

## Cómo compilar y probar
1. Si aún no tenés el wrapper descargado (`gradlew` / `gradlew.bat`), ejecutá una vez con Gradle 9.5.1 instalado:
   ```bash
   gradle wrapper --gradle-version 9.5.1
   ```
2. Compilá el `.jar` del mod:
   ```bash
   ./gradlew build
   ```
   El archivo compilado quedará en `build/libs/skyrim-compass-1.0.0.jar`.
3. Para lanzar el cliente de prueba directamente:
   ```bash
   ./gradlew runClient
   ```

## Controles por defecto
- **`B`**: Crear waypoint rápido en la posición actual
- **`M`**: Abrir el gestor de waypoints (buscar, filtrar, crear, editar, eliminar, activar/desactivar)
- **`K`**: Mostrar/ocultar la brújula en el HUD
