package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Navegable;
import com.zelaya.gulag.elementos.Imagen;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.gestores.GestorAudio;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class PantallaMenu extends ScreenAdapter {
    private final Navegable navegacion;
    private final GestorAudio audio;
    private final FitViewport viewport = new FitViewport(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA, new OrthographicCamera());
    private final Vector3 ratonPos = new Vector3();

    private Imagen fondo;
    private Texto titulo;
    private Texto opcionJugar;
    private Texto opcionConfig;
    private Texto opcionSalir;

    public PantallaMenu(Navegable navegacion, GestorAudio audio) {
        this.navegacion = navegacion;
        this.audio = audio;
    }

    @Override
    public void show() {
        if (fondo == null) {
            fondo = new Imagen(Recursos.FONDO_MENU);
            fondo.setSize(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA);
            titulo = Texto.centrado(Recursos.FUENTE_MENU, "GULAG", 90, Color.RED, Config.ANCHO_PANTALLA / 2, 625);
            opcionJugar = Texto.centrado(Recursos.FUENTE_MENU, "Jugar", 42, Color.WHITE, Config.ANCHO_PANTALLA / 2, 415);
            opcionConfig = Texto.centrado(Recursos.FUENTE_MENU, "Configuración", 42, Color.WHITE, Config.ANCHO_PANTALLA / 2, 325);
            opcionSalir = Texto.centrado(Recursos.FUENTE_MENU, "Salir", 42, Color.WHITE, Config.ANCHO_PANTALLA / 2, 235);
        }
        audio.reproducirMenu();
    }

    @Override
    public void render(float delta) {
        Render.limpiarPantalla(0.15f, 0.15f, 0.2f);
        Render.batch.setProjectionMatrix(viewport.getCamera().combined);

        viewport.unproject(ratonPos.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        boolean clic = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (seleccionada(opcionJugar) && clic) {
            audio.reproducirClic();
            navegacion.abrirConexion();
            return;
        }
        if (seleccionada(opcionConfig) && clic) {
            audio.reproducirClic();
            navegacion.abrirConfiguracion();
            return;
        }
        if (seleccionada(opcionSalir) && clic) {
            audio.reproducirClic();
            Gdx.app.exit();
            return;
        }

        Render.batch.begin();
        fondo.dibujar();
        titulo.dibujar();
        opcionJugar.dibujar();
        opcionConfig.dibujar();
        opcionSalir.dibujar();
        Render.batch.end();
    }

    private boolean seleccionada(Texto opcion) {
        boolean encima = opcion.contiene(ratonPos.x, ratonPos.y);
        opcion.setColor(encima ? Color.YELLOW : Color.WHITE);
        return encima;
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        if (fondo == null) return;
        fondo.dispose();
        titulo.dispose();
        opcionJugar.dispose();
        opcionConfig.dispose();
        opcionSalir.dispose();
    }
}
