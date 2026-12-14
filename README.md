# Joad Cosmetics (Minecraft 1.21 – 1.21.11 · Fabric y Forge)

Mod de cosméticos inspirado en Essential para Minecraft Java **1.21 a 1.21.11**, con **Fabric** o **Forge**.

## Contenido
- Alas 3D animadas, capas, armaduras 3D por piezas, sombreros, accesorios, mascotas, hechizos, auras y emotes.
- Rarezas: Común, Raro, Épico, Legendario, Mítico y Divino.
- Cajas sorpresa (Básica, Épica, Legendaria, Mítica, Divina, Tormenta, Cosmos y Joad) y monedas del mod.
- Menas de monedas ● bajo tierra: solo junto a diamantes y otras menas; al minarlas dan de 1 a 10 monedas por probabilidades.
- Multijugador: los demás jugadores ven tus cosméticos en LAN y en servidores que tengan el mod.
- Español e inglés según el idioma del juego.

## Controles
- **J** o `/joad`: abrir el guardarropa.
- **B** o `/emote`: rueda de emotes.
- `/joad cajas`: abrir cajas · `/joad efectos`: activar/desactivar partículas · `/joad clear`: quitar todo.

## Requisitos
- Minecraft Java **1.21 a 1.21.11**
- **Fabric**: Fabric Loader 0.16.0 o superior y Fabric API de tu versión de Minecraft
- **Forge**: Forge para tu versión de Minecraft (1.21.2 no tiene versión en Forge)
- Java 21 o superior

## Instalación
1. Instala Fabric (con Fabric API) o Forge para tu versión de Minecraft.
2. En [Releases](https://github.com/joadmc/joad-mod/releases/latest) descarga el `.jar` de tu cargador y versión: `joad-<versión>+fabric-<mc>.jar` o `joad-<versión>+forge-<mc>.jar` (**no** el `-sources.jar`).
3. Cópialo en tu carpeta `mods` (`.minecraft/mods` en PC, o la carpeta mods de tu launcher en Android/iOS).

## Multijugador
- **Mundo LAN / un jugador**: funciona directamente.
- **Servidor**: instala el mismo `.jar` (y Fabric API si es Fabric) en la carpeta `mods` del servidor. Cada jugador que quiera ver o mostrar cosméticos debe tener el mod.
- En servidores sin el mod, los cosméticos solo se ven en tu pantalla.

## Compilar
- Fabric: `cd fabric && ./gradlew build -Pmc=1.21.11`
- Forge: `cd forge && ./gradlew build -Pmc=1.21.11`
- Cada versión de Minecraft tiene su archivo en `versions/`. El código está en `src/common` (compartido), `src/fabric` y `src/forge`; las diferencias por versión se marcan con `//? >=1.21.6`, `//? else`, `//? end`.

## Publicar una versión nueva
1. Cambia `version` en `gradle.properties`.
2. Actualiza `RELEASE_NOTES.md`.
3. Haz push a `main`: GitHub Actions compila las 23 combinaciones y crea la release `v<versión>` con todos los `.jar`.
