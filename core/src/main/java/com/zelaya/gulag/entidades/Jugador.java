package com.zelaya.gulag.entidades;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import com.zelaya.gulag.elementos.Obstaculos;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.utiles.Render;

public class Jugador {

    private float x;
    private float y;
    private float angulo;

    private final float velocidad = 150f;
    private static final float DURACION_ATAQUE = 7 * 0.05f;

    private final float ancho = 32f;
    private final float alto = 32f;

    private Texture texturaPiernas;
    private Texture texturaTorso;
    private Texture texturaAtaque;

    private Animation<TextureRegion> animacionPiernas;
    private Animation<TextureRegion> animacionAtaque;

    private TextureRegion frameTorso;

    private float tiempoAnimacionPiernas = 0f;
    private float tiempoAnimacionAtaque = 0f;

    private boolean moviendose = false;
    private boolean atacando = false;


    private boolean puedeAtacar = false;

    private final Obstaculos obstaculos;

    private final Rectangle hitbox;

    private final float anchoHitbox = 12f;
    private final float altoHitbox = 12f;

    private final float offsetHitboxX = 10f;
    private final float offsetHitboxY = 10f;

    public Jugador(
        Obstaculos obstaculos,
        float x,
        float y,
        String rutaPiernas,
        String rutaTorso,
        String rutaAtaque
    ) {
        this(obstaculos, x, y);
        cargarSprites(rutaPiernas, rutaTorso, rutaAtaque);
    }

    public Jugador(Obstaculos obstaculos, float x, float y) {
        this.obstaculos = obstaculos;
        this.x = x;
        this.y = y;

        hitbox = new Rectangle(0f, 0f, anchoHitbox, altoHitbox);
        actualizarHitbox();
    }

    private void cargarSprites(String rutaPiernas, String rutaTorso, String rutaAtaque) {
        texturaPiernas = new Texture(
            Gdx.files.internal(rutaPiernas)
        );

        texturaTorso = new Texture(
            Gdx.files.internal(rutaTorso)
        );

        texturaAtaque = new Texture(
            Gdx.files.internal(rutaAtaque)
        );

        cargarAnimacionPiernas();
        cargarTorso();
        cargarAnimacionAtaque();
    }

    private void cargarAnimacionPiernas() {

        int cantidadFrames = 13;

        int anchoFrame =
            texturaPiernas.getWidth() / cantidadFrames;

        int altoFrame =
            texturaPiernas.getHeight();

        TextureRegion[][] regiones =
            TextureRegion.split(
                texturaPiernas,
                anchoFrame,
                altoFrame
            );

        TextureRegion[] frames =
            new TextureRegion[cantidadFrames];

        for (int i = 0; i < cantidadFrames; i++) {
            frames[i] = regiones[0][i];
        }

        animacionPiernas =
            new Animation<TextureRegion>(
                0.07f,
                frames
            );

        animacionPiernas.setPlayMode(
            Animation.PlayMode.LOOP
        );
    }

    private void cargarTorso() {

        int cantidadFrames = 8;

        int anchoFrame =
            texturaTorso.getWidth() / cantidadFrames;

        int altoFrame =
            texturaTorso.getHeight();

        TextureRegion[][] regiones =
            TextureRegion.split(
                texturaTorso,
                anchoFrame,
                altoFrame
            );

        frameTorso = regiones[0][0];
    }

    private void cargarAnimacionAtaque() {

        int cantidadFrames = 7;

        int anchoFrame =
            texturaAtaque.getWidth() / cantidadFrames;

        int altoFrame =
            texturaAtaque.getHeight();

        TextureRegion[][] regiones =
            TextureRegion.split(
                texturaAtaque,
                anchoFrame,
                altoFrame
            );

        TextureRegion[] frames =
            new TextureRegion[cantidadFrames];

        for (int i = 0; i < cantidadFrames; i++) {
            frames[i] = regiones[0][i];
        }

        animacionAtaque =
            new Animation<TextureRegion>(
                0.05f,
                frames
            );

        animacionAtaque.setPlayMode(
            Animation.PlayMode.NORMAL
        );
    }

