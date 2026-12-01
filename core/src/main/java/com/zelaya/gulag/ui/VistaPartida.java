package com.zelaya.gulag.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.elementos.Mapa;
import com.zelaya.gulag.entidades.Jugador;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

public class VistaPartida {
    private final OrthographicCamera camara = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA, camara);
    private final Mapa mapa = new Mapa(Recursos.MAPA);
    private final Jugador jugador1 = new Jugador(Recursos.PIERNAS, Recursos.TORSO, Recursos.ATAQUE_PUNO);
    private final Jugador jugador2 = new Jugador(Recursos.PIERNAS_2, Recursos.TORSO_2, Recursos.ATAQUE_PUNO_2);
    private final HUD hud = new HUD(1, 0, 0);

    private final Texture[] iconosBonificaciones = new Texture[EstadoPartida.ESCUDO + 1];

    public VistaPartida() {
        for (int tipo = EstadoPartida.BOTIQUIN; tipo <= EstadoPartida.ESCUDO; tipo++) {
            iconosBonificaciones[tipo] = crearIconoBonificacion(tipo);
        }
        camara.zoom = Config.ZOOM_CAMARA;
        camara.position.set(Config.POSICION_CAMARA_X, Config.POSICION_CAMARA_Y, Config.POSICION_CAMARA_Z);
    }

    public void dibujar(EstadoPartida estado) {
        Render.limpiarPantalla(0.1f, 0.1f, 0.1f);
        viewport.apply();
        mapa.dibujar(camara);
        if (estado == null) return;

        jugador1.aplicarEstado(estado.jugador1);
        jugador2.aplicarEstado(estado.jugador2);
        Render.batch.setProjectionMatrix(camara.combined);
        Render.batch.begin();
        dibujarBonificaciones(estado);
        jugador1.dibujar();
        jugador2.dibujar();
        Render.batch.end();

        hud.dibujar(estado);
    }

    private Texture crearIconoBonificacion(int tipo) {
        int lado = Config.LADO_BONIFICACION;
        Pixmap imagen = new Pixmap(lado, lado, Pixmap.Format.RGBA8888);
        imagen.setColor(Color.valueOf("171A1C"));
        imagen.fill();
        if (tipo == EstadoPartida.BOTIQUIN) {
            imagen.setColor(Color.WHITE);
            imagen.fillRectangle(2, 2, 12, 12);
            imagen.setColor(Color.RED);
            imagen.fillRectangle(7, 4, 2, 8);
            imagen.fillRectangle(4, 7, 8, 2);
        } else {
            imagen.setColor(Color.CYAN);
            imagen.fillRectangle(4, 3, 8, 6);
            imagen.fillTriangle(4, 9, 11, 9, 8, 13);
        }
        Texture icono = new Texture(imagen);
        imagen.dispose();
        return icono;
    }

    private void dibujarBonificaciones(EstadoPartida estado) {
        for (int celda = 0; celda < EstadoPartida.CANTIDAD_CELDAS; celda++) {
            int tipo = estado.bonificacionEnCelda(celda);
            if (tipo != EstadoPartida.SIN_BONIFICACION) {
                Render.batch.draw(iconosBonificaciones[tipo], EstadoPartida.xCelda(celda), EstadoPartida.yCelda(celda));
            }
        }
    }

    public void convertirRaton(Vector3 raton) {
        // El servidor recibe el punto del mapa al que apunta el mouse.
        viewport.unproject(raton);
    }

    public void resize(int ancho, int alto) {
        // Al cambiar el tamaño de la ventana, la cámara sigue centrada en el mismo punto.
        viewport.update(ancho, alto, false);
        hud.resize(ancho, alto);
    }

    public void dispose() {
        mapa.dispose();
        jugador1.dispose();
        jugador2.dispose();
        hud.dispose();
        for (int tipo = EstadoPartida.BOTIQUIN; tipo <= EstadoPartida.ESCUDO; tipo++) {
            iconosBonificaciones[tipo].dispose();
        }
    }
}
