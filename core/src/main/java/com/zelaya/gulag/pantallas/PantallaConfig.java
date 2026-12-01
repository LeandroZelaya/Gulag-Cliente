package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Navegable;
import com.zelaya.gulag.elementos.Imagen;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.gestores.GestorAudio;
import com.zelaya.gulag.gestores.GestorConfiguracion;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class PantallaConfig extends ScreenAdapter {
    private final Navegable navegacion;
    private final GestorAudio audio;
    private final GestorConfiguracion configuracion;
    private final OrthographicCamera camara = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA, camara);
    private final Vector3 raton = new Vector3();
    private final Rectangle barraVolumen = new Rectangle(130, 283, 350, 24);

    private Imagen fondo;
    private BitmapFont fuente;
    private ShapeRenderer formas;
    private Texto titulo, anterior, siguiente, etiquetaResolucion, resolucion, modo, porcentaje, mensaje, volver;
    private Texto[] etiquetas;
    private boolean arrastrandoVolumen;
    private boolean cambiandoPantalla;

    public PantallaConfig(Navegable navegacion, GestorAudio audio, GestorConfiguracion configuracion) {
        this.navegacion = navegacion;
        this.audio = audio;
        this.configuracion = configuracion;
    }

    @Override
    public void show() {
        fondo = new Imagen(Recursos.FONDO_MENU);
        fondo.setSize(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA);
        fondo.setTransparencia(0.12f);
        formas = new ShapeRenderer();
        fuente = new BitmapFont();
        fuente.getData().setScale(1.5f);
        fuente.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);

        titulo = Texto.centrado(Recursos.FUENTE_MENU, "CONFIGURACIÓN", 52, Color.RED, Config.ANCHO_PANTALLA / 2, 625);
        etiquetaResolucion = texto("Resolución", 130, 473);
        anterior = texto("<", 410, 473);
        resolucion = texto("", 455, 473);
        siguiente = texto(">", 600, 473);
        modo = texto("", 410, 420);
        mensaje = texto("", 130, 370);
        porcentaje = texto(configuracion.getVolumenGeneral() + "%", 505, 304);
        volver = texto("Volver", 605, 130);
        etiquetas = new Texto[] {
            texto("Modo de pantalla", 130, 420),
            texto("Volumen general", 130, 340),
            texto("CONTROLES", 735, 525),
            texto("WASD: movimiento", 735, 473),
            texto("Shift: correr", 735, 431),
            texto("Mouse: apuntar", 735, 389),
            texto("Clic izquierdo: atacar", 735, 347),
            texto("E: recoger botiquines y escudos", 735, 305),
            texto("Escape: pausa", 735, 263)
        };
        etiquetas[2].setColor(Color.RED);
    }

    private Texto texto(String contenido, int x, int y) {
        Texto texto = new Texto(fuente);
        texto.setTexto(contenido);
        texto.setPosition(x, y);
        return texto;
    }

    @Override
    public void render(float delta) {
        viewport.unproject(raton.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        // LibGDX puede volver a dibujar antes de terminar de cambiar el modo de pantalla.
        if (!cambiandoPantalla && procesarClics()) return;

        Render.limpiarPantalla(0.1f, 0.1f, 0.15f);
        Render.batch.setProjectionMatrix(camara.combined);
        Render.batch.begin();
        fondo.dibujar();
        titulo.dibujar();
        for (Texto etiqueta : etiquetas) etiqueta.dibujar();
        if (!Gdx.graphics.isFullscreen()) {
            etiquetaResolucion.dibujar();
            anterior.dibujar();
            resolucion.dibujar();
            siguiente.dibujar();
        }
        modo.dibujar();
        porcentaje.dibujar();
        mensaje.dibujar();
        volver.dibujar();
        Render.batch.end();

        dibujarBarra();
    }

    private boolean procesarClics() {
        boolean clic = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (seleccionada(volver) && clic) {
            navegacion.volver();
            return true;
        }

        boolean completa = Gdx.graphics.isFullscreen();
        if (seleccionada(modo) && clic) {
            cambiarPantalla(0);
        } else if (!completa) {
            if (seleccionada(anterior) && clic) cambiarPantalla(-1);
            else if (seleccionada(siguiente) && clic) cambiarPantalla(1);
        }

        if (clic) arrastrandoVolumen = barraVolumen.contains(raton.x, raton.y);
        if (!Gdx.input.isButtonPressed(Input.Buttons.LEFT)) arrastrandoVolumen = false;
        if (arrastrandoVolumen) actualizarVolumen();
        return false;
    }

    private boolean seleccionada(Texto opcion) {
        boolean encima = opcion.contiene(raton.x, raton.y);
        opcion.setColor(encima ? Color.YELLOW : Color.WHITE);
        return encima;
    }

    private void cambiarPantalla(int paso) {
        cambiandoPantalla = true;
        boolean aplicado;
        if (paso == 0) aplicado = configuracion.aplicarModo(!Gdx.graphics.isFullscreen());
        else aplicado = configuracion.cambiarResolucion(paso);
        cambiandoPantalla = false;
        mensaje.setTexto(aplicado ? "" : "No se pudo cambiar la pantalla");
        actualizarModo();
        audio.reproducirClic();
    }

    private void actualizarModo() {
        resolucion.setTexto(Gdx.graphics.getWidth() + " x " + Gdx.graphics.getHeight());
        modo.setTexto(Gdx.graphics.isFullscreen() ? "Pantalla completa" : "Ventana");
    }

    private void actualizarVolumen() {
        float posicion = (raton.x - barraVolumen.x) / barraVolumen.width;
        int volumen = MathUtils.clamp(Math.round(posicion * 100), 0, 100);
        if (volumen == configuracion.getVolumenGeneral()) return;

        configuracion.setVolumenGeneral(volumen);
        audio.aplicarVolumen();
        porcentaje.setTexto(volumen + "%");
    }

    private void dibujarBarra() {
        float ancho = barraVolumen.width * configuracion.getVolumenGeneral() / 100f;
        formas.setProjectionMatrix(camara.combined);
        formas.begin(ShapeRenderer.ShapeType.Filled);
        formas.setColor(Color.GRAY);
        formas.rect(barraVolumen.x, barraVolumen.y, barraVolumen.width, barraVolumen.height);
        formas.setColor(Color.YELLOW);
        formas.rect(barraVolumen.x, barraVolumen.y, ancho, barraVolumen.height);
        formas.end();
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
        actualizarModo();
    }

    @Override
    public void hide() {
        configuracion.guardarVolumen();
    }

    @Override
    public void dispose() {
        fondo.dispose();
        formas.dispose();
        titulo.dispose();
        fuente.dispose();
    }
}
