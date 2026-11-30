package com.zelaya.gulag.elementos;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

public class Mapa {
    private TiledMap mapa;
    private OrthogonalTiledMapRenderer renderizador;
    private final Obstaculos obstaculos;

    public Mapa(String ruta) {
        mapa = new TmxMapLoader().load(ruta);

        MapProperties propiedades = mapa.getProperties();
        int anchoMapa = propiedades.get("width", Integer.class)
            * propiedades.get("tilewidth", Integer.class);
        int altoMapa = propiedades.get("height", Integer.class)
            * propiedades.get("tileheight", Integer.class);
        obstaculos = new Obstaculos(anchoMapa, altoMapa);
        cargarObstaculos(ruta);
        renderizador = new OrthogonalTiledMapRenderer(mapa);
    }

    private void cargarObstaculos(String ruta) {
        MapLayer colisiones = mapa.getLayers().get("colisiones");
        if (colisiones == null) {
            mapa.dispose();
            throw new IllegalStateException("Falta la capa 'colisiones' en el mapa: " + ruta);
        }

        for (MapObject objeto : colisiones.getObjects()) {
            if (objeto instanceof RectangleMapObject) {
                RectangleMapObject rectangulo = (RectangleMapObject) objeto;
                // TmxMapLoader ya convierte Y a las coordenadas de LibGDX.
                obstaculos.agregar(rectangulo.getRectangle());
            }
        }
    }

    public void dibujar(OrthographicCamera camara) {
        renderizador.setView(camara);
        renderizador.render();
    }

    public Obstaculos getObstaculos() {
        return obstaculos;
    }

    public void dispose() {
        // Importante liberar también el renderizador
        if (renderizador != null) {
            renderizador.dispose();
        }
        if (mapa != null) {
            mapa.dispose();
        }
    }
}
