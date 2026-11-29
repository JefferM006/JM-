# JM Meadow (Fabric, Minecraft 1.21.11)

Mod **solo de cliente** y **solo visual**. No agrega mobs, bloques ni entidades.
Se instala igual que cualquier mod y funciona en tus mundos y en servidores (el servidor no necesita tenerlo).

## Qué agrega
Sobre los bloques de césped (`grass_block`), encima de lo que ya tengan (tu resource pack se respeta):
- Césped pixelado (128 px por bloque) en 3 alturas, con degradado interno y **movimiento de viento** (textura animada).
- Honguitos (rojos, marrones, beige), helechos, bolitas de diente de león, bellotas.
- Hojas caídas, parches de musgo.
- Hileras de hormigas animadas, mariquita, escarabajo y caracol.
- Mariposas, abejitas y libélulas volando (son partículas: sin IA, sin colisión, no se pueden golpear).

El color del césped y los helechos sigue el color del bioma, igual que tus tréboles.

## Cómo obtener el .jar (sin instalar nada)
1. Crea un repositorio en GitHub (puede ser privado) y sube **todo el contenido de esta carpeta**.
2. Ve a la pestaña **Actions** → workflow **build** → entra a la última ejecución.
3. Abajo, en **Artifacts**, descarga `jm-meadow-jar`. Dentro está `jm-meadow-0.1.0.jar`.
4. Ponlo en la carpeta `mods` junto a **Fabric API 0.141.3+1.21.11** (o más nuevo para 1.21.11).

## Cómo compilarlo en tu PC (alternativa)
Necesitas JDK 21 y Gradle 9.2.1 (o el wrapper): `gradle build`. El jar queda en `build/libs/`.

## Configuración
Se crea sola en `config/jm_meadow.json` al abrir el juego. Ejemplos:
- `grassDensity`: 0 = nada de césped, 1 = normal, 1.5 = frondoso.
- `detailDensity`: multiplica la cantidad de honguitos, hojas, etc. (0 = ninguno).
- `mushrooms`, `ferns`, `fallenLeaves`, `moss`, `ants`, ... : se activan o desactivan una por una.
- `maxFlyers`: máximo de mariposas/abejas/libélulas a la vez (14 por defecto). Bájalo si quieres aún menos carga.
- `flyers`: false apaga los voladores.
Los cambios en bloques se ven al recargar chunks (**F3 + A**).

## Estado (importante)
Esta versión 0.1.0 está escrita con la API de Fabric 1.21.11, pero **no pudo compilarse ni probarse dentro de Minecraft**
en el entorno donde se creó. Si el build falla, copia el error de la pestaña Actions y se corrige.

## Estructura
- `src/main/java/dev/jmmeadow/` código (envuelve el modelo del césped, catálogo de decoración, partículas voladoras, config).
- `src/main/resources/assets/jm_meadow/` texturas, modelos y partículas.
