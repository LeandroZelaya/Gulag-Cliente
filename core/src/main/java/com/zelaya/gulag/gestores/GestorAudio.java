package com.zelaya.gulag.gestores;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import com.zelaya.gulag.utiles.Recursos;

/** Comparte las pistas y el efecto de clic entre las pantallas. */
public class GestorAudio implements Disposable {
    private final GestorConfiguracion configuracion;
    private final Music musicaMenu;
    private final Music musicaJuego;
    private final Sound clic;
    private Music musicaActual;

    public GestorAudio(GestorConfiguracion configuracion) {
        this.configuracion = configuracion;
        musicaMenu = cargarMusica(Recursos.MUSICA_MENU);
        musicaJuego = cargarMusica(Recursos.MUSICA_JUEGO);
        clic = Gdx.audio.newSound(Gdx.files.internal(Recursos.EFECTO_CLIC));
        aplicarVolumen();
    }

    private Music cargarMusica(String ruta) {
        Music musica = Gdx.audio.newMusic(Gdx.files.internal(ruta));
        musica.setLooping(true);
        return musica;
    }

    public void reproducirMenu() { reproducir(musicaMenu); }
    public void reproducirJuego() { reproducir(musicaJuego); }

    private void reproducir(Music musica) {
        if (musicaActual != musica) {
            if (musicaActual != null) musicaActual.stop();
            musicaActual = musica;
        }
        if (!musicaActual.isPlaying()) musicaActual.play();
    }

    public void pausarMusica() {
        if (musicaActual != null) musicaActual.pause();
    }

    public void reproducirClic() {
        float volumen = configuracion.getVolumenGeneral() / 100f;
        if (volumen > 0) clic.play(volumen);
    }

    public void aplicarVolumen() {
        // LibGDX usa valores entre 0 y 1.
        float volumen = configuracion.getVolumenGeneral() / 100f;
        musicaMenu.setVolume(0.5f * volumen);
        musicaJuego.setVolume(0.4f * volumen);
        if (volumen == 0) clic.stop();
    }

    @Override
    public void dispose() {
        musicaMenu.dispose();
        musicaJuego.dispose();
        clic.dispose();
    }
}
