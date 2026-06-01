# Examen Entornos — Motor 2D (Temática: Shooter Espacial)

Breve: motor de juego 2D por consola (sin UI) que implementa loop, estados, entidades, colisiones, IA básica de enemigos y quicksave.

## Arquitectura y clases
- Main: simula inputs y bucle por consola.
- MotorJuego: gestor del estado (MENU,JUGANDO,PAUSA,GAME_OVER), coleccion de entidades, loop, colisiones y quicksave.
- EntidadVideojuego: modela jugador/enemigos/premios (x,y,w,h,nombre,tipo,vida,imagen) y comportamientos IA.
- GestorEntradas: procesa comandos simulados.
- EstadoMotor: enum de estados.

Razonamiento: se utiliza una única clase EntidadVideojuego para cumplir la restricción de máximo 6 clases y permitir distintos comportamientos por campo `tipo`.

## Diagrama de Clases (Mermaid)
```mermaid
classDiagram
    class MotorJuego {
      -EstadoMotor estadoActual
      -List~EntidadVideojuego~ entidades
      -EntidadVideojuego jugador
      -int puntuacion
      +cambiarEstado(EstadoMotor)
      +registrarJugador(EntidadVideojuego)
      +agregarEntidad(EntidadVideojuego)
      +eliminarEntidad(EntidadVideojuego)
      +actualizar()
      +quickSave() String
      +procesarComando(String)
      +desplazarJugador(String)
    }
    class EntidadVideojuego {
      -String nombre
      -String tipo
      -int x
      -int y
      -int w
      -int h
      -int vida
      -String imagen
      +actualizar()
      +actualizarComportamientoIA(EntidadVideojuego)
      +colisionaCon(EntidadVideojuego) boolean
      +recibirDanio(int)
    }
    class GestorEntradas {
      -MotorJuego motor
      +enviarComando(String)
      +mover(String)
      +accion()
    }
    class Main {
      +main(String[])
    }
    class EstadoMotor {
      <<enumeration>>
    }
    MotorJuego "1" o-- "*" EntidadVideojuego : contiene
    MotorJuego --> EstadoMotor
    Main --> MotorJuego
    GestorEntradas --> MotorJuego
```

## Diagrama Casos de Uso (Mermaid)
```mermaid
usecaseDiagram
    actor Jugador
    Jugador --> (Iniciar partida)
    Jugador --> (Pausar / Reanudar)
    Jugador --> (Mover jugador)
    Jugador --> (Quick Save)
    Jugador --> (Recibir daño / Colisión)
```

## Especificación de Casos de Uso

Campo	Descripción
Nombre	CU-01 Iniciar Partida
Objetivo	Permitir al jugador iniciar una sesión de juego desde el menú.
Actor Principal	Jugador
Precondiciones	Estado del motor = MENU.
Flujo Principal	1) Jugador envía "INICIAR". 2) Motor cambia estado a JUGANDO. 3) Bucle actualiza entidades periódicamente.
Flujos Alternativos	Comando ignorado si ya está JUGANDO; si GAME_OVER requiere volver a MENU.
Postcondiciones	Estado = JUGANDO; bucle activo.
Reglas de Negocio	No iniciar si ya hay una partida en curso.

Campo	Descripción
Nombre	CU-02 Recolectar Premio / Colisión
Objetivo	Detectar colisiones y aplicar consecuencias (vida/puntos/eliminación).
Actor Principal	Jugador
Precondiciones	Partida en curso; entidades posicionadas.
Flujo Principal	1) Bucle llama actualizar(). 2) Motor comprueba colisiones rectangulares entre jugador y entidades. 3) Si PREMIO -> sumar puntos y eliminar; ENEMIGO -> restar vida y eliminar enemigo.
Flujos Alternativos	Si jugador tiene escudo (no implementado) consumir derecho en lugar de vida.
Postcondiciones	Entidad eliminada si recolectada; vida/puntuación actualizada.
Reglas de Negocio	Colisión por solapamiento (x,y,w,h).

## Bitácora del uso de IA (transparente)
- Herramienta: ChatGPT + instrucciones propias (alias GitHub Copilot).
- Rol: asistencia en generación de código Java, README y diagramas.

Prompts exactos usados (ejemplos):
1) "Genera EntidadVideojuego.java con colisión, IA enemiga (patrullar, perseguir, atacar) y getters/setters."
2) "Implementa MotorJuego.quickSave() que serialice estado a JSON y procesar comandos INICIAR/PAUSAR/REANUDAR/GAME_OVER/QUICKSAVE/ARRIBA/ABAJO/IZQUIERDA/DERECHA."

Control de errores de la IA:
- La IA propuso inicialmente demasiadas clases; corregí solicitando consolidar en una sola EntidadVideojuego para respetar la restricción de máximo 6 clases.
- También ajusté la IA generada para evitar dependencias externas y mantener la ejecución por consola.

Reflexión crítica:
- Ventajas: velocidad de scaffolding, generación de documentación base y patrones repetitivos.
- Peligros: sobregeneración de código, falta de comprobaciones lógicas y necesidad de revisión humana.

## Git/GitHub — flujo recomendado y commits
- Ramas: main, develop, feature/motor-core, feature/avanzadas, feature/documentacion
- Ejemplos de mensajes (Conventional Commits):
  - feat(motor-core): add core classes
  - feat(avanzadas): add quickSave and collision detection
  - docs(readme): add UML and AI log

Pasos resumidos para subir cambios:
1) git checkout -b develop
2) git push -u origin develop
3) git checkout -b feature/motor-core
4) git add -A
5) git commit -m "feat(motor-core): add core classes (Main, MotorJuego, EntidadVideojuego, GestorEntradas, EstadoMotor)"
6) git push -u origin feature/motor-core

## Ejecutar localmente
Compilar y ejecutar con javac/java:
```powershell
$files = Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out com.arcade.motor.Main
```

---
Generado siguiendo las restricciones del enunciado.
