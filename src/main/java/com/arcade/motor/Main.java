package com.arcade.motor;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        MotorJuego motor = new MotorJuego();
        GestorEntradas input = new GestorEntradas(motor);

        // Crear entidades
        EntidadVideojuego jugador = new EntidadVideojuego("Nave", "JUGADOR", 5, 5, 2, 2, 100, "ship.png");
        EntidadVideojuego enemigo1 = new EntidadVideojuego("EnemigoA", "ENEMIGO", 10, 5, 2, 2, 50, "e1.png");
        EntidadVideojuego enemigo2 = new EntidadVideojuego("EnemigoB", "ENEMIGO", 12, 8, 2, 2, 50, "e2.png");
        EntidadVideojuego premio = new EntidadVideojuego("Moneda", "PREMIO", 7, 5, 1, 1, 1, "coin.png");

        // Registrar en motor
        motor.registrarJugador(jugador);
        motor.agregarEntidad(enemigo1);
        motor.agregarEntidad(enemigo2);
        motor.agregarEntidad(premio);

        // Simulación breve
        input.enviarComando("INICIAR");

        for (int i = 0; i < 10; i++) {
            System.out.println("\n--- FRAME " + (i+1) + " ---");
            if (i == 1) input.mover("DERECHA");
            if (i == 2) input.mover("DERECHA");
            if (i == 3) input.enviarComando("QUICKSAVE");
            if (i == 4) input.enviarComando("PAUSAR");
            if (i == 5) input.enviarComando("REANUDAR");
            motor.actualizar();
            Thread.sleep(300); // ritmo de simulación
            if (motor.getEstadoActual() == EstadoMotor.GAME_OVER) break;
        }

        input.enviarComando("GAME_OVER");
        System.out.println("[FIN] Estado final: " + motor.getEstadoActual());
    }
}
