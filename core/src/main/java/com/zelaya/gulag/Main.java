package com.zelaya.gulag;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.zelaya.gulag.gestores.GestorAudio;
import com.zelaya.gulag.gestores.GestorConfiguracion;
import com.zelaya.gulag.pantallas.PantallaConexion;
import com.zelaya.gulag.pantallas.PantallaConfig;
import com.zelaya.gulag.pantallas.PantallaFinPartida;
import com.zelaya.gulag.pantallas.PantallaJuego;
import com.zelaya.gulag.pantallas.PantallaMenu;
import com.zelaya.gulag.pantallas.PantallaPausa;
import com.zelaya.gulag.pantallas.PantallaResultadoRonda;
import com.zelaya.gulag.red.Cliente;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.red.ProtocoloRed;
import com.zelaya.gulag.ui.VistaPartida;
import com.zelaya.gulag.utiles.Render;

import java.net.SocketException;
import java.util.ArrayDeque;

/** Abre las pantallas y administra los recursos que usan. */
public class Main extends Game implements Navegable {
    private final ArrayDeque<Screen> pantallasAnteriores = new ArrayDeque<>();
    private GestorConfiguracion configuracion;
    private GestorAudio audio;
    private Cliente cliente;
    private VistaPartida vistaPartida;
    private boolean renderizando;

    @Override
    public void create() {
        Render.batch = new SpriteBatch();
        configuracion = new GestorConfiguracion(Gdx.app.getPreferences("gulag-configuracion"));
        configuracion.aplicarPantallaGuardada();
        audio = new GestorAudio(configuracion);
        setScreen(new PantallaMenu(this, audio));
    }

    @Override
    public void render() {
        // Al cambiar la resolución, LibGDX puede volver a llamar a render antes de terminar.
        if (renderizando) return;
        renderizando = true;
        try {
            actualizarNavegacionPartida();
            super.render();
        } finally {
            renderizando = false;
        }
    }

    private void actualizarNavegacionPartida() {
        Screen pantalla = getScreen();
        if (cliente != null && !(pantalla instanceof PantallaConexion) && !(pantalla instanceof PantallaFinPartida)) {
            boolean conexionCerrada = cliente.isCerrado();
            EstadoPartida estado = cliente.getEstadoPartida();
            // Se guarda la pantalla de juego al abrir la pausa o la configuración.
            boolean jugando = pantalla instanceof PantallaJuego || pantallasAnteriores.peekLast() instanceof PantallaJuego;
            if (conexionCerrada) {
                if (estado != null && estado.termino()) mostrarResultadoRonda(estado);
                else volverAlMenu();
            } else if (jugando && estado != null && estado.rondaFinalizada()) {
                mostrarResultadoRonda(estado);
            }
        }
    }

    private void mostrarResultadoRonda(EstadoPartida estado) {
        if (estado.termino()) {
            cambiarPantalla(new PantallaFinPartida(this, audio, estado.resultadoRonda, estado.ronda,
                estado.victorias1, estado.victorias2));
        } else {
            cambiarPantalla(new PantallaResultadoRonda(this, cliente, estado));
        }
    }

    @Override
    public void abrirConexion() {
        cerrarCliente();
        String error = null;
        try {
            cliente = new Cliente(ProtocoloRed.PUERTO_PREDETERMINADO);
            cliente.conectar();
        } catch (SocketException fallo) {
            error = "Error: no se pudo abrir la conexión UDP.";
        }

        PantallaConexion conexion = new PantallaConexion(this, audio, cliente, error);
        Screen anterior = getScreen();
        if (anterior instanceof PantallaConexion) {
            // Al reintentar, se reemplaza la pantalla de conexión anterior.
            setScreen(conexion);
            anterior.dispose();
        } else {
            abrirTemporal(conexion);
        }
    }

    @Override
    public void abrirConfiguracion() {
        abrirTemporal(new PantallaConfig(this, audio, configuracion));
    }

    @Override
    public void abrirPausa() {
        abrirTemporal(new PantallaPausa(this, audio, cliente, vistaPartida));
    }

    @Override
    public void mostrarJuego() {
        if (vistaPartida == null) vistaPartida = new VistaPartida();
        cambiarPantalla(new PantallaJuego(this, audio, cliente, vistaPartida));
    }

    private void cerrarCliente() {
        if (cliente != null) {
            cliente.cerrar();
            cliente = null;
        }
    }

    @Override
    public void volverAlMenu() {
        cerrarCliente();
        cambiarPantalla(new PantallaMenu(this, audio));
        liberarVistaPartida();
    }

    /** Guarda la pantalla actual para volver a ella. */
    private void abrirTemporal(Screen pantalla) {
        pantallasAnteriores.push(getScreen());
        setScreen(pantalla);
    }

    @Override
    public void volver() {
        Screen cerrada = getScreen();
        if (cerrada instanceof PantallaConexion) cerrarCliente();
        setScreen(pantallasAnteriores.pop());
        cerrada.dispose();
    }

    // Al salir de la partida o pasar de ronda se cierran también las pantallas guardadas.
    private void cambiarPantalla(Screen pantalla) {
        liberarPantallas();
        setScreen(pantalla);
    }

    private void liberarPantallas() {
        Screen actual = getScreen();
        setScreen(null);
        if (actual != null) actual.dispose();
        while (!pantallasAnteriores.isEmpty()) pantallasAnteriores.pop().dispose();
    }

    private void liberarVistaPartida() {
        if (vistaPartida != null) {
            vistaPartida.dispose();
            vistaPartida = null;
        }
    }

    @Override
    public void dispose() {
        cerrarCliente();
        liberarPantallas();
        liberarVistaPartida();
        if (audio != null) audio.dispose();
        if (Render.batch != null) Render.batch.dispose();
    }
}
