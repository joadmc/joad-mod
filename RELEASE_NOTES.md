### Joad Cosmetics v3.8.0 (beta, en preparación)

**Español**

- **Cuenta en la nube (beta, apagada por defecto):** tus cosméticos, monedas, misiones, conjuntos y lo que llevas puesto se guardan en tu cuenta y se bajan en cualquier computadora. Se enciende con `/joad nube activar` y se mira con `/joad nube`.
- **Premium se vincula solo:** con una cuenta de Minecraft premium no hay que hacer nada; se comprueba con Mojang y tu token de Minecraft nunca sale hacia nuestra web.
- **No premium, offline o Android:** `/joad vincular` te da un código de 8 caracteres (caduca en 10 minutos, sirve una vez). Lo escribes en la web con tu cuenta de Google o tu correo y confirmas dos veces: en la web y en el juego (`/joad vincular si`).
- **Sin internet se sigue jugando:** los cambios se guardan y se suben solos después. `/joad sincronizar` sube todo ya. `/joad desvincular` cierra la sesión en ese dispositivo.
- En servidores con el mod sigue mandando el servidor (sus monedas no se mezclan con la nube).

**English**

- **Cloud account (beta, off by default):** cosmetics, coins, missions, outfits and what you wear are saved to your account. Turn it on with `/joad cloud on`.
- **Premium links automatically** through Mojang; your Minecraft token is never sent to our website. Non-premium/offline/Android players use `/joad link` and a one-time 8-character code confirmed on the website and in game (`/joad link yes`).
- Works offline and uploads later (`/joad sync`). `/joad unlink` signs out this device. Modded servers keep their own wallet.

### Joad Cosmetics v3.7.0 (Minecraft 1.17 – 26.4.1 · Fabric, Forge y NeoForge)

**Español**

- **Nuevas alas divinas «Eclipse Real»:** hueso de oro con gemas rosas y tres capas de plumas que van de negro a morado, con puntas rosas que brillan en la oscuridad. Hechas en Blender cubo por cubo (101 cubos, sin IA) y animadas como las demás alas divinas. Precio: 6000 monedas.
- **Pruébatelo antes de comprar:** clic en un cosmético que no tienes y te lo pones gratis para verlo (solo lo ves tú). Se compra con el botón verde.
- **Conjuntos:** botón **Conjuntos** en el guardarropa: guarda lo que llevas, márcalo con ★ y póntelo con un clic. Comandos `/joad outfit guardar|poner|borrar <nombre>` y `/joad outfit siguiente` (hasta 10 conjuntos).
- **Colores:** elige el color de tus cosméticos (Original, Rojo, Azul, Verde, Morado, Dorado, Sombra) con el botón **Color** de la vista previa.
- **Favoritos y filtros:** clic derecho en una tarjeta para marcarla con ★ (salen primero) y nuevo filtro por rareza.
- **Animaciones según lo que haces:** al saltar o caer las alas se abren y aletean, agachado se pliegan; al correr la capa se levanta; agachado el aura se encoge.
- **Emotes más suaves:** movimientos con curvas, sin saltos, los hombros siguen el torso y se funden al cortarlos. Rueda de emotes y giros mejorados.
- **Reglas de ranuras:** un sombrero y un casco ya no se ponen a la vez. La armadura de verdad tapa el cosmético de su ranura (`/joad armadura` o en Conjuntos para cambiarlo). La capa exterior de tu skin ya no asoma por debajo.
- **Ver u ocultar los cosméticos de los demás:** botón **Otros** en el menú o `/joad otros`. Los cosméticos de jugadores a más de 64 bloques no se dibujan (más FPS; se cambia con `othersDistance`).
- **Capa de la Comunidad:** capa morada con la corona de Joad, solo con un código del Discord: `/joad codigo <código>` (en un mundo de un jugador).
- **Regalar monedas:** `/joad regalar <jugador> <cantidad>` en servidores con el mod (máximo 1,000,000 por regalo y 2,000,000 al día). Regalo único de 6,000,000 monedas para xd6767 y david en partidas locales.
- **Guardado seguro:** las monedas, misiones y cosméticos se guardan sin perderse si el juego se cierra de golpe; si un archivo se daña se guarda una copia y no se borra nada.
- **Más estable:** guardarropa más rápido, premios de cajas seguros, títulos largos recortados, troncos de cualquier madera cuentan en misiones y un error al dibujar cosméticos ya no rompe el juego.
- **Inglés y español:** todo lo nuevo sigue el idioma del juego. Comandos en inglés también: `/joad outfit save|wear|delete|next`, `/joad others`, `/joad armor`, `/joad code`, `/joad gift`.

