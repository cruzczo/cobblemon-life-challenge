# Cobblemon Life Challenge 1.0.0
Objetivo: Cobbleverse 1.8.1 (MC 1.21.1, Fabric Loader 0.19.5, Cobblemon 1.8.4).

## Compilar (genera build/libs/cobblemon-life-challenge-1.0.0.jar)
Opcion 1 (sin instalar nada): subir esta carpeta a un repo de GitHub; Actions -> build -> Artifacts.
Opcion 2 (local): JDK 21 + Gradle 8.10+, luego `gradle build`.

## Instalar
Copiar el .jar a la carpeta mods del perfil de Cobbleverse 1.8.1 de CADA jugador (host e invitado).
- Host: necesario (logica y guardado).
- Invitado: necesario (HUD y paquete de sincronizacion; sin el mod no podra entrar).

## Comandos
/vidas | /vidas region [region] | /vidas liga <region>
Admin (op nivel 2): /vidas set|add|remove <jugador> <n>, /vidas region <jugador> <region>, /vidas reset <jugador>

## Limites conocidos
- Cuenta debilitamientos SOLO dentro de batallas Cobblemon (BATTLE_FAINTED).
- La victoria contra el campeon NO se detecta automaticamente: se reclama con /vidas liga.
