# Vortex Client 0.2.0 (Fabric, Minecraft 1.21.1)

**Estado:** código sin compilar ni probar todavía. La primera compilación es la prueba.

## Compilar
- GitHub: crea un repositorio vacío, sube el CONTENIDO de esta carpeta (incluida `.github`), abre Actions y descarga `vortex-client-jar`.
- Local: JDK 21 y Gradle 8.10, luego `gradle build`. El JAR queda en `build/libs/` (usa el que no termina en `-sources`).

## Instalar
Fabric Loader 0.16+ para 1.21.1; copia Fabric API y el JAR en `.minecraft/mods`.

## Controles
Shift derecho: menú. En el editor: arrastrar, rueda (tamaño), clic derecho (ON/OFF), clic central (color).
La configuración se guarda en `config/vortexclient.json`.

## Implementado
- 6 alertas, 10 sonidos, vista previa y volumen.
- HUD: armadura, mano, segunda mano, efectos, FPS, ping y teclas.
- La alerta de drop cubre la tecla de tirar (no arrastrar fuera del inventario).

- Pantalla de configuración por elemento (ON/OFF, color, fondo, tamaño), CPS, Auto Sprint y Zoom (tecla Z).

## Pendiente
Capas locales, Glow local por nick, menú principal con tu skin, temas y animaciones,
Fullbright, Crosshair.

## No incluido
Kill Aura, Trigger Bot, Anti Knockback, Reach, ESP, Tracers, Hitboxes, FreeCam y Name Tags con armadura:
dan ventaja sobre otros jugadores.