**English**

- **New divine Royal Eclipse wings:** gold bones with pink gems and three layers of feathers fading from black to purple, with pink tips that glow in the dark. Built cube by cube in Blender (101 cubes, no AI) and animated like the other divine wings. Price: 6000 coins.
- **Try before you buy:** click a cosmetic you don't own to wear it for free and see it (only you can see it). Buy it with the green button.
- **Outfits:** new **Outfits** button in the wardrobe: save what you're wearing, star it and put it on with one click. Commands `/joad outfit save|wear|delete <name>` and `/joad outfit next` (up to 10 outfits).
- **Colors:** pick a color for your cosmetics (Original, Red, Blue, Green, Purple, Gold, Shadow) with the **Color** button above the preview.
- **Favorites and filters:** right-click a card to star it (favorites come first) and a new rarity filter.
- **Action animations:** wings open and flap when you jump or fall and fold when you crouch; capes lift when you sprint; auras shrink when you crouch.
- **Smoother emotes:** curved motion with no jumps, shoulders follow the torso and emotes fade out when cancelled. Improved emote wheel and turns.
- **Slot rules:** a hat and a helmet can't be worn together. Real armor hides the cosmetic in its slot (toggle with `/joad armor` or in Outfits). Your skin's outer layer no longer pokes through.
- **Show or hide other players' cosmetics:** **Others** button in the menu or `/joad others`. Cosmetics of players more than 64 blocks away aren't drawn (more FPS; change it with `othersDistance`).
- **Community Cape:** a purple cape with the Joad crown, only with a code from the Discord: `/joad code <code>` (in a singleplayer world).
- **Gift coins:** `/joad gift <player> <amount>` on servers with the mod (up to 1,000,000 per gift and 2,000,000 per day).
- **Safe saving:** coins, quests and cosmetics are saved safely even if the game closes suddenly; if a file gets damaged a copy is kept and nothing is deleted.
- **More stable:** faster wardrobe, safe crate prizes, long titles trimmed, logs of any wood count for quests, and a cosmetic rendering error no longer breaks the game.
- **English and Spanish:** everything new follows the game language.

## Arreglo de idioma / Language fix (30 dic 2026)

- Arreglado: con el juego en inglés, casi todo el menú, las cajas, las misiones y los mensajes del mod salían en español. Ahora todo sigue el idioma del juego (inglés o español), en todas las versiones y loaders.
- Fixed: with the game set to English, most of the mod's menu, crates, quests and chat messages were still in Spanish. Everything now follows the game language (English or Spanish) on every version and loader.
- Nuevo: comandos en inglés `/joad crates`, `/joad quests` y `/joad effects` (siguen los de español).
- New: English commands `/joad crates`, `/joad quests` and `/joad effects` (the Spanish ones still work).
- La descripción del mod (Mod Menu / lista de mods) ahora también está en inglés.
- The mod description (Mod Menu / mods list) is now in English too.
- Corregido (30 dic, mismo día): en el primer arreglo los textos nuevos de inglés y español estaban intercambiados.
- Fixed (30 Dec, same day): in the first build of this fix the new English and Spanish texts were swapped.

## Minecraft 1.17–1.19.4 y NeoForge (29 dic 2026)

