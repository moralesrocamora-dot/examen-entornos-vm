package com.arcade.motor;

import java.util.ArrayList;
import java.util.List;

public class MotorJuego {
    private EstadoMotor estadoActual = EstadoMotor.MENU;
    private final List<EntidadVideojuego> entidades = new ArrayList<>();
    private EntidadVideojuego jugador;
    private int puntuacion = 0;
    private int enemigosEliminados = 0;

    public MotorJuego() { }

    public EstadoMotor getEstadoActual() { return estadoActual; }
    public EntidadVideojuego getJugador() { return jugador; }
    public int getPuntuacion() { return puntuacion; }

    public void cambiarEstado(EstadoMotor nuevo) {
        System.out.println("[MOTOR] cambiando estado: " + estadoActual + " -> " + nuevo);
        this.estadoActual = nuevo;
    }

    public void registrarJugador(EntidadVideojuego p) {
        this.jugador = p;
        agregarEntidad(p);
    }

    public void agregarEntidad(EntidadVideojuego e) {
        entidades.add(e);
        System.out.println("[MOTOR] Entidad añadida: " + e.getNombre() + " tipo=" + e.getTipo());
    }

    public void eliminarEntidad(EntidadVideojuego e) {
        if (entidades.remove(e)) {
            System.out.println("[MOTOR] Entidad eliminada: " + e.getNombre());
        }
    }

    public void actualizar() {
        if (estadoActual != EstadoMotor.JUGANDO) {
            System.out.println("[LOOP] Motor no en JUGANDO, estado=" + estadoActual);
            return;
        }
        System.out.println("\n--- [FRAME] Actualizando " + entidades.size() + " entidades ---");
        List<EntidadVideojuego> copia = new ArrayList<>(entidades);
        List<EntidadVideojuego> aEliminar = new ArrayList<>();

        for (EntidadVideojuego e : copia) {
            e.actualizar();
            if (jugador != null && e != jugador && "ENEMIGO".equalsIgnoreCase(e.getTipo())) {
                e.actualizarComportamientoIA(jugador);
            }
            if (jugador != null && e != jugador) {
                if (jugador.colisionaCon(e)) {
                    gestionarColision(jugador, e, aEliminar);
                }
            }
        }

        for (EntidadVideojuego e : aEliminar) {
            eliminarEntidad(e);
        }

        if (jugador != null && jugador.getVida() <= 0) {
            System.out.println("[MOTOR] Jugador sin vida -> GAME_OVER");
            cambiarEstado(EstadoMotor.GAME_OVER);
        }
    }

    private void gestionarColision(EntidadVideojuego jug, EntidadVideojuego otra, List<EntidadVideojuego> aEliminar) {
        System.out.println("[COLISIÓN] " + jug.getNombre() + " con " + otra.getNombre() + " (" + otra.getTipo() + ")");
        switch (otra.getTipo().toUpperCase()) {
            case "ENEMIGO":
                jug.recibirDanio(25);
                aEliminar.add(otra);
                enemigosEliminados++;
                comprobarLogros();
                break;
            case "PREMIO":
                puntuacion += 100;
                System.out.println("[PREMIO] Recompensa recogida. Puntuación=" + puntuacion);
                aEliminar.add(otra);
                break;
            default:
                System.out.println("[COLISIÓN] tipo desconocido: " + otra.getTipo());
        }
    }

    private void comprobarLogros() {
        if (enemigosEliminados == 3) {
            System.out.println("[LOGRO] ¡Eliminaste 3 enemigos! Logro desbloqueado.");
        }
    }

    public String quickSave() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"estado\":\"").append(estadoActual).append("\",");
        sb.append("\"puntuacion\":").append(puntuacion).append(",");
        sb.append("\"jugador\":");
        if (jugador == null) sb.append("null,");
        else {
            sb.append("{\"nombre\":\"").append(escape(jugador.getNombre())).append("\",");
            sb.append("\"x\":").append(jugador.getX()).append(",");
            sb.append("\"y\":").append(jugador.getY()).append(",");
            sb.append("\"vida\":").append(jugador.getVida()).append("},");
        }
        sb.append("\"entidades\":[");
        for (int i = 0; i < entidades.size(); i++) {
            EntidadVideojuego e = entidades.get(i);
            sb.append("{\"nombre\":\"").append(escape(e.getNombre())).append("\",\"tipo\":\"").append(escape(e.getTipo())).append("\",\"x\":").append(e.getX()).append(",\"y\":").append(e.getY()).append(",\"vida\":").append(e.getVida()).append("}");
            if (i < entidades.size() - 1) sb.append(",");
        }
        sb.append("]}");
        String json = sb.toString();
        System.out.println("[QUICKSAVE] " + json);
        return json;
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public void procesarComando(String cmd) {
        if (cmd == null) return;
        String c = cmd.trim().toUpperCase();
        switch (c) {
            case "INICIAR": cambiarEstado(EstadoMotor.JUGANDO); break;
            case "PAUSAR": cambiarEstado(EstadoMotor.PAUSA); break;
            case "REANUDAR": cambiarEstado(EstadoMotor.JUGANDO); break;
            case "GAME_OVER": cambiarEstado(EstadoMotor.GAME_OVER); break;
            case "QUICKSAVE": quickSave(); break;
            case "ARRIBA":
            case "ABAJO":
            case "IZQUIERDA":
            case "DERECHA": desplazarJugador(c); break;
            case "ACCION": System.out.println("[INPUT] ACCION ejecutada (placeholder)"); break;
            default: System.out.println("[INPUT] Comando desconocido: " + cmd);
        }
    }

    public void desplazarJugador(String direccion) {
        if (jugador == null) {
            System.out.println("[INPUT] No hay jugador registrado");
            return;
        }
        switch (direccion) {
            case "ARRIBA": jugador.setY(jugador.getY() - 1); break;
            case "ABAJO": jugador.setY(jugador.getY() + 1); break;
            case "IZQUIERDA": jugador.setX(jugador.getX() - 1); break;
            case "DERECHA": jugador.setX(jugador.getX() + 1); break;
        }
        System.out.println("[INPUT] Jugador movido a (" + jugador.getX() + "," + jugador.getY() + ")");
    }
}