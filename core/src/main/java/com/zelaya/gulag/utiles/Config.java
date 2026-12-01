package com.zelaya.gulag.utiles;

public class Config {
    // Pantalla
    public static final int ANCHO_PANTALLA = 1280;
    public static final int ALTO_PANTALLA = 720;
    public static final int FPS_PRIMER_PLANO = 60;
    public static final int[][] RESOLUCIONES_VENTANA = {{800, 600}, {1280, 720}, {1366, 768}, {1920, 1080}};
    public static final int MARGEN_HUD = 44;
    public static final int ANCHO_BARRA_HUD = 400;
    public static final int POSICION_X_BARRA_RIVAL_HUD = ANCHO_PANTALLA - MARGEN_HUD - ANCHO_BARRA_HUD;

    // Cámara
    public static final float ZOOM_CAMARA = 0.62f;
    public static final float POSICION_CAMARA_X = 320f;
    public static final float POSICION_CAMARA_Y = 212f;
    public static final float POSICION_CAMARA_Z = 0f;

    // Jugador
    public static final float ANCHO_GRAFICO_JUGADOR = 32f;
    public static final float ALTO_GRAFICO_JUGADOR = 32f;
    public static final int VIDA_MAXIMA = 100;
    public static final float RESISTENCIA_MAXIMA = 100f;

    // Animaciones
    public static final int CANTIDAD_FOTOGRAMAS_ATAQUE = 7;
    public static final float DURACION_FOTOGRAMA_ATAQUE = 0.05f;
    public static final int CANTIDAD_FOTOGRAMAS_PIERNAS = 13;
    public static final int CANTIDAD_FOTOGRAMAS_TORSO = 8;
    public static final float DURACION_FOTOGRAMA_PIERNAS = 0.07f;

    // Rondas
    public static final int DURACION_RONDA_SEGUNDOS = 60;
    public static final int VICTORIAS_PARA_GANAR = 3;

    // Bonificaciones
    public static final int LADO_BONIFICACION = 16;
    public static final int CARGAS_MAXIMAS_ESCUDO = 2;
    public static final int[] CELDAS_BONIFICACIONES_X = {88, 520, 88, 520};
    public static final int[] CELDAS_BONIFICACIONES_Y = {272, 272, 72, 72};
}
