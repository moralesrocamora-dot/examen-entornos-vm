# Examen Entornos — Motor 2D (Temática: Shooter Espacial)

Breve: motor de juego 2D por consola (sin UI) que implementa loop, estados, entidades, colisiones, IA básica de enemigos y quicksave.

## Arquitectura y clases
- Main: simula inputs y bucle por consola.
- MotorJuego: gestor del estado (MENU,JUGANDO,PAUSA,GAME_OVER), coleccion de entidades, loop, colisiones y quicksave.
- EntidadVideojuego: modela jugador/enemigos/premios (x,y,w,h,nombre,tipo,vida,imagen) y comportamientos IA.
- GestorEntradas: procesa comandos simulados.
- EstadoMotor: enum de estados.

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
- Herramienta: ChatGPT + instrucciones propias (GitHub Copilot como alias).
- Prompts de ejemplo usados:
  1) "Genera EntidadVideojuego.java con colisión, IA enemiga (patrullar, perseguir, atacar) y getters/setters."
  2) "Implementa MotorJuego.quickSave() que serialice estado a JSON y procesar comandos INICIAR/PAUSAR/REANUDAR/GAME_OVER/QUICKSAVE/ARRIBA/ABAJO/IZQUIERDA/DERECHA."

- Error detectado de la IA: inicialmente propuso demasiadas clases. Corrección: consolidar en EntidadVideojuego genérica para respetar límite de clases.
- Reflexión breve: la IA acelera scaffolding pero requiere verificación manual para restricciones y lógica de negocio.

## Instrucciones Git y flujo recomendado (PowerShell)
1) Clona el repo:
   git clone https://github.com/moralesrocamora-dot/examen-entornos-vm.git
   cd examen-entornos-vm

2) Crear ramas:
   git checkout -b develop
   git push -u origin develop

3) feature/motor-core:
   git checkout -b feature/motor-core
   git add -A
   git commit -m "feat(motor-core): add core classes (Main, MotorJuego, EntidadVideojuego, GestorEntradas, EstadoMotor)"
   git push -u origin feature/motor-core

4) feature/avanzadas:
   git checkout develop
   git pull origin develop
   git checkout -b feature/avanzadas
   git commit --allow-empty -m "feat(avanzadas): collision detection, enemy AI and quickSave"
   git push -u origin feature/avanzadas

5) feature/documentacion:
   git checkout develop
   git checkout -b feature/documentacion
   git add README.md .gitignore
   git commit -m "docs(readme): add UML, use cases and AI log"
   git push -u origin feature/documentacion

6) Crear PRs feature/* -> develop y, tras revisión, merge develop -> main.

## Ejecutar localmente (javac)
Compilar y ejecutar:
```powershell
# desde la raíz del repo
$new = Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $new
java -cp out com.arcade.motor.Main
```
