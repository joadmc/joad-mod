# Joad Cosmetics (Minecraft 1.21 – 1.21.11 · Fabric y Forge)

Mod de cosméticos 3D para Minecraft Java **1.21 a 1.21.11**, con **Fabric** o **Forge**.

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

## Modelos de Blockbench

Las 14 alas divinas y exclusivas son proyectos de Blockbench (`.bbmodel`, formato Modded Entity) en la carpeta [`blockbench/`](blockbench/). El mod usa la copia de `src/common/resources/assets/joad/bbmodels/`; si editas un modelo, guarda el `.bbmodel` en las dos carpetas y exporta las texturas a `textures/cosmetics/wings_bb/`. Los huesos se animan por su nombre: `right_arm`/`left_arm` aletean, `*_hand` se dobla, `spin_*` gira en Y, `spinz_*` gira en Z, `bob` sube y baja y `flicker` parpadea.

Las 19 capas divinas y exclusivas están en [`blockbench/capes/`](blockbench/capes/) (copia del mod en `bbmodels/capes/`, texturas en `textures/cosmetics/capes_bb/`). Cada una tiene un hueso `cape` y una cadena `row1`…`row8` que ondea fila a fila; las piezas extra usan los mismos nombres (`spin`, `spinz`, `bob`, `flicker`) y `fallN_*` hace caer las monedas.

Los 451 cosméticos Común, Raro, Épico, Legendario y Mítico (todos los módulos menos los emotes) están en [`blockbench/tier/`](blockbench/tier/), separados por carpeta (`wings`, `capes`, `armor`, `hats`, `accessories`, `pets`, `auras`, `spells`). La copia del mod está en `bbmodels/tier/` y todos comparten el atlas `textures/cosmetics/tier/atlas.png` (más `atlas_glow.png` para el brillo). Las alas usan los mismos huesos que las divinas, las capas la cadena `row1`…`row8`, y el resto los grupos de `DivineModels` (`head`, `body`, brazos, piernas, `root`, `pet`) con las animaciones `spin`, `spinr`, `spinz`, `spinx`, `bob`, `pulse`, `sway`, `flap`, `flicker`, `riseN` y `fallN`. Se regeneran con `python3 tools/blockbench_tier/build.py` y los iconos con `python3 tools/blockbench_tier/icons.py`.

## Licencia
Joad Cosmetics se publica bajo la [licencia MIT](LICENSE). © 2026 Joad (joadmc).
