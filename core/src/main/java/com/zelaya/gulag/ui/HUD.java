package com.zelaya.gulag.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Render;

/** Muestra la vida, la resistencia, el tiempo y el marcador. */
public class HUD {
    private static final Color VERDE_MILITAR = Color.valueOf("788752");
    private static final Color ROJO_OSCURO = Color.valueOf("9A3D40");
    private static final Color FONDO = Color.valueOf("2A2D2F");
    private static final Color BORDE = Color.valueOf("62696C");
    private static final Color PANEL = Color.valueOf("171A1C");
    private static final int MARGEN = 44;
    private static final int ANCHO_BARRA = 400;
    private static final int X_BARRA_RIVAL = Config.ANCHO - MARGEN - ANCHO_BARRA;

    private final OrthographicCamera camara = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(Config.ANCHO, Config.ALTO, camara);
    private final ShapeRenderer formas = new ShapeRenderer();
    private final BitmapFont fuente = new BitmapFont();
    private final Texto nombreJugador1;
    private final Texto nombreJugador2;
    private final Texto numeroRonda;
    private final Texto marcador;
    private final Texto tiempo;
    private final Texto escudo1;
    private final Texto escudo2;
    private int segundos = -1;
    private int ronda;
    private int victoriasJugador1;
    private int victoriasJugador2;

    public HUD(int ronda, int victoriasJugador1, int victoriasJugador2) {
        this.ronda = ronda;
        this.victoriasJugador1 = victoriasJugador1;
        this.victoriasJugador2 = victoriasJugador2;
        fuente.getData().setScale(1.5f);
        nombreJugador1 = new Texto(fuente);
        nombreJugador1.setTexto("JUGADOR 1");
        nombreJugador1.setPosition(MARGEN, 695);
        nombreJugador2 = new Texto(fuente);
        nombreJugador2.setTexto("JUGADOR 2");
        nombreJugador2.setPosition((int) (Config.ANCHO - MARGEN - nombreJugador2.getAncho()), 695);
        numeroRonda = Texto.centrado(fuente, "RONDA " + ronda, Config.ANCHO / 2, 695);
        marcador = Texto.centrado(fuente, victoriasJugador1 + " : " + victoriasJugador2, Config.ANCHO / 2, 669);
        tiempo = new Texto(fuente);
        escudo1 = Texto.centrado(fuente, "ESCUDO: 2", MARGEN + ANCHO_BARRA - 50, 695);
        escudo2 = Texto.centrado(fuente, "ESCUDO: 2", X_BARRA_RIVAL + 50, 695);
        escudo1.setColor(Color.CYAN);
        escudo2.setColor(Color.CYAN);
    }

    public void actualizarMarcador(int ronda, int victoriasJugador1, int victoriasJugador2) {
        if (this.ronda == ronda && this.victoriasJugador1 == victoriasJugador1
            && this.victoriasJugador2 == victoriasJugador2) return;
        this.ronda = ronda;
        this.victoriasJugador1 = victoriasJugador1;
        this.victoriasJugador2 = victoriasJugador2;
        numeroRonda.setTexto("RONDA " + ronda);
        numeroRonda.setX((int) ((Config.ANCHO - numeroRonda.getAncho()) / 2f));
        marcador.setTexto(victoriasJugador1 + " : " + victoriasJugador2);
        marcador.setX((int) ((Config.ANCHO - marcador.getAncho()) / 2f));
    }

    private void actualizarTiempo(int restantes) {
        if (segundos == restantes) return;
        segundos = restantes;
        tiempo.setTexto(String.valueOf(segundos));
        tiempo.setPosition((int) ((Config.ANCHO - tiempo.getAncho()) / 2f), 647);
    }

    public void dibujar(EstadoPartida estado) {
        actualizarMarcador(estado.ronda, estado.victorias1, estado.victorias2);
        actualizarTiempo(estado.segundosRestantes);
        // El marcador usa otra cámara para quedar fijo en la pantalla.
        viewport.apply();
        formas.setProjectionMatrix(camara.combined);
        formas.begin(ShapeRenderer.ShapeType.Filled);
        formas.setColor(PANEL);
        formas.rect(MARGEN - 12, 628, ANCHO_BARRA + 24, 80);
        formas.rect(X_BARRA_RIVAL - 12, 628, ANCHO_BARRA + 24, 80);
        formas.rect(Config.ANCHO / 2f - 96, 628, 192, 80);
        dibujarBarra(MARGEN, 652, 18, estado.jugador1.vida, EstadoPartida.VIDA_MAXIMA, VERDE_MILITAR, false);
        dibujarBarra(X_BARRA_RIVAL, 652, 18, estado.jugador2.vida, EstadoPartida.VIDA_MAXIMA, ROJO_OSCURO, true);
        dibujarBarra(MARGEN, 645, 6, estado.jugador1.resistencia, EstadoPartida.RESISTENCIA_MAXIMA, Color.YELLOW, false);
        dibujarBarra(X_BARRA_RIVAL, 645, 6, estado.jugador2.resistencia, EstadoPartida.RESISTENCIA_MAXIMA, Color.YELLOW, true);
        for (int i = 0; i < EstadoPartida.VICTORIAS_PARA_GANAR; i++) {
            dibujarVictoria(MARGEN + i * 28, i < victoriasJugador1, VERDE_MILITAR);
            dibujarVictoria(Config.ANCHO - MARGEN - 22 - i * 28, i < victoriasJugador2, ROJO_OSCURO);
        }
        formas.end();

        Render.batch.setProjectionMatrix(camara.combined);
        Render.batch.begin();
        nombreJugador1.dibujar();
        nombreJugador2.dibujar();
        numeroRonda.dibujar();
        marcador.dibujar();
        tiempo.dibujar();
        if (estado.jugador1.cargasEscudo > 0) {
            escudo1.setTexto("ESCUDO: " + estado.jugador1.cargasEscudo);
            escudo1.dibujar();
        }
        if (estado.jugador2.cargasEscudo > 0) {
            escudo2.setTexto("ESCUDO: " + estado.jugador2.cargasEscudo);
            escudo2.dibujar();
        }
        Render.batch.end();
    }

    private void dibujarBarra(float x, float y, float alto, float valor, float maximo, Color color, boolean desdeDerecha) {
        float anchoInterior = ANCHO_BARRA - 4;
        float relleno = anchoInterior * MathUtils.clamp(valor, 0, maximo) / maximo;
        formas.setColor(BORDE);
        formas.rect(x, y, ANCHO_BARRA, alto);
        formas.setColor(FONDO);
        formas.rect(x + 2, y + 2, anchoInterior, alto - 4);
        formas.setColor(color);
        float inicio = desdeDerecha ? x + 2 + anchoInterior - relleno : x + 2;
        formas.rect(inicio, y + 2, relleno, alto - 4);
    }

    private void dibujarVictoria(float x, boolean ganada, Color color) {
        formas.setColor(BORDE);
        formas.rect(x, 636, 22, 8);
        formas.setColor(ganada ? color : FONDO);
        formas.rect(x + 1, 637, 20, 6);
    }

    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    public void dispose() {
        formas.dispose();
        fuente.dispose();
    }
}
