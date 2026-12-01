# Gulag-Cliente

Gulag-Cliente es el juego de escritorio de Gulag. Dos jugadores se enfrentan en rondas de combate 2D por red local. Gana el primero que consigue tres victorias.

**Autor:** Leandro Zelaya.

Servidor de la partida: [Gulag-Servidor](https://github.com/LeandroZelaya/Gulag-Servidor).

## Requisitos y tecnologías

- JDK 21 para compilar y ejecutar. La entrega se probó con Eclipse Temurin 21.0.11.
- Gradle 9.6.1 mediante el Wrapper incluido.
- LibGDX 1.14.2, LWJGL 3.4.1, mapas de Tiled y comunicación UDP.
- Para compilar, necesitás acceso a las dependencias de Gradle o una caché preparada. Para usar el JAR alcanza con Java 21.

## Abrir y ejecutar en Windows

En IntelliJ IDEA, elegí **File > Open** y abrí esta carpeta como proyecto Gradle en una ventana propia. Usá **JDK 21** como **Project SDK** y **Gradle JVM**, y seleccioná el Wrapper como distribución de Gradle.

Desde PowerShell, en la raíz del proyecto:

```powershell
.\gradlew.bat build
.\gradlew.bat lwjgl3:run
.\gradlew.bat lwjgl3:jar
java -jar .\lwjgl3\build\libs\Gulag-1.0.0.jar
```

Si ya tenés las dependencias en caché, agregá `--offline` a los comandos de Gradle.

## Conectar dos jugadores

1. Abrí Gulag-Servidor y elegí **Iniciar servidor**.
2. Abrí dos instancias de Gulag-Cliente, en una sola computadora o en equipos de la misma red local. Elegí **Jugar** en ambas.
3. La partida empieza cuando se conectan los dos jugadores. Si vence la búsqueda, elegí **Reintentar**.

El cliente busca el servidor automáticamente mediante UDP en el puerto **5000**. Si funciona en una sola PC y falla entre equipos, verificá que estén en la misma red y pedí al administrador que revise el firewall del servidor.

## Controles del cliente

- **WASD** para moverse, **mouse** para apuntar y **clic izquierdo** para atacar.
- **Shift** para correr y **E** para recoger un botiquín o un escudo.
- **Esc** para pausar localmente. **Enter** para confirmar la siguiente ronda.
- Al final de la partida, **Revancha** vuelve a buscar una sala.

## Arquitectura y paquetes

El cliente lee los controles y los envía por UDP. El servidor calcula el movimiento, el combate y el resultado, y devuelve el estado. El cliente dibuja la partida con los datos más recientes que recibe.

El módulo `core` contiene las pantallas y la lógica del proyecto. `Main` cambia las pantallas a través de `Navegable`. El módulo `lwjgl3` abre la ventana con `Lwjgl3Launcher`. La carpeta `assets` contiene los recursos.

- `red`: `Cliente` busca la sala e intercambia mensajes. `EntradaJugador` y `EstadoPartida` reúnen los datos de cada envío.
- `pantallas`: menú, conexión, partida, pausa, configuración y resultados.
- `ui`: `VistaPartida` dibuja el mapa y los personajes, y `HUD` muestra los indicadores.
- `gestores`: controles, audio y preferencias de pantalla.
- `entidades`: `Jugador` dibuja el personaje y sus animaciones.
- `elementos`: mapa de Tiled, imágenes y textos. `utiles`: tamaños, recursos y ayuda para dibujar.
