package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Navegable;
import com.zelaya.gulag.elementos.Imagen;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.red.Cliente;
import com.zelaya.gulag.red.EntradaJugador;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class PantallaResultadoRonda extends ScreenAdapter {
    private final Navegable navegacion;
    private final Cliente cliente;
    private final int resultadoRonda;
    private final int ronda;
    private final int victoriasJugador1;
    private final int victoriasJugador2;
    private final FitViewport viewport = new FitViewport(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA, new OrthographicCamera());
    private Imagen fondo;
    private BitmapFont fuenteMarcador;
    private Texto[] textos;
    private Texto continuar;
    private boolean listo;

    public PantallaResultadoRonda(Navegable navegacion, Cliente cliente, EstadoPartida estado) {
        this.navegacion = navegacion;
        this.cliente = cliente;
        resultadoRonda = estado.resultadoRonda;
        ronda = estado.ronda;
        victoriasJugador1 = estado.victorias1;
        victoriasJugador2 = estado.victorias2;
    }

    @Override
    public void show() {
        int centro = Config.ANCHO_PANTALLA / 2;
        fondo = new Imagen(Recursos.FONDO_MENU);
        fondo.setSize(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA);
        fondo.setTransparencia(0.15f);

        fuenteMarcador = new BitmapFont();
        fuenteMarcador.getData().setScale(3f);
        continuar = Texto.centrado(Recursos.FUENTE_MENU,
            "Presioná ENTER para continuar", 28, Color.WHITE, centro, 178);
        String resultado = resultadoRonda == EstadoPartida.EMPATE ? "EMPATE" : "GANÓ JUGADOR " + resultadoRonda;
        textos = new Texto[] {
            Texto.centrado(Recursos.FUENTE_MENU, "RONDA " + ronda, 25, Color.LIGHT_GRAY, centro, 545),
            Texto.centrado(Recursos.FUENTE_MENU, resultado, 64, Color.valueOf("C57465"), centro, 460),
            Texto.centrado(fuenteMarcador, victoriasJugador1 + " : " + victoriasJugador2, centro, 330),
            continuar
        };
    }

    @Override
    public void render(float delta) {
        EstadoPartida estado = cliente.getEstadoPartida();
        if (estado != null && estado.ronda > ronda) {
            navegacion.mostrarJuego();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            navegacion.volverAlMenu();
            return;
        }
        if (!listo && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            listo = true;
            cliente.actualizarEntrada(ronda, EntradaJugador.CONTINUAR, 0f, 0f, false, false);
            continuar.setTexto("Esperando al otro jugador...");
            continuar.setX((int) ((Config.ANCHO_PANTALLA - continuar.getAncho()) / 2f));
        }

        Render.limpiarPantalla(0.055f, 0.06f, 0.065f);
        Render.batch.setProjectionMatrix(viewport.getCamera().combined);
        Render.batch.begin();
        fondo.dibujar();
        for (Texto texto : textos) texto.dibujar();
        Render.batch.end();
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        if (textos == null) return;
        for (Texto texto : textos) texto.dispose();
        fuenteMarcador.dispose();
        fondo.dispose();
    }
}