- Nuevo: Joad Cosmetics funciona en Minecraft 1.17, 1.17.1, 1.18, 1.18.1, 1.18.2, 1.19, 1.19.1, 1.19.2, 1.19.3 y 1.19.4. Fabric en todas; Forge en todas menos 1.17 (Forge no tiene versión para 1.17). En Forge 1.18 no hay comandos /joad de cliente (usa la tecla del menú).
- Nuevo: versión para NeoForge en 1.20.6, 1.21, 1.21.1, 1.21.3, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2 y 26.3.
- Requisitos: Java 16 para 1.17.x, Java 17 para 1.18–1.20.4 y Java 21 o más para lo demás. En Fabric, Fabric API para tu versión.
- New: Joad Cosmetics runs on Minecraft 1.17, 1.17.1, 1.18, 1.18.1, 1.18.2, 1.19, 1.19.1, 1.19.2, 1.19.3 and 1.19.4. Fabric on all of them; Forge on all except 1.17 (Forge has no 1.17 release). Forge 1.18 has no client /joad commands (use the menu key).
- New: NeoForge builds for 1.20.6, 1.21, 1.21.1, 1.21.3, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2 and 26.3.
- Requirements: Java 16 for 1.17.x, Java 17 for 1.18–1.20.4 and Java 21+ for the rest. On Fabric, Fabric API for your version.

## Minecraft 1.20.x (28 dic 2026)

- Nuevo: Joad Cosmetics funciona en Minecraft 1.20, 1.20.1, 1.20.2, 1.20.3, 1.20.4, 1.20.5 y 1.20.6. Fabric en todas; Forge en todas menos 1.20.5 (Forge no tiene versión para 1.20.5). Cada versión y loader tiene su propio archivo.
- Requisitos: Java 17 para 1.20–1.20.4 y Java 21 para 1.20.5–1.20.6. En Fabric, Fabric API para tu versión.
- New: Joad Cosmetics runs on Minecraft 1.20, 1.20.1, 1.20.2, 1.20.3, 1.20.4, 1.20.5 and 1.20.6. Fabric on all of them; Forge on all except 1.20.5 (Forge has no 1.20.5 release). Each version and loader has its own file.
- Requirements: Java 17 for 1.20–1.20.4 and Java 21 for 1.20.5–1.20.6. On Fabric, Fabric API for your version.

## Arreglo / Fix (23 dic 2026)

- Arreglado: el clic izquierdo no funcionaba en el guardarropa, cajas y misiones en Minecraft 26.3, 26.4 y 26.4.1 (Fabric y Forge).
- Fixed: left click didn't work in the wardrobe, crates and missions on Minecraft 26.3, 26.4 and 26.4.1 (Fabric and Forge).

### Joad Cosmetics v3.5.0 (Minecraft 26.1 – 26.4.1 · Fabric y Forge) · Minecraft 26.x

**Español**

¡Joad Cosmetics ya funciona en Minecraft 26.x!

**Versiones nuevas:** 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4 y 26.4.1, para **Fabric** y **Forge**.

- Todo lo de la 3.5.0 está igual: alas, capas, armaduras, sombreros, mascotas, auras, hechizos, dragones vivos, cofres, monedas, misiones y emotes visibles para todos.
- La mena de monedas sigue apareciendo junto a otras menas, también con la nueva generación de mundo de 26.3.
- Las teclas **J** (cosméticos) y **B** (emotes) siguen igual en 26.4.
- Se sigue pudiendo jugar en 1.21–1.21.11.

**Requisitos:** Java 25. En Fabric, Fabric API para tu versión.

**English**

Joad Cosmetics now runs on Minecraft 26.x!

**New versions:** 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4 and 26.4.1, for **Fabric** and **Forge**.

- Everything from 3.5.0 is unchanged: wings, capes, armor, hats, pets, auras, spells, living dragons, crates, coins, quests, and emotes everyone can see.
- Coin ore still spawns next to other ores, including with 26.3's new world generation.
- The **J** (cosmetics) and **B** (emotes) keys still work on 26.4.
- 1.21–1.21.11 are still supported.

**Requirements:** Java 25. On Fabric, Fabric API for your version.

