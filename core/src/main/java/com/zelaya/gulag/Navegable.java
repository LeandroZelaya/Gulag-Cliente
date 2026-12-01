package com.zelaya.gulag;

/** Indica qué cambios de pantalla se pueden pedir. */
public interface Navegable {
    void abrirConexion();
    void abrirConfiguracion();
    void abrirPausa();
    void mostrarJuego();
    void volver();
    void volverAlMenu();
}
