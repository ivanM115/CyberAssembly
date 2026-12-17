# CyberAssembly

Simulación multihilo en Java de la línea de montaje de coches eléctricos de CyberAssembly.

Los robots cogen baterías de la cinta, sueldan en las estaciones y firman el certificado de calidad. Los AGV van cargando baterías en la cinta, y el supervisor puede parar a los robots si hay una alerta de sobrecalentamiento.

## Estructura

```
src/
 ├── app/MainApp.java                 pide los parámetros, crea y arranca los hilos, join() y resumen final
 ├── model/CentralSoldadura.java      estaciones de soldadura  -> Semaphore contador + synchronized
 ├── model/TaulerRegistre.java        tablero de certificados  -> Semaphore(1) (mutex)
 ├── model/CintaTransportadora.java   cinta de baterías        -> ReentrantLock + Condition
 ├── model/SupervisorCentral.java     alerta de emergencia     -> synchronized + wait()/notifyAll()
 ├── tasks/RobotTask.java             robot (consumidor)
 ├── tasks/AGVTask.java               AGV (productor)
 ├── tasks/SensorAvariesTask.java     sensor de averías (hilo demonio)
 ├── tasks/TecnicManteniment.java     técnico que repara las estaciones
 └── view/DashboardTask.java          dashboard por consola
```

## Mecanismos de sincronización

| Recurso | Mecanismo |
|---|---|
| Estaciones de soldadura | `Semaphore(N)` para el aforo y `synchronized` para elegir la estación del array |
| Tablero de registro | `Semaphore(1)` |
| Cinta transportadora | `ReentrantLock` con las condiciones `cintaNoPlena` y `cintaNoBuida` |
| Parada de emergencia | monitor `synchronized` con `wait()` dentro de un `while` y `notifyAll()` |

## Opción extra: B (averías)

- `SensorAvariesTask` es un hilo demonio (`setDaemon(true)`) que cada pocos segundos avería una estación libre. Para que ningún robot entre en ella, la avería se queda un permiso del semáforo con `tryAcquire()`.
- `TecnicManteniment` busca estaciones averiadas, las repara y devuelve el permiso con `release()`.

## Cómo ejecutarlo

Desde la carpeta del proyecto:

```
javac -d out src/model/*.java src/tasks/*.java src/view/*.java src/app/*.java
java -cp out app.MainApp
```

También se puede abrir con cualquier IDE y ejecutar `app.MainApp`. Al arrancar pide los parámetros (si se pulsa Enter se usa el valor por defecto).
