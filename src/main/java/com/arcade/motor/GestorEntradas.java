package com.arcade.motor;

public class GestorEntradas {
    private final MotorJuego motor;

    public GestorEntradas(MotorJuego motor) {
        this.motor = motor;
    }

    public void enviarComando(String cmd) {
        System.out.println("[INPUT MANAGER] -> " + cmd);
        motor.procesarComando(cmd);
    }

    public void mover(String direccion) {
        enviarComando(direccion);
    }

    public void accion() {
        enviarComando("ACCION");
    }
}