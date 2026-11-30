# Gulag-Cliente

## Integrante

- Leandro Zelaya

## Descripción del Proyecto

Gulag es un videojuego de acción y combate 2D con perspectiva top-down inspirado en el estilo de juego de Hotline Miami. Dos jugadores disputan rondas en red. Gana quien suma tres victorias.

## Tecnologías Utilizadas

- Java 21 LTS
- LibGDX 1.14.2
- LWJGL3 (plataforma de escritorio)
- Gradle
- UDP para toda la comunicación en red

## Estado Actual

- **Movimiento y colisiones.** El cliente envía teclas y apuntado. Gulag-Servidor resuelve el movimiento por ejes, con los rectángulos de la capa `colisiones` de Tiled y las hitboxes de los personajes. El cliente dibuja las posiciones, la orientación y las animaciones recibidas.
- **HUD y rondas.** El servidor calcula la vida, la resistencia, la recogida de botiquines y escudos, las victorias y el ganador. Después de cada ronda ambos jugadores deben confirmar con **Enter**. El servidor reinicia las vidas, las posiciones, la resistencia y los escudos, y conserva el marcador.
- **Sala UDP.** **Jugar** busca un servidor automáticamente y abre el mapa cuando conecta el segundo jugador. Cada cliente controla el personaje de su ID.

## Probar una partida en red

1. Abrí Gulag-Servidor y pulsá **Iniciar servidor**.
2. Abrí dos instancias de Gulag-Cliente en la misma computadora o en la misma red local. Elegí **Jugar** en ambas. Si vence la búsqueda, pulsá **Reintentar** o **Enter**.
3. Al confirmarse los dos jugadores, las tres ventanas muestran el mapa. Cada cliente controla un personaje distinto según su ID. El servidor muestra la partida como observador.
4. En el mapa, **Esc** abre la pausa de ese cliente. El servidor y el otro jugador siguen jugando. Para abandonar, elegí **Salir al menú**. En la sala, **Cancelar** o **Esc** cierra la conexión. Si un jugador se desconecta durante la partida, el otro vuelve al menú y el servidor queda disponible.
5. Al terminar, **Revancha** vuelve a buscar una partida. Ambos jugadores pueden volver a conectarse al servidor que ya está abierto.

La sala usa el puerto UDP `5000`. El cliente busca por broadcast y por localhost, confirma su ID con `PONG` y valida la revisión de `INICIO`. Durante la partida, reenvía las entradas cada 33 ms y aplica los estados del servidor según su número de secuencia. `PING` y `PONG` permiten detectar desconexiones.

## Configuración

Abrí **Configuración** desde el menú principal o desde la pausa. **Volver** regresa a la pantalla anterior. Si entraste desde la pausa, podés reanudar la misma partida.

- **Pantalla.** En modo ventana, usá los botones anterior y siguiente para recorrer 800 × 600, 1280 × 720, 1366 × 768 y 1920 × 1080, según cuáles entren en el monitor. La pantalla completa usa el modo actual del monitor y oculta el selector. Al volver a ventana se recupera la última resolución elegida si entra. El espacio virtual sigue siendo de 1280 × 720.
- **Audio.** Hacé clic en la barra y arrastrá el mouse para ajustar el volumen de 0% a 100%. La música cambia al instante y los nuevos efectos usan ese volumen. En 0% también se detienen los efectos que estén sonando.
- **Controles.** Usá WASD para moverte, el mouse para apuntar, el clic izquierdo para atacar, Shift para correr, E para recoger botiquines y escudos y Escape para pausar.

La resolución y el modo de pantalla se guardan al aplicarlos. El volumen cambia mientras movés el deslizador y se guarda al salir de Configuración. LibGDX recupera estos valores al iniciar el juego desde las preferencias locales `gulag-configuracion`.

## Wiki del Proyecto

La documentación completa puede consultarse en la Wiki del repositorio:

https://github.com/LeandroZelaya/Gulag/wiki

## Cómo compilar y ejecutar

### Requisitos

- JDK 21

En IntelliJ, abrí la carpeta Gulag-Cliente como proyecto Gradle y seleccioná JDK 21 como JVM de Gradle. También podés ejecutar el wrapper desde esa carpeta.

### Ejecutar en Windows

```bash
gradlew.bat lwjgl3:run
```

### Ejecutar en Linux/macOS

```bash
./gradlew lwjgl3:run
```
## Video de Demostración

Podés ver el funcionamiento del prototipo en el siguiente enlace:

- [Ver Video de Demostración (Drive)](https://drive.google.com/file/d/1n4fdg5RR-ZC4Kg_2TeZgSqFQRGVeo_h6/view?usp=sharing)
