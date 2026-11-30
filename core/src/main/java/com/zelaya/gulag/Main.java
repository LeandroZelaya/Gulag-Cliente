package com.zelaya.gulag;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.zelaya.gulag.gestores.GestorAudio;
import com.zelaya.gulag.gestores.GestorConfiguracion;
import com.zelaya.gulag.pantallas.PantallaMenu;
import com.zelaya.gulag.pantallas.PantallaConexion;
import com.zelaya.gulag.pantallas.PantallaFinPartida;
import com.zelaya.gulag.pantallas.PantallaJuego;
import com.zelaya.gulag.pantallas.PantallaResultadoRonda;
import com.zelaya.gulag.red.Cliente;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.red.ProtocoloRed;
import com.zelaya.gulag.ui.VistaPartida;
import com.zelaya.gulag.utiles.Render;

import java.net.SocketException;
import java.util.ArrayDeque;

public class Main extends Game {
    private final ArrayDeque<Screen> pantallasAnteriores = new ArrayDeque<>();
    private GestorConfiguracion configuracion;
    private GestorAudio audio;
    private Cliente cliente;
    private VistaPartida vistaPartida;

    @Override
    public void create() {
        Render.batch = new SpriteBatch();
        configuracion = new GestorConfiguracion(Gdx.app.getPreferences("gulag-configuracion"));
        configuracion.aplicarPantallaGuardada();
        audio = new GestorAudio(configuracion);
        setScreen(new PantallaMenu(this));
    }

    public GestorConfiguracion getConfiguracion() { return configuracion; }
    public GestorAudio getAudio() { return audio; }
    public Cliente getCliente() { return cliente; }

    public VistaPartida getVistaPartida() {
        if (vistaPartida == null) vistaPartida = new VistaPartida();
        return vistaPartida;
    }

    @Override
    public void render() {
        Screen pantalla = getScreen();
        if (cliente != null && !(pantalla instanceof PantallaConexion) && !(pantalla instanceof PantallaFinPartida)) {
            boolean conexionCerrada = cliente.isCerrado();
            EstadoPartida estado = cliente.getEstadoPartida();
            // La pantalla de juego sigue en la pila si se abre la pausa o su configuración.
            boolean jugando = pantalla instanceof PantallaJuego || pantallasAnteriores.peekLast() instanceof PantallaJuego;
            if (conexionCerrada) {
                if (estado != null && estado.termino()) mostrarResultadoRonda(estado);
                else volverAlMenu();
            } else if (jugando && estado != null && estado.rondaFinalizada()) {
                mostrarResultadoRonda(estado);
            }
        }
        super.render();
    }

    private void mostrarResultadoRonda(EstadoPartida estado) {
        if (estado.termino()) {
            cambiarPantalla(new PantallaFinPartida(this, estado.resultadoRonda, estado.ronda,
                estado.victorias1, estado.victorias2));
        } else {
            cambiarPantalla(new PantallaResultadoRonda(this, estado));
        }
    }

    public void conectarCliente() throws SocketException {
        cerrarCliente();
        cliente = new Cliente(ProtocoloRed.PUERTO_PREDETERMINADO);
        cliente.conectar();
    }

    public void cerrarCliente() {
        if (cliente != null) {
            cliente.cerrar();
            cliente = null;
        }
    }

    public void volverAlMenu() {
        cerrarCliente();
        cambiarPantalla(new PantallaMenu(this));
    }

    /** Guarda la pantalla actual para recuperarla con el mismo estado. */
    public void abrirTemporal(Screen pantalla) {
        pantallasAnteriores.push(getScreen());
        setScreen(pantalla);
    }

    public void volver() {
        Screen cerrada = getScreen();
        setScreen(pantallasAnteriores.pop());
        cerrada.dispose();
    }

    public void cambiarPantalla(Screen pantalla) {
        liberarPantallas();
        setScreen(pantalla);
    }

    private void liberarPantallas() {
        Screen actual = getScreen();
        setScreen(null);
        if (actual != null) actual.dispose();
        while (!pantallasAnteriores.isEmpty()) pantallasAnteriores.pop().dispose();
    }

    @Override
    public void dispose() {
        cerrarCliente();
        liberarPantallas();
        if (vistaPartida != null) vistaPartida.dispose();
        if (audio != null) audio.dispose();
        if (Render.batch != null) Render.batch.dispose();
    }
}
