package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Navegable;
import com.zelaya.gulag.elementos.Imagen;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.gestores.GestorAudio;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class PantallaFinPartida extends ScreenAdapter {
    private final Navegable navegacion;
    private final GestorAudio audio;
    private final int ganador;
    private final int ronda;
    private final int victoriasJugador1;
    private final int victoriasJugador2;
    private final FitViewport viewport = new FitViewport(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA, new OrthographicCamera());
    private final Vector3 posicionRaton = new Vector3();
    private Texto opcionRevancha;
    private Texto opcionMenu;
    private Imagen fondo;
    private BitmapFont fuenteMarcador;
    private Texto[] textos;

    public PantallaFinPartida(Navegable navegacion, GestorAudio audio, int ganador, int ronda,
                             int victoriasJugador1, int victoriasJugador2) {
        this.navegacion = navegacion;
        this.audio = audio;
        this.ganador = ganador;
        this.ronda = ronda;
        this.victoriasJugador1 = victoriasJugador1;
        this.victoriasJugador2 = victoriasJugador2;
    }

    @Override
    public void show() {
        int centro = Config.ANCHO_PANTALLA / 2;
        fondo = new Imagen(Recursos.FONDO_MENU);
        fondo.setSize(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA);
        fondo.setTransparencia(0.15f);

        fuenteMarcador = new BitmapFont();
        fuenteMarcador.getData().setScale(3f);
        opcionRevancha = Texto.centrado(Recursos.FUENTE_MENU, "Revancha", 36, Color.WHITE, centro, 210);
        opcionMenu = Texto.centrado(Recursos.FUENTE_MENU, "Volver al menú", 36, Color.WHITE, centro, 143);
        textos = new Texto[] {
            Texto.centrado(Recursos.FUENTE_MENU, "FINAL / " + ronda + " RONDAS", 25, Color.LIGHT_GRAY, centro, 545),
            Texto.centrado(Recursos.FUENTE_MENU, "GANÓ JUGADOR " + ganador, 64, Color.valueOf("C57465"), centro, 460),
            Texto.centrado(fuenteMarcador, victoriasJugador1 + " : " + victoriasJugador2, centro, 330),
            opcionRevancha,
            opcionMenu
        };
    }

    @Override
    public void render(float delta) {
        viewport.unproject(posicionRaton.set(Gdx.input.getX(), Gdx.input.getY(), 0f));
        boolean clic = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (seleccionada(opcionMenu) && clic) {
            audio.reproducirClic();
            navegacion.volverAlMenu();
            return;
        }
        if (seleccionada(opcionRevancha) && clic) {
            audio.reproducirClic();
            navegacion.volverAlMenu();
            navegacion.abrirConexion();
            return;
        }

        Render.limpiarPantalla(0.055f, 0.06f, 0.065f);
        Render.batch.setProjectionMatrix(viewport.getCamera().combined);
        Render.batch.begin();
        fondo.dibujar();
        for (Texto texto : textos) texto.dibujar();
        Render.batch.end();
    }

    private boolean seleccionada(Texto opcion) {
        boolean encima = opcion.contiene(posicionRaton.x, posicionRaton.y);
        opcion.setColor(encima ? Color.YELLOW : Color.WHITE);
        return encima;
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
