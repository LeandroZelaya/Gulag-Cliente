package com.zelaya.gulag.gestores;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.math.MathUtils;
import com.zelaya.gulag.utiles.Config;

public class GestorConfiguracion {

    private final Preferences preferencias;
    private int volumenGeneral;

    public GestorConfiguracion(Preferences preferencias) {
        this.preferencias = preferencias;
        volumenGeneral = MathUtils.clamp(preferencias.getInteger("volumenGeneral", 100), 0, 100);
    }

    public void aplicarPantallaGuardada() {
        aplicarModo(preferencias.getBoolean("pantallaCompleta", false));
    }

    public boolean aplicarModo(boolean pantallaCompleta) {
        // La pantalla completa usa la resolución del monitor y recuerda el tamaño de ventana.
        DisplayMode monitor = Gdx.graphics.getDisplayMode();
        boolean aplicado;
        if (pantallaCompleta) {
            aplicado = Gdx.graphics.setFullscreenMode(monitor);
        } else {
            int ancho = preferencias.getInteger("ancho", Config.ANCHO_PANTALLA);
            int alto = preferencias.getInteger("alto", Config.ALTO_PANTALLA);
            if (!entraEnMonitor(ancho, alto, monitor)) {
                ancho = 800;
                alto = 600;
                if (!entraEnMonitor(ancho, alto, monitor)) {
                    ancho = monitor.width;
                    alto = monitor.height;
                }
            }
            aplicado = Gdx.graphics.setWindowedMode(ancho, alto);
        }
        if (aplicado) {
            preferencias.putBoolean("pantallaCompleta", pantallaCompleta);
            preferencias.flush();
        }
        return aplicado;
    }

    public boolean cambiarResolucion(int paso) {
        if (Gdx.graphics.isFullscreen()) return false;

        DisplayMode monitor = Gdx.graphics.getDisplayMode();
        int indice = paso > 0 ? Config.RESOLUCIONES_VENTANA.length - 1 : 0;
        int anchoActual = Gdx.graphics.getWidth();
        int altoActual = Gdx.graphics.getHeight();
        for (int i = 0; i < Config.RESOLUCIONES_VENTANA.length; i++) {
            if (Config.RESOLUCIONES_VENTANA[i][0] == anchoActual && Config.RESOLUCIONES_VENTANA[i][1] == altoActual) {
                indice = i;
                break;
            }
        }

        // Se saltean los tamaños de ventana que no entran en el monitor.
        for (int i = 0; i < Config.RESOLUCIONES_VENTANA.length; i++) {
            indice += paso;
            if (indice < 0) indice = Config.RESOLUCIONES_VENTANA.length - 1;
            if (indice == Config.RESOLUCIONES_VENTANA.length) indice = 0;

            int ancho = Config.RESOLUCIONES_VENTANA[indice][0];
            int alto = Config.RESOLUCIONES_VENTANA[indice][1];
            if (entraEnMonitor(ancho, alto, monitor)) {
                if (!Gdx.graphics.setWindowedMode(ancho, alto)) return false;

                preferencias.putInteger("ancho", ancho);
                preferencias.putInteger("alto", alto);
                preferencias.flush();
                return true;
            }
        }
        return false;
    }

    private boolean entraEnMonitor(int ancho, int alto, DisplayMode monitor) {
        return ancho > 0 && alto > 0 && ancho <= monitor.width && alto <= monitor.height;
    }

    public int getVolumenGeneral() { return volumenGeneral; }

    public void setVolumenGeneral(int volumen) {
        volumenGeneral = volumen;
    }

    public void guardarVolumen() {
        preferencias.putInteger("volumenGeneral", volumenGeneral);
        preferencias.flush();
    }
}
