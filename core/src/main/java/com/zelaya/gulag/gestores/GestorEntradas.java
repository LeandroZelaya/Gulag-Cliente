package com.zelaya.gulag.gestores;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;

public class GestorEntradas extends InputAdapter {
    private boolean arriba, abajo, izquierda, derecha;
    private boolean teclaRecogerPresionada;
    private boolean recogidaPendiente;

    private boolean ataquePendiente;

    @Override
    public boolean keyDown(int tecla) {
        switch (tecla) {
            case Input.Keys.W:
                arriba = true;
                break;
            case Input.Keys.S:
                abajo = true;
                break;
            case Input.Keys.A:
                izquierda = true;
                break;
            case Input.Keys.D:
                derecha = true;
                break;
            case Input.Keys.E:
                if (!teclaRecogerPresionada) {
                    recogidaPendiente = true;
                }
                teclaRecogerPresionada = true;
                break;
        }
        return true;
    }

    @Override
    public boolean keyUp(int tecla) {
        switch (tecla) {
            case Input.Keys.W:
                arriba = false;
                break;
            case Input.Keys.S:
                abajo = false;
                break;
            case Input.Keys.A:
                izquierda = false;
                break;
            case Input.Keys.D:
                derecha = false;
                break;
            case Input.Keys.E:
                teclaRecogerPresionada = false;
                break;
        }
        return true;
    }

    public void limpiar() {
        arriba = abajo = izquierda = derecha = ataquePendiente = false;
        teclaRecogerPresionada = recogidaPendiente = false;
    }

    public boolean consumirRecogida() {
        boolean solicitada = recogidaPendiente;
        recogidaPendiente = false;
        return solicitada;
    }

    public boolean consumirAtaque() {
        boolean solicitado = ataquePendiente;
        ataquePendiente = false;
        return solicitado;
    }

    public boolean correrPresionado() {
        return Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
    }

    public boolean isArriba() { return arriba; }
    public boolean isAbajo() { return abajo; }
    public boolean isIzquierda() { return izquierda; }
    public boolean isDerecha() { return derecha; }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) {
            ataquePendiente = true;
        }
        return true;
    }

}
