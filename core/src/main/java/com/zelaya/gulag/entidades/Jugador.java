package com.zelaya.gulag.entidades;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Render;

/** Dibuja al personaje con los datos del servidor. */
public class Jugador {
    private static final int CANTIDAD_FOTOGRAMAS_PIERNAS = 13;
    private static final int CANTIDAD_FOTOGRAMAS_TORSO = 8;
    private static final float DURACION_FOTOGRAMA_PIERNAS = 0.07f;

    private final Texture texturaPiernas;
    private final Texture texturaTorso;
    private final Texture texturaAtaque;
    private final Animation<TextureRegion> animacionPiernas;
    private final Animation<TextureRegion> animacionAtaque;
    private final TextureRegion fotogramaTorso;

    private float x;
    private float y;
    private float angulo;
    private float tiempoAnimacionPiernas = -1f;
    private float tiempoAnimacionAtaque = -1f;

    public Jugador(String rutaPiernas, String rutaTorso, String rutaAtaque) {
        texturaPiernas = new Texture(Gdx.files.internal(rutaPiernas));
        texturaTorso = new Texture(Gdx.files.internal(rutaTorso));
        texturaAtaque = new Texture(Gdx.files.internal(rutaAtaque));

        animacionPiernas = cargarAnimacion(texturaPiernas, CANTIDAD_FOTOGRAMAS_PIERNAS, DURACION_FOTOGRAMA_PIERNAS, Animation.PlayMode.LOOP);
        fotogramaTorso = TextureRegion.split(texturaTorso, texturaTorso.getWidth() / CANTIDAD_FOTOGRAMAS_TORSO, texturaTorso.getHeight())[0][0];
        animacionAtaque = cargarAnimacion(texturaAtaque, Config.CANTIDAD_FOTOGRAMAS_ATAQUE,
            Config.DURACION_FOTOGRAMA_ATAQUE, Animation.PlayMode.NORMAL);
    }

    private Animation<TextureRegion> cargarAnimacion(Texture textura, int cantidadFotogramas,
                                                      float duracionFotograma, Animation.PlayMode modo) {
        int anchoFotograma = textura.getWidth() / cantidadFotogramas;
        TextureRegion[][] regiones = TextureRegion.split(textura, anchoFotograma, textura.getHeight());
        TextureRegion[] fotogramas = new TextureRegion[cantidadFotogramas];
        for (int i = 0; i < cantidadFotogramas; i++) {
            fotogramas[i] = regiones[0][i];
        }
        Animation<TextureRegion> animacion = new Animation<>(duracionFotograma, fotogramas);
        animacion.setPlayMode(modo);
        return animacion;
    }

    public void aplicarEstado(EstadoPartida.Personaje estado) {
        x = estado.x;
        y = estado.y;
        angulo = estado.angulo;
        tiempoAnimacionPiernas = estado.animacionPiernas;
        tiempoAnimacionAtaque = estado.animacionAtaque;
    }

    public void dibujar() {
        if (tiempoAnimacionPiernas >= 0f) {
            TextureRegion fotogramaPiernas = animacionPiernas.getKeyFrame(tiempoAnimacionPiernas);
            Render.batch.draw(fotogramaPiernas, x, y, Config.ANCHO_GRAFICO_JUGADOR / 2f, Config.ALTO_GRAFICO_JUGADOR / 2f,
                Config.ANCHO_GRAFICO_JUGADOR, Config.ALTO_GRAFICO_JUGADOR, 1f, 1f, angulo);
        }

        TextureRegion fotogramaTorsoActual = fotogramaTorso;
        if (tiempoAnimacionAtaque >= 0f) {
            fotogramaTorsoActual = animacionAtaque.getKeyFrame(tiempoAnimacionAtaque);
        }
        Render.batch.draw(fotogramaTorsoActual, x, y, Config.ANCHO_GRAFICO_JUGADOR / 2f, Config.ALTO_GRAFICO_JUGADOR / 2f,
            Config.ANCHO_GRAFICO_JUGADOR, Config.ALTO_GRAFICO_JUGADOR, 1f, 1f, angulo);
    }

    public void dispose() {
        texturaPiernas.dispose();
        texturaTorso.dispose();
        texturaAtaque.dispose();
    }
}
