package com.zelaya.gulag.red;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.PortUnreachableException;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;

public class Cliente {
    private final String direccion;
    private final int puerto;
    private final DatagramSocket socket;
    private final Thread hilo;
    private volatile int identificador;
    private volatile int cantidadJugadores;
    private boolean inicioRecibido;
    private long revisionSala;
    private volatile boolean partidaEncontrada;
    private volatile boolean huboDosJugadores;
    private volatile String estadoFinal;
    private volatile EntradaJugador entrada = EntradaJugador.NEUTRA;
    private volatile EstadoPartida estadoPartida;

    public Cliente(int puerto) throws SocketException {
        this(null, puerto);
    }

    public Cliente(String direccion, int puerto) throws SocketException {
        this.direccion = direccion;
        this.puerto = puerto;
        socket = new DatagramSocket();
        hilo = new Thread(new Runnable() {
            @Override
            public void run() {
                recibirMensajes();
            }
        }, "cliente-gulag");
    }

    public void conectar() {
        hilo.start();
    }

    private void recibirMensajes() {
        byte[] datos = new byte[ProtocoloRed.TAMANO_PAQUETE];
        DatagramPacket paquete = new DatagramPacket(datos, datos.length);
        long proximoIntento = 0;
        long ultimaRespuesta = 0;
        long proximaEntrada = 0;
        long secuenciaEntrada = 0;
        try {
            socket.setSoTimeout(ProtocoloRed.ESPERA_RECEPCION_MS);
            SocketAddress servidor = direccion == null ? buscarServidor(paquete)
                : new InetSocketAddress(convertirIp(), puerto);
            if (servidor == null) {
                if (!socket.isClosed()) estadoFinal = "No se encontraron partidas.";
                return;
            }
            partidaEncontrada = direccion == null;
            // En UDP esto fija el origen que acepta el socket después de la búsqueda.
            socket.connect(servidor);
            long limiteConexion = System.currentTimeMillis() + ProtocoloRed.TIEMPO_LIMITE_MS;

            while (!socket.isClosed()) {
                long ahora = System.currentTimeMillis();
                if (identificador == 0 && ahora >= limiteConexion) {
                    estadoFinal = "Conexión perdida.";
                    return;
                }
                if (identificador != 0 && ahora - ultimaRespuesta >= ProtocoloRed.TIEMPO_LIMITE_MS) {
                    estadoFinal = "Conexión perdida.";
                    return;
                }
                try {
                    if (identificador == 0 && ahora >= proximoIntento) {
                        proximoIntento = ahora + ProtocoloRed.INTERVALO_MS;
                        enviar(ProtocoloRed.CONEXION);
                    }
                    if (inicioRecibido && ahora >= proximaEntrada) {
                        enviar(entrada.mensaje(revisionSala, ++secuenciaEntrada));
                        proximaEntrada = ahora + ProtocoloRed.INTERVALO_ENTRADAS_MS;
                    }
                    String mensaje = ProtocoloRed.recibir(socket, paquete);
                    if (ProtocoloRed.SERVIDOR_LLENO.equals(mensaje) && identificador == 0) {
                        estadoFinal = "Servidor lleno.";
                        return;
                    }
                    if (ProtocoloRed.DESCONEXION.equals(mensaje)) {
                        estadoFinal = "Conexión perdida.";
                        return;
                    }
                    if (procesar(mensaje)) ultimaRespuesta = System.currentTimeMillis();
                } catch (SocketTimeoutException | PortUnreachableException sinRespuesta) {
                    // El siguiente intento o la revisión de actividad se hacen en el mismo hilo.
                }
            }
        } catch (IllegalArgumentException fallo) {
            estadoFinal = "Error: ingresá una dirección IPv4 válida.";
        } catch (IOException fallo) {
            if (!socket.isClosed()) estadoFinal = "Conexión perdida.";
        } finally {
            socket.close();
        }
    }

    private SocketAddress buscarServidor(DatagramPacket paquete) throws IOException {
        socket.setBroadcast(true);
        InetSocketAddress broadcast = new InetSocketAddress("255.255.255.255", puerto);
        InetSocketAddress local = new InetSocketAddress("127.0.0.1", puerto);
        long limite = System.currentTimeMillis() + ProtocoloRed.TIEMPO_LIMITE_MS;
        long proximoIntento = 0;
        while (!socket.isClosed() && System.currentTimeMillis() < limite) {
            long ahora = System.currentTimeMillis();
            if (ahora >= proximoIntento) {
                try {
                    ProtocoloRed.enviar(socket, broadcast, ProtocoloRed.BUSCAR_PARTIDA);
                } catch (IOException fallo) {
                    // El broadcast puede no estar disponible. Se conserva la prueba local.
                }
                ProtocoloRed.enviar(socket, local, ProtocoloRed.BUSCAR_PARTIDA);
                proximoIntento = ahora + ProtocoloRed.INTERVALO_MS;
            }
            try {
                String mensaje = ProtocoloRed.recibir(socket, paquete);
                if (ProtocoloRed.PARTIDA_ENCONTRADA.equals(mensaje) && paquete.getPort() == puerto) {
                    return paquete.getSocketAddress();
                }
            } catch (SocketTimeoutException | PortUnreachableException sinRespuesta) {
                // Reintentar la búsqueda hasta alcanzar el límite.
            }
        }
        return null;
    }

