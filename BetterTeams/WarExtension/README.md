# Sistema de Guerras de Clanes - Extensión para BetterTeams

Este plugin añade un sistema de guerras entre clanes compatible con BetterTeams.

## Características

- Declarar guerra a otros clanes
- Sistema de puntuación basado en kills
- Recompensas automáticas de **LLAVE KOTH** para el ganador
- Cooldown entre guerras
- Requisitos mínimos de jugadores online
- Comandos para ver estado y rendirse

## Comandos

| Comando | Descripción |
|---------|-------------|
| `/clanwar declare <clan>` | Declarar guerra a un clan |
| `/clanwar status` | Ver estado de la guerra actual |
| `/clanwar score` | Ver puntuación de la guerra |
| `/clanwar surrender` | Rendirse (solo líderes/admin) |
| `/clanwar admin stop` | Detener guerra actual (admin) |

## Cómo funciona

1. Un líder de clan usa `/clanwar declare <clan>` para declarar guerra
2. Ambos clanes necesitan al menos 2 jugadores online
3. La guerra dura 30 minutos (configurable)
4. Ganas 1 punto por cada kill a un jugador del clan enemigo
5. Ganas 3 puntos por matar al líder del clan enemigo
6. El primer clan en llegar a 10 puntos gana
7. **Todos los miembros del clan ganador reciben una LLAVE KOTH**

## Compilación

### Requisitos
- Java 8 o superior
- Maven 3.6+
- BetterTeams.jar (descargar del servidor o Spigot)

### Pasos

1. **Descarga BetterTeams.jar** y colócalo en la carpeta del proyecto:
```bash
mkdir -p libs
cp /ruta/al/BetterTeams.jar libs/
```

2. **Instala BetterTeams en tu repositorio Maven local:**
```bash
mvn install:install-file \
  -Dfile=libs/BetterTeams.jar \
  -DgroupId=com.booksaw \
  -DartifactId=BetterTeams \
  -Dversion=4.9.0 \
  -Dpackaging=jar
```

3. **Compila el plugin:**
```bash
mvn clean package
```

4. **Encuentra el JAR compilado en:**
```
target/ClanWar-1.0.0.jar
```

5. **Copia al servidor:**
```bash
cp target/ClanWar-1.0.0.jar /ruta/al/servidor/plugins/
```

## Instalación

1. Asegúrate de tener **BetterTeams** instalado y funcionando
2. Copia `ClanWar-1.0.0.jar` a tu carpeta `plugins/`
3. Reinicia el servidor
4. Configura `plugins/ClanWar/config.yml` según tus necesidades

## Configuración

Edita `plugins/ClanWar/config.yml`:

```yaml
# Duración de la guerra en minutos
warDuration: 30

# Mínimo de jugadores online para declarar guerra
minPlayersOnline: 2

# Cooldown entre guerras (minutos)
warCooldown: 60

# Puntos necesarios para ganar
scoreToWin: 10

# COMANDO DE LLAVE KOTH - PERSONALIZA ESTO
rewardCommand: "give %player% tripwire_hook{display:{Name:'\\\"\\u00a76Llave KOTH\\u00a7r\\\"'}} 1"
```

## IMPORTANTE - Configuración de la Llave KOTH

### Opción 1: Comando de items personalizado
Modifica `rewardCommand` en el config con el comando de tu plugin de llaves:

```yaml
# Ejemplo con plugin de crates:
rewardCommand: "crate givekey koth %player% 1"

# Ejemplo con comando de items:
rewardCommand: "mi give LLAVE_KOTH %player% 1"

# Ejemplo con give vanilla:
rewardCommand: "give %player% tripwire_hook{display:{Name:'\\\"\\u00a76Llave KOTH\\u00a7r\\\"',Lore:['\\\"\\u00a77Recompensa de Guerra\\u00a7r\\\"']}} 1"
```

### Opción 2: Integración con plugin KOTH existente
Si ya tienes un plugin KOTH (como CrazyCrates, AdvancedCrates, etc.), busca su comando para dar llaves y úsalo en la configuración.

## Permisos

| Permiso | Descripción |
|---------|-------------|
| `clanwar.use` | Usar el sistema de guerras (default: true) |
| `clanwar.admin` | Administrar guerras (default: op) |

## Eventos de Puntuación

Durante la guerra se otorgan puntos por:

| Acción | Puntos |
|--------|--------|
| Matar jugador enemigo | +1 |
| Matar líder enemigo | +3 |
| Morir | 0 (no penaliza) |

## Recompensas al Ganar

1. **LLAVE KOTH** para cada miembro del clan ganador
2. Dinero al banco del clan (si Vault está activo)
3. Score adicional para el clan

## Soporte

Si tienes problemas:
1. Verifica que BetterTeams esté instalado
2. Verifica la versión de tu servidor (1.16+)
3. Revisa los logs del servidor
4. Asegúrate de que el comando de recompensa funcione manualmente

## Licencia

Este plugin es de código abierto. Puedes modificarlo y distribuirlo libremente.

## Créditos

- Creado como extensión para BetterTeams
- Compatible con Vault para economía
