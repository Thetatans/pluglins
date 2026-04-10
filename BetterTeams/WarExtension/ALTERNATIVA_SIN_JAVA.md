# Alternativa sin Java - Sistema de Guerras con Comandos

Si NO puedes compilar el plugin Java, aquí tienes una alternativa usando **solo comandos de Minecraft** y funciones (datapacks).

## Opción A: Usando Skript (Plugin)

Si tienes el plugin **Skript** instalado, puedes crear el sistema de guerras con un script:

### Paso 1: Instalar Skript
Descarga Skript desde: https://github.com/SkriptLang/Skript/releases

### Paso 2: Crear el script de guerras
Crea el archivo: `plugins/Skript/scripts/clanwars.sk`

```skript
# Sistema de Guerras de Clanes para BetterTeams
# Requiere: Skript, BetterTeams

options:
    warDuration: 30 minutes
    minPlayers: 2
    scoreToWin: 10
    cooldown: 60 minutes

variables:
    {war.active} = false
    {war.team1} = ""
    {war.team2} = ""
    {war.score::*} = 0
    {war.startTime} = 0
    {war.cooldown::*} = 0

command /clanwar [<text>] [<text>]:
    trigger:
        if arg-1 is not set:
            send "&6===== &lSISTEMA DE GUERRAS &6====="
            send "&e/clanwar declare <clan> &7- Declarar guerra"
            send "&e/clanwar status &7- Ver estado de guerra"
            send "&e/clanwar score &7- Ver puntuación"
            send "&e/clanwar surrender &7- Rendirse"
            stop
        
        # Tu código de equipo/clan
        set {_team} to player's BetterTeams team
        
        if {_team} is not set:
            send "&4No estás en un clan!"
            stop
        
        if arg-1 is "declare":
            # Verificar cooldown
            if {war.cooldown::%{_team}%} > now:
                set {_remaining} to difference between {war.cooldown::%{_team}%} and now
                send "&4Debes esperar %{_remaining}% antes de declarar otra guerra"
                stop
            
            # Verificar si ya hay guerra
            if {war.active} is true:
                send "&4Ya hay una guerra en curso!"
                stop
            
            if arg-2 is not set:
                send "&6Uso: /clanwar declare <clan>"
                stop
            
            # Verificar clan objetivo
            set {_target} to arg-2
            
            # Verificar jugadores online (simplificado)
            send "&6Declarando guerra a %arg-2%..."
            
            # Iniciar guerra
            set {war.active} to true
            set {war.team1} to {_team}
            set {war.team2} to {_target}
            set {war.score::%{_team}%} to 0
            set {war.score::%{_target}%} to 0
            set {war.startTime} to now
            
            broadcast "&4&l¡GUERRA! &cEl clan %{_team}% ha declarado guerra a %arg-2%!"
            
            # Programar fin de guerra
            wait {@warDuration}
            if {war.active} is true:
                execute console command "/clanwaradmin end"
        
        if arg-1 is "status":
            if {war.active} is false:
                send "&4No hay guerra activa actualmente"
                stop
            send "&6===== &lESTADO DE GUERRA &6====="
            send "&e% {war.team1}% vs % {war.team2}%"
            send "&ePuntuación:"
            send "  &7- %{war.team1}%: &a%{war.score::%{war.team1}%}%"
            send "  &7- %{war.team2}%: &a%{war.score::%{war.team2}%}%"
        
        if arg-1 is "score":
            if {war.active} is false:
                send "&4No hay guerra activa"
                stop
            send "&6===== &lPUNTUACIÓN &6====="
            send "&b%{war.team1}%: &6%{war.score::%{war.team1}%}% puntos"
            send "&b%{war.team2}%: &6%{war.score::%{war.team2}%}% puntos"

# Comando admin
command /clanwaradmin [<text>]:
    permission: clanwar.admin
    trigger:
        if arg-1 is "end":
            if {war.active} is false:
                send "&4No hay guerra activa"
                stop
            
            # Determinar ganador
            set {_score1} to {war.score::%{war.team1}%}
            set {_score2} to {war.score::%{war.team2}%}
            
            if {_score1} > {_score2}:
                set {_winner} to {war.team1}
                set {_loser} to {war.team2}
            else:
                set {_winner} to {war.team2}
                set {_loser} to {war.team1}
            
            broadcast "&2&l¡VICTORIA! &aEl clan %{_winner}% ha ganado la guerra!"
            
            # Dar recompensas - REEMPLAZA CON TU COMANDO DE LLAVE
            execute console command "give @a[team=%{_winner}%] tripwire_hook{display:{Name:'\\\"\\u00a76Llave KOTH\\u00a7r\\\"'}} 1"
            
            # Cooldown
            set {war.cooldown::%{_winner}%} to (now + {@cooldown})
            set {war.cooldown::%{_loser}%} to (now + {@cooldown})
            
            # Resetear guerra
            set {war.active} to false
            set {war.team1} to ""
            set {war.team2} to ""

# Detectar kills durante guerra
on death of player:
    if {war.active} is true:
        if attacker is a player:
            set {_victimTeam} to victim's BetterTeams team
            set {_killerTeam} to attacker's BetterTeams team
            
            if {_victimTeam} is {war.team1} or {_victimTeam} is {war.team2}:
                if {_killerTeam} is {war.team1} or {_killerTeam} is {war.team2}:
                    if {_victimTeam} is not {_killerTeam}:
                        # Es un kill de guerra
                        add 1 to {war.score::%{_killerTeam}%}
                        send "&6&l+1 &6punto de guerra para tu clan!" to attacker
                        
                        # Verificar victoria
                        if {war.score::%{_killerTeam}%} >= {@scoreToWin}:
                            execute console command "/clanwaradmin end"
```

