package com.zelaya.gulag.red;

/** Guarda las acciones del jugador y hacia dónde apunta. */
public final class EntradaJugador {
    public static final int IZQUIERDA = 1;
    public static final int DERECHA = 2;
    public static final int ARRIBA = 4;
    public static final int ABAJO = 8;
    public static final int APUNTAR = 32;
    public static final int CONTINUAR = 64;
    public static final int CORRER = 128;
    public static final EntradaJugador NEUTRA = new EntradaJugador(0, 0, 0, 0, 0f, 0f);

    public final int ronda;
    public final int acciones;
    public final int recogidas;
    public final int ataques;
    public final float objetivoX;
    public final float objetivoY;

    public EntradaJugador(int ronda, int acciones, int recogidas, int ataques, float objetivoX, float objetivoY) {
        this.ronda = ronda;
        this.acciones = acciones;
        this.recogidas = recogidas;
        this.ataques = ataques;
        this.objetivoX = objetivoX;
        this.objetivoY = objetivoY;
    }

    String mensaje(long revision, long secuencia) {
        return ProtocoloRed.ENTRADA + ";" + revision + ";" + secuencia + ";" + ronda + ";" + acciones
            + ";" + recogidas + ";" + ataques + ";" + objetivoX + ";" + objetivoY;
    }
}
