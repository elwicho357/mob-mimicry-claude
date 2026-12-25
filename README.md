# Mímica de Mobs (Fabric 1.21 / 1.21.1, Java 21)

## Compilar y probar
1. Necesitas JDK 21. El zip no incluye el wrapper de Gradle: genera uno con
   `gradle wrapper --gradle-version 8.10` (Gradle instalado) o copia `gradlew`,
   `gradlew.bat` y `gradle/wrapper/` de la plantilla oficial de Fabric.
2. `./gradlew build` (el jar queda en `build/libs/`) o `./gradlew runClient`.
3. Con trucos activados: `/summonmimic sniper_cow | boom_villager | loot_pig | tnt_chicken`

## Disparadores
| Tipo | Cómo probarlo |
|---|---|
| sniper_cow | Golpéala o acércate a menos de 4 bloques |
| boom_villager | Clic derecho |
| loot_pig | Cofre colocado por ti, con armadura, a 8 bloques o menos |
| tnt_chicken | Golpéalo |

Nota: en modo creativo no recibes daño; prueba flechas y explosiones en supervivencia.

## Estado de verificación
El proyecto **no se ha compilado ni ejecutado** (no había acceso a los repositorios
de Minecraft/Fabric). Se revisó la sintaxis y se contrastaron algunas firmas clave
con el javadoc de Yarn 1.21+build.9. Si `build` falla, copia el primer error.

## Configuración: `config/mimicry.json`
`mimicChance` (0.15), `villagerExplosionPower`, `sniperShotIntervalTicks`,
`chickenTntFuseTicks` y `typesByEntity` (qué tipos puede recibir cada especie).
Los cambios se aplican al reiniciar.

## Decisiones de diseño
- Las ovejas no tenían un tipo propio: reciben al azar sniper_cow o tnt_chicken.
- La TNT del pollo **rompe bloques**, como la TNT normal.
- El pollo mímico tiene 20 PV para sobrevivir al golpe y poder huir.
- El cerdo ignora cofres de botín sin abrir y respeta la regla `mobGriefing`.
- El sorteo ocurre al generarse la entidad; los mobs ya existentes no cambian.

## Renderizado de la armadura (y el arco)
Vanilla no dibuja equipo en cerdos, vacas ni ovejas, y `ArmorFeatureRenderer`
exige un modelo bípedo. La alternativa está en `client/EquippedItemsFeature`:
dibuja los objetos como ítems sobre el lomo (armadura) o ante el hocico (arco).
Si quedan descolocados, ajusta los números de las llamadas a `draw(...)`.

La lógica funciona con clientes vanilla en un servidor con el mod; esos clientes
no verán el arco ni la armadura, pero sí todo lo demás.