### Paso 3: Recargar Skript
```
/sk reload clanwars
```

---

## Opción B: Usando MyCommand (Más Simple)

Si tienes el plugin **MyCommand**, puedes crear comandos personalizados:

### Paso 1: Instalar MyCommand
Descarga desde: https://www.spigotmc.org/resources/mycommand.22/

### Paso 2: Configurar comandos
Edita `plugins/MyCommand/commands.yml`:

```yaml
clanwar_declare:
  command: /clanwar declare
  type: RUN_COMMAND
  runcmd:
    - '/broadcast &4&l¡GUERRA! &cSe ha declarado guerra entre $arg1 y $arg2!'
    - '/scoreboard objectives add guerra dummy "Guerra"'
    - '/scoreboard objectives setdisplay sidebar guerra'
    # Añade más comandos según necesites
  permission-required: true
  permission-node: clanwar.use

clanwar_status:
  command: /clanwar status
  type: TEXT
  text:
    - '&6===== &lESTADO DE GUERRA &6====='
    - '&eUsa /clanwar declare para iniciar una guerra'
  permission-required: true
  permission-node: clanwar.use
```

---

## Opción C: Comandos Vanilla (Sin Plugins Adicionales)

Puedes crear un sistema básico con scoreboards y command blocks:

### Paso 1: Crear scoreboards
```mcfunction
# Ejecutar en consola o bloque de comandos
/scoreboard objectives add GuerraKills playerKillCount
/scoreboard objectives add Guerra dummy "Guerra de Clanes"
/scoreboard objectives setdisplay sidebar Guerra
```

### Paso 2: Detectar kills
En un command block repetidor:
```
/execute as @a[scores={GuerraKills=1..}] run function clanes:dar_punto
```

### Paso 3: Función para dar puntos
Crear archivo: `world/datapacks/clanes/data/clanes/functions/dar_punto.mcfunction`

```mcfunction
# Dar punto al clan
scoreboard players add @s Guerra 1
scoreboard players set @s GuerraKills 0

# Mensaje
tellraw @s ["",{"text":"+","color":"gold","bold":true},{"text":"1","color":"gold","bold":true},{"text":" punto de guerra!","color":"gold"}]

# Verificar victoria (10 puntos)
execute if score @s Guerra matches 10.. run function clanes:victoria
```

---

## Comparación de Opciones

| Opción | Dificultad | Requiere Plugin | Personalización |
|--------|-----------|-----------------|-----------------|
| **Java Plugin** (primera opción) | Alta | Solo BetterTeams | Máxima |
| **Skript** | Media | Skript + BetterTeams | Alta |
| **MyCommand** | Baja | MyCommand + BetterTeams | Media |
| **Vanilla** | Media-Alta | BetterTeams solamente | Baja |

---

## Recomendación

1. **Si tienes acceso a Java/Maven**: Usa la opción del plugin Java (mejor rendimiento)
2. **Si no sabes Java pero quieres algo robusto**: Usa **Skript** (opción A)
3. **Si quieres algo rápido y simple**: Usa **MyCommand** (opción B)
4. **Si no puedes instalar más plugins**: Usa **comandos Vanilla** (opción C)

---

## Configuración de la Llave KOTH

En cualquiera de las opciones, busca la línea que dice:
```
give %player% tripwire_hook...
```

Y reemplázala con tu comando de llave KOTH:

```bash
# Si usas CrazyCrates:
crazycrate givekey koth %player% 1

# Si usas crates personalizadas:
crate give %player% koth 1

# Si es un item vanilla personalizado:
give %player% tripwire_hook{display:{Name:'"{"text":"Llave KOTH","color":"gold"}'}}

# Si es un item de MythicMobs:
mm give %player% LlaveKOTH 1
```

¿Necesitas ayuda con alguna de estas opciones?
