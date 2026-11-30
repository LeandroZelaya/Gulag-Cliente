package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.elementos.Imagen;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.red.EntradaJugador;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class PantallaResultadoRonda extends ScreenAdapter {
    private final Main main;
    private final int resultadoRonda;
    private final int ronda;
    private final int victoriasJugador1;
    private final int victoriasJugador2;
    private final FitViewport viewport = new FitViewport(Config.ANCHO, Config.ALTO, new OrthographicCamera());
    private Imagen fondo;
    private BitmapFont fuenteMarcador;
    private Texto[] textos;
    private Texto continuar;
    private boolean listo;

    public PantallaResultadoRonda(Main main, EstadoPartida estado) {
        this.main = main;
        resultadoRonda = estado.resultadoRonda;
        ronda = estado.ronda;
        victoriasJugador1 = estado.victorias1;
        victoriasJugador2 = estado.victorias2;
    }

    @Override
    public void show() {
        int centro = Config.ANCHO / 2;
        fondo = new Imagen(Recursos.FONDOMENU);
        fondo.setSize(Config.ANCHO, Config.ALTO);
        fondo.setTransparencia(0.15f);

        fuenteMarcador = new BitmapFont();
        fuenteMarcador.getData().setScale(3f);
        continuar = Texto.centrado(Recursos.FUENTEMENU,
            "Presioná ENTER para continuar", 28, Color.WHITE, centro, 178);
        String resultado = resultadoRonda == EstadoPartida.EMPATE ? "EMPATE" : "GANÓ JUGADOR " + resultadoRonda;
        textos = new Texto[] {
            Texto.centrado(Recursos.FUENTEMENU, "RONDA " + ronda, 25, Color.LIGHT_GRAY, centro, 545),
            Texto.centrado(Recursos.FUENTEMENU, resultado, 64, Color.valueOf("C57465"), centro, 460),
            Texto.centrado(fuenteMarcador, victoriasJugador1 + " : " + victoriasJugador2, centro, 330),
            continuar
        };
    }

    @Override
    public void render(float delta) {
        EstadoPartida estado = main.getCliente().getEstadoPartida();
        if (estado != null && estado.ronda > ronda) {
            main.cambiarPantalla(new PantallaJuego(main));
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            main.volverAlMenu();
            return;
        }
        if (!listo && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            listo = true;
            main.getCliente().actualizarEntrada(ronda, EntradaJugador.CONTINUAR, 0f, 0f, false, false);
            continuar.setTexto("Esperando al otro jugador...");
            continuar.setX((int) ((Config.ANCHO - continuar.getAncho()) / 2f));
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