    public void actualizar(
        float delta, float movimientoX, float movimientoY, boolean ataquePresionado, Rectangle hitboxRival
    ) {
        moviendose = movimientoX != 0f || movimientoY != 0f;
        if (moviendose) {
            tiempoAnimacionPiernas += delta;
        } else {
            tiempoAnimacionPiernas = 0f;
        }

        mover(movimientoX, movimientoY, delta, hitboxRival);

        if (!ataquePresionado) {
            puedeAtacar = true;
        }


        if (
            ataquePresionado
                && puedeAtacar
                && !atacando
        ) {

            atacando = true;
            tiempoAnimacionAtaque = 0f;

            puedeAtacar = false;
        }


        if (atacando) {

            tiempoAnimacionAtaque += delta;

            if (tiempoAnimacionAtaque >= DURACION_ATAQUE) {

                atacando = false;
                tiempoAnimacionAtaque = 0f;
            }
        }
    }

    public void mover(float direccionX, float direccionY, float delta, Rectangle hitboxRival) {
        if (direccionX == 0f && direccionY == 0f) {
            return;
        }

        float longitud = (float) Math.sqrt(direccionX * direccionX + direccionY * direccionY);
        float desplazamientoX = direccionX / longitud * velocidad * delta;
        float desplazamientoY = direccionY / longitud * velocidad * delta;

        // Dividir los desplazamientos largos evita saltar por encima de la otra hitbox.
        float distanciaMayor = Math.max(Math.abs(desplazamientoX), Math.abs(desplazamientoY));
        float ladoMenorHitbox = Math.min(anchoHitbox, altoHitbox);
        int pasos = Math.max(1, (int) Math.ceil(distanciaMayor / ladoMenorHitbox));
        float pasoX = desplazamientoX / pasos;
        float pasoY = desplazamientoY / pasos;

        for (int paso = 0; paso < pasos; paso++) {
            float xAnterior = x;
            x += pasoX;
            actualizarHitbox();
            if (hayColision(hitboxRival)) {
                x = xAnterior;
                actualizarHitbox();
            }

            float yAnterior = y;
            y += pasoY;
            actualizarHitbox();
            if (hayColision(hitboxRival)) {
                y = yAnterior;
                actualizarHitbox();
            }
        }
    }

    private boolean hayColision(Rectangle hitboxRival) {
        return obstaculos.hayColision(hitbox) || hitbox.overlaps(hitboxRival);
    }

    private void actualizarHitbox() {
        hitbox.setPosition(x + offsetHitboxX, y + offsetHitboxY);
    }

    public void orientarHacia(float objetivoX, float objetivoY) {
        float dx = objetivoX - (x + ancho / 2f);
        float dy = objetivoY - (y + alto / 2f);
        angulo = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
    }

    public void aplicarEstado(EstadoPartida.Personaje estado) {
        x = estado.x;
        y = estado.y;
        angulo = estado.angulo;
        moviendose = estado.animacionPiernas >= 0f;
        atacando = estado.animacionAtaque >= 0f;
        tiempoAnimacionPiernas = estado.animacionPiernas;
        tiempoAnimacionAtaque = estado.animacionAtaque;
        actualizarHitbox();
    }

    public void dibujar() {
        if (moviendose) {
            TextureRegion framePiernas = animacionPiernas.getKeyFrame(tiempoAnimacionPiernas);
            Render.batch.draw(framePiernas, x, y, ancho / 2f, alto / 2f, ancho, alto, 1f, 1f, angulo);
        }

        TextureRegion frameTorsoActual = frameTorso;
        if (atacando) {
            frameTorsoActual = animacionAtaque.getKeyFrame(tiempoAnimacionAtaque);
        }
        Render.batch.draw(frameTorsoActual, x, y, ancho / 2f, alto / 2f, ancho, alto, 1f, 1f, angulo);
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public boolean estaAtacando() {
        return atacando;
    }

    public boolean estaMoviendose() {
        return moviendose;
    }

    public void dispose() {

        if (texturaPiernas != null) {
            texturaPiernas.dispose();
        }

        if (texturaTorso != null) {
            texturaTorso.dispose();
        }

        if (texturaAtaque != null) {
            texturaAtaque.dispose();
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, 32, 32);
    }
}