    private synchronized boolean procesar(String mensaje) throws IOException {
        String prefijo = ProtocoloRed.IDENTIFICADOR + ";";
        if (mensaje.equals(prefijo + "1") || mensaje.equals(prefijo + "2")) {
            if (identificador == 0) {
                cantidadJugadores = 1;
                identificador = Integer.parseInt(mensaje.substring(prefijo.length()));
            }
            return true;
        }
        if (identificador == 0) return false;
        if (mensaje.startsWith(ProtocoloRed.CIERRE + ";")) {
            if (recibirEstado(mensaje.substring(ProtocoloRed.CIERRE.length() + 1))) {
                estadoFinal = "Conexión finalizada.";
                socket.close();
                return true;
            }
            return false;
        }
        if (mensaje.startsWith(ProtocoloRed.ESTADO + ";")) return recibirEstado(mensaje);
        if (ProtocoloRed.PING.equals(mensaje)) {
            enviar(ProtocoloRed.PONG);
            return true;
        }
        String inicio = ProtocoloRed.INICIO + ";";
        if (cantidadJugadores == 2 && mensaje.equals(inicio + revisionSala)) {
            enviar(ProtocoloRed.CONFIRMACION_INICIO + ";" + revisionSala);
            inicioRecibido = true;
            return true;
        }
        String jugadores = ProtocoloRed.JUGADORES + ";";
        if (mensaje.startsWith(jugadores + "1;")) return actualizarSala(mensaje, jugadores.length(), 1);
        if (mensaje.startsWith(jugadores + "2;")) return actualizarSala(mensaje, jugadores.length(), 2);
        return false;
    }

    private boolean actualizarSala(String mensaje, int longitudPrefijo, int cantidad) {
        long revision;
        try {
            revision = Long.parseLong(mensaje.substring(longitudPrefijo + 2));
        } catch (NumberFormatException invalida) {
            return false;
        }
        if (revision < revisionSala) return false;
        if (revision > revisionSala) {
            inicioRecibido = false;
            estadoPartida = null;
        }
        revisionSala = revision;
        cantidadJugadores = cantidad;
        if (cantidad == 2) huboDosJugadores = true;
        return true;
    }

    private boolean recibirEstado(String mensaje) {
        EstadoPartida recibido = EstadoPartida.leer(mensaje);
        if (!inicioRecibido || recibido == null || recibido.revision != revisionSala) return false;
        if (estadoPartida == null || recibido.secuencia > estadoPartida.secuencia) estadoPartida = recibido;
        return true;
    }

    public EstadoPartida getEstadoPartida() {
        return estadoPartida;
    }

    public void actualizarEntrada(int ronda, int acciones, float objetivoX, float objetivoY, boolean recoger, boolean atacar) {
        int recogidas = entrada.ronda == ronda ? entrada.recogidas : 0;
        if (recoger) recogidas++;
        int ataques = entrada.ronda == ronda ? entrada.ataques : 0;
        if (atacar) ataques++;
        entrada = new EntradaJugador(ronda, acciones, recogidas, ataques, objetivoX, objetivoY);
    }

    public void neutralizarEntrada() {
        EntradaJugador anterior = entrada;
        actualizarEntrada(anterior.ronda, 0, anterior.objetivoX, anterior.objetivoY, false, false);
    }

    private InetAddress convertirIp() throws IOException {
        String[] partes = direccion.split("[.]", -1);
        if (partes.length != 4) throw new IllegalArgumentException();
        byte[] ip = new byte[4];
        for (int i = 0; i < partes.length; i++) {
            int valor = Integer.parseInt(partes[i]);
            if (valor < 0 || valor > 255) throw new IllegalArgumentException();
            ip[i] = (byte) valor;
        }
        return InetAddress.getByAddress(ip);
    }

    private synchronized void enviar(String mensaje) throws IOException {
        ProtocoloRed.enviar(socket, socket.getRemoteSocketAddress(), mensaje);
    }

    public int getIdentificador() {
        return identificador;
    }

    public int getCantidadJugadores() {
        return estadoFinal == null ? cantidadJugadores : 0;
    }

    public boolean isCerrado() {
        return socket.isClosed();
    }

    public boolean isPartidaEncontrada() {
        return partidaEncontrada;
    }

    public synchronized boolean puedeComenzarPartida() {
        return inicioRecibido && cantidadJugadores == 2 && estadoFinal == null && !socket.isClosed();
    }

    public String getEstado() {
        String finalizacion = estadoFinal;
        if (finalizacion != null) return finalizacion;
        if (identificador == 0) {
            return direccion == null && !partidaEncontrada ? "Buscando partida..." : "Conectando...";
        }
        if (puedeComenzarPartida()) return "La partida está lista.";
        if (huboDosJugadores && cantidadJugadores == 1) return "El otro jugador se desconectó. Esperando...";
        return "Esperando al segundo jugador...";
    }

    public synchronized void cerrar() {
        if (socket.isClosed()) return;
        estadoFinal = "Conexión cancelada.";
        try {
            if (socket.isConnected()) enviar(ProtocoloRed.DESCONEXION);
        } catch (IOException error) {
            // Si se pierde el aviso, el servidor libera el lugar por falta de respuesta.
        } finally {
            socket.close();
        }
    }
}
