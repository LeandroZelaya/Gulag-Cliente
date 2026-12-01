package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.math.Vector3;
import com.zelaya.gulag.Navegable;
import com.zelaya.gulag.gestores.GestorAudio;
import com.zelaya.gulag.gestores.GestorEntradas;
import com.zelaya.gulag.red.Cliente;
import com.zelaya.gulag.red.EntradaJugador;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.ui.VistaPartida;

/** Envía los controles al servidor y muestra la partida. */
public class PantallaJuego extends ScreenAdapter {
    private final Navegable navegacion;
    private final GestorAudio audio;
    private final Cliente cliente;
    private final VistaPartida vista;
    private final GestorEntradas entradas = new GestorEntradas();
    private final Vector3 raton = new Vector3();

    public PantallaJuego(Navegable navegacion, GestorAudio audio, Cliente cliente, VistaPartida vista) {
        this.navegacion = navegacion;
        this.audio = audio;
        this.cliente = cliente;
        this.vista = vista;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(entradas);
        audio.reproducirJuego();
    }

    @Override
    public void render(float delta) {
        EstadoPartida estado = cliente.getEstadoPartida();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            navegacion.abrirPausa();
            return;
        }

        if (estado != null) {
            vista.convertirRaton(raton.set(Gdx.input.getX(), Gdx.input.getY(), 0f));
            int acciones = EntradaJugador.APUNTAR;
            if (entradas.isIzquierda()) acciones |= EntradaJugador.IZQUIERDA;
            if (entradas.isDerecha()) acciones |= EntradaJugador.DERECHA;
            if (entradas.isArriba()) acciones |= EntradaJugador.ARRIBA;
            if (entradas.isAbajo()) acciones |= EntradaJugador.ABAJO;
            if (entradas.correrPresionado()) acciones |= EntradaJugador.CORRER;
            cliente.actualizarEntrada(estado.ronda, acciones, raton.x, raton.y, entradas.consumirRecogida(), entradas.consumirAtaque());
        }
        vista.dibujar(estado);
    }

    @Override
    public void resize(int ancho, int alto) {
        vista.resize(ancho, alto);
    }

    @Override
    public void pause() {
        entradas.limpiar();
        // La pausa solo detiene los controles de este jugador.
        cliente.neutralizarEntrada();
    }

    @Override
    public void resume() {
        audio.reproducirJuego();
    }

    @Override
    public void hide() {
        pause();
        Gdx.input.setInputProcessor(null);
        audio.pausarMusica();
    }
}
