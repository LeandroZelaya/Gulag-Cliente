package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Navegable;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.gestores.GestorAudio;
import com.zelaya.gulag.red.Cliente;
import com.zelaya.gulag.ui.VistaPartida;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class PantallaPausa extends ScreenAdapter {
    private final Navegable navegacion;
    private final GestorAudio audio;
    private final Cliente cliente;
    private final VistaPartida vista;
    private final FitViewport viewport = new FitViewport(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA, new OrthographicCamera());
    private final Vector3 ratonPos = new Vector3();

    private Texture capaOscura;
    private Texto tituloPausa;
    private Texto aviso;
    private Texto opcionReanudar;
    private Texto opcionConfig;
    private Texto opcionMenu;

    public PantallaPausa(Navegable navegacion, GestorAudio audio, Cliente cliente, VistaPartida vista) {
        this.navegacion = navegacion;
        this.audio = audio;
        this.cliente = cliente;
        this.vista = vista;
    }

    @Override
    public void show() {
        if (tituloPausa == null) {
            Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixel.setColor(0f, 0f, 0f, 0.65f);
            pixel.fill();
            capaOscura = new Texture(pixel);
            pixel.dispose();
            tituloPausa = Texto.centrado(Recursos.FUENTE_MENU, "PAUSA", 80, Color.RED, Config.ANCHO_PANTALLA / 2, 520);
            aviso = Texto.centrado(Recursos.FUENTE_MENU, "La partida online sigue en curso", 26,
                Color.WHITE, Config.ANCHO_PANTALLA / 2, 445);
            opcionReanudar = Texto.centrado(Recursos.FUENTE_MENU, "Reanudar", 45, Color.WHITE, Config.ANCHO_PANTALLA / 2, 350);
            opcionConfig = Texto.centrado(Recursos.FUENTE_MENU, "Configuración", 45, Color.WHITE, Config.ANCHO_PANTALLA / 2, 265);
            opcionMenu = Texto.centrado(Recursos.FUENTE_MENU, "Salir al menú", 45, Color.WHITE, Config.ANCHO_PANTALLA / 2, 180);
        }
    }

    @Override
    public void render(float delta) {
        viewport.unproject(ratonPos.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        boolean clic = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
            || (seleccionada(opcionReanudar) && clic)) {
            navegacion.volver();
            return;
        }
        if (seleccionada(opcionConfig) && clic) {
            audio.reproducirClic();
            navegacion.abrirConfiguracion();
            return;
        }
        if (seleccionada(opcionMenu) && clic) {
            navegacion.volverAlMenu();
            return;
        }

        vista.dibujar(cliente.getEstadoPartida());
        viewport.apply();
        Render.batch.setProjectionMatrix(viewport.getCamera().combined);
        Render.batch.begin();
        Render.batch.draw(capaOscura, 0, 0, Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA);
        tituloPausa.dibujar();
        aviso.dibujar();
        opcionReanudar.dibujar();
        opcionConfig.dibujar();
        opcionMenu.dibujar();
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
        vista.resize(ancho, alto);
    }

    @Override
    public void dispose() {
        if (tituloPausa == null) return;
        capaOscura.dispose();
        tituloPausa.dispose();
        aviso.dispose();
        opcionReanudar.dispose();
        opcionConfig.dispose();
        opcionMenu.dispose();
    }
}
