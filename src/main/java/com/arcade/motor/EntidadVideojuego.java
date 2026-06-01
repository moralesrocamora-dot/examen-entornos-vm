package com.arcade.motor;

public class EntidadVideojuego {
    private String nombre;
    private String tipo; // JUGADOR, ENEMIGO, PREMIO, OBSTACULO...
    private int x, y, w, h;
    private int vida;
    private String imagen;
    private String estadoIA = "IDLE";
    private int cooldown = 0;

    public EntidadVideojuego(String nombre, String tipo, int x, int y, int w, int h, int vida, String imagen) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.vida = vida;
        this.imagen = imagen;
    }

    // Getters / Setters
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getW() { return w; }
    public int getH() { return h; }
    public int getVida() { return vida; }
    public String getImagen() { return imagen; }

    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public void setVida(int vida) { this.vida = vida; }

    // Basic per-frame update (players moved by input manager; enemies update IA separately)
    public void actualizar() {
        if ("PREMIO".equalsIgnoreCase(tipo)) {
            // Premios estáticos normalmente
        }
        System.out.println("[ENTIDAD] " + nombre + " tipo=" + tipo + " pos=(" + x + "," + y + ") vida=" + vida + " IA=" + estadoIA);
        if (cooldown > 0) cooldown--;
    }

    public void actualizarComportamientoIA(EntidadVideojuego jugador) {
        if (!"ENEMIGO".equalsIgnoreCase(tipo) || jugador == null) return;

        int dx = jugador.getX() - this.x;
        int dy = jugador.getY() - this.y;
        int distanciaManhattan = Math.abs(dx) + Math.abs(dy);

        if (distanciaManhattan > 8) {
            estadoIA = "PATROLLING";
            this.x += (Math.random() > 0.5) ? 1 : -1;
        } else if (distanciaManhattan > 2) {
            estadoIA = "PURSUING";
            this.x += Integer.signum(dx);
            this.y += Integer.signum(dy);
        } else {
            estadoIA = "ATTACKING";
            if (cooldown == 0) {
                System.out.println("[ENEMIGO] " + nombre + " ataca a " + jugador.getNombre());
                jugador.recibirDanio(15);
                cooldown = 3;
            }
        }
    }

    public boolean colisionaCon(EntidadVideojuego otra) {
        if (otra == null) return false;
        boolean overlapX = this.x < otra.getX() + otra.getW() && this.x + this.w > otra.getX();
        boolean overlapY = this.y < otra.getY() + otra.getH() && this.y + this.h > otra.getY();
        return overlapX && overlapY;
    }

    public void recibirDanio(int d) {
        this.vida -= d;
        System.out.println("[DANIO] " + nombre + " recibe " + d + " daño. Vida actual: " + vida);
    }
}