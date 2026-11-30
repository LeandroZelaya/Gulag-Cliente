package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.elementos.Imagen;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class PantallaMenu extends ScreenAdapter {
    private final Main main;
    private final FitViewport viewport = new FitViewport(Config.ANCHO, Config.ALTO, new OrthographicCamera());
    private final Vector3 ratonPos = new Vector3();

    private Imagen fondo;
    private Texto titulo;
    private Texto opcionJugar;
    private Texto opcionConfig;
    private Texto opcionSalir;

    public PantallaMenu(Main main) {
        this.main = main;
    }

    @Override
    public void show() {
        if (fondo == null) {
            fondo = new Imagen(Recursos.FONDOMENU);
            fondo.setSize(Config.ANCHO, Config.ALTO);
            titulo = Texto.centrado(Recursos.FUENTEMENU, "GULAG", 90, Color.RED, Config.ANCHO / 2, 625);
            opcionJugar = Texto.centrado(Recursos.FUENTEMENU, "Jugar", 42, Color.WHITE, Config.ANCHO / 2, 415);
            opcionConfig = Texto.centrado(Recursos.FUENTEMENU, "Configuración", 42, Color.WHITE, Config.ANCHO / 2, 325);
            opcionSalir = Texto.centrado(Recursos.FUENTEMENU, "Salir", 42, Color.WHITE, Config.ANCHO / 2, 235);
        }
        main.getAudio().reproducirMenu();
    }

    @Override
    public void render(float delta) {
        Render.limpiarPantalla(0.15f, 0.15f, 0.2f);
        Render.batch.setProjectionMatrix(viewport.getCamera().combined);

        viewport.unproject(ratonPos.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        boolean clic = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (seleccionada(opcionJugar) && clic) {
            main.getAudio().reproducirClic();
            main.abrirTemporal(new PantallaConexion(main));
            return;
        }
        if (seleccionada(opcionConfig) && clic) {
            main.getAudio().reproducirClic();
            main.abrirTemporal(new PantallaConfig(main));
            return;
        }
        if (seleccionada(opcionSalir) && clic) {
            main.getAudio().reproducirClic();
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
