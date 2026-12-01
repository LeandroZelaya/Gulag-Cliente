package com.zelaya.gulag.elementos;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

/** Carga y dibuja el escenario de la partida. */
public class Mapa {
    private final TiledMap mapa;
    private final OrthogonalTiledMapRenderer renderizador;

    public Mapa(String ruta) {
        mapa = new TmxMapLoader().load(ruta);
        renderizador = new OrthogonalTiledMapRenderer(mapa);
    }

    public void dibujar(OrthographicCamera camara) {
        renderizador.setView(camara);
        renderizador.render();
    }

    public void dispose() {
        renderizador.dispose();
        mapa.dispose();
    }
}
