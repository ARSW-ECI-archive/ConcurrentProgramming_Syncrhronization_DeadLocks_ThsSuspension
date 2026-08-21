
## Escuela Colombiana de Ingeniería
### Arquitecturas de Software – ARSW

## Integrantes Laboratorio 2

- Samuel Castelblanco (encargado de parte II)
- Ángela Gómez  (encargada de parte I)
---

#### Ejercicio – programación concurrente, condiciones de carrera y sincronización de hilos. EJERCICIO INDIVIDUAL O EN PAREJAS.

##### Parte I – Antes de terminar la clase.

Control de hilos con wait/notify. Productor/consumidor.

1. Revise el funcionamiento del programa y ejecútelo. Mientras esto ocurren, ejecute jVisualVM y revise el consumo de CPU del proceso correspondiente. A qué se debe este consumo?, cual es la clase responsable?
2. Haga los ajustes necesarios para que la solución use más eficientemente la CPU, teniendo en cuenta que -por ahora- la producción es lenta y el consumo es rápido. Verifique con JVisualVM que el consumo de CPU se reduzca.
3. Haga que ahora el productor produzca muy rápido, y el consumidor consuma lento. Teniendo en cuenta que el productor conoce un límite de Stock (cuantos elementos debería tener, a lo sumo en la cola), haga que dicho límite se respete. Revise el API de la colección usada como cola para ver cómo garantizar que dicho límite no se supere. Verifique que, al poner un límite pequeño para el 'stock', no haya consumo alto de CPU ni errores.


##### Parte II. – Antes de terminar la clase.

Teniendo en cuenta los conceptos vistos de condición de carrera y sincronización, haga una nueva versión -más eficiente- del ejercicio anterior (el buscador de listas negras). En la versión actual, cada hilo se encarga de revisar el host en la totalidad del subconjunto de servidores que le corresponde, de manera que en conjunto se están explorando la totalidad de servidores. Teniendo esto en cuenta, haga que:

- La búsqueda distribuida se detenga (deje de buscar en las listas negras restantes) y retorne la respuesta apenas, en su conjunto, los hilos hayan detectado el número de ocurrencias requerido que determina si un host es confiable o no (_BLACK_LIST_ALARM_COUNT_).
- Lo anterior, garantizando que no se den condiciones de carrera.

##### Parte III. – Avance para el martes, antes de clase.

Sincronización y Dead-Locks.

![](http://files.explosm.net/comics/Matt/Bummed-forever.png)

1. Revise el programa “highlander-simulator”, dispuesto en el paquete edu.eci.arsw.highlandersim. Este es un juego en el que:

	* Se tienen N jugadores inmortales.
	* Cada jugador conoce a los N-1 jugador restantes.
	* Cada jugador, permanentemente, ataca a algún otro inmortal. El que primero ataca le resta M puntos de vida a su contrincante, y aumenta en esta misma cantidad sus propios puntos de vida.
	* El juego podría nunca tener un único ganador. Lo más probable es que al final sólo queden dos, peleando indefinidamente quitando y sumando puntos de vida.

2. Revise el código e identifique cómo se implemento la funcionalidad antes indicada. Dada la intención del juego, un invariante debería ser que la sumatoria de los puntos de vida de todos los jugadores siempre sea el mismo(claro está, en un instante de tiempo en el que no esté en proceso una operación de incremento/reducción de tiempo). Para este caso, para N jugadores, cual debería ser este valor?.

3. Ejecute la aplicación y verifique cómo funcionan las opción ‘pause and check’. Se cumple el invariante?.

4. Una primera hipótesis para que se presente la condición de carrera para dicha función (pause and check), es que el programa consulta la lista cuyos valores va a imprimir, a la vez que otros hilos modifican sus valores. Para corregir esto, haga lo que sea necesario para que efectivamente, antes de imprimir los resultados actuales, se pausen todos los demás hilos. Adicionalmente, implemente la opción ‘resume’.

5. Verifique nuevamente el funcionamiento (haga clic muchas veces en el botón). Se cumple o no el invariante?.

6. Identifique posibles regiones críticas en lo que respecta a la pelea de los inmortales. Implemente una estrategia de bloqueo que evite las condiciones de carrera. Recuerde que si usted requiere usar dos o más ‘locks’ simultáneamente, puede usar bloques sincronizados anidados:

	```java
	synchronized(locka){
		synchronized(lockb){
			…
		}
	}
	```

7. Tras implementar su estrategia, ponga a correr su programa, y ponga atención a si éste se llega a detener. Si es así, use los programas jps y jstack para identificar por qué el programa se detuvo.

8. Plantee una estrategia para corregir el problema antes identificado (puede revisar de nuevo las páginas 206 y 207 de _Java Concurrency in Practice_).

9. Una vez corregido el problema, rectifique que el programa siga funcionando de manera consistente cuando se ejecutan 100, 1000 o 10000 inmortales. Si en estos casos grandes se empieza a incumplir de nuevo el invariante, debe analizar lo realizado en el paso 4.

10. Un elemento molesto para la simulación es que en cierto punto de la misma hay pocos 'inmortales' vivos realizando peleas fallidas con 'inmortales' ya muertos. Es necesario ir suprimiendo los inmortales muertos de la simulación a medida que van muriendo. Para esto:
	* Analizando el esquema de funcionamiento de la simulación, esto podría crear una condición de carrera? Implemente la funcionalidad, ejecute la simulación y observe qué problema se presenta cuando hay muchos 'inmortales' en la misma. Escriba sus conclusiones al respecto en el archivo RESPUESTAS.txt.
	* Corrija el problema anterior __SIN hacer uso de sincronización__, pues volver secuencial el acceso a la lista compartida de inmortales haría extremadamente lenta la simulación.

11. Para finalizar, implemente la opción STOP.

<!--
### Criterios de evaluación

1. Parte I.
	* Funcional: La simulación de producción/consumidor se ejecuta eficientemente (sin esperas activas).

2. Parte II. (Retomando el laboratorio 1)
	* Se modificó el ejercicio anterior para que los hilos llevaran conjuntamente (compartido) el número de ocurrencias encontradas, y se finalizaran y retornaran el valor en cuanto dicho número de ocurrencias fuera el esperado.
	* Se garantiza que no se den condiciones de carrera modificando el acceso concurrente al valor compartido (número de ocurrencias).


2. Parte III.
	* Diseño:
		- Coordinación de hilos:
			* Para pausar la pelea, se debe lograr que el hilo principal induzca a los otros a que se suspendan a sí mismos. Se debe también tener en cuenta que sólo se debe mostrar la sumatoria de los puntos de vida cuando se asegure que todos los hilos han sido suspendidos.
			* Si para lo anterior se recorre a todo el conjunto de hilos para ver su estado, se evalúa como R, por ser muy ineficiente.
			* Si para lo anterior los hilos manipulan un contador concurrentemente, pero lo hacen sin tener en cuenta que el incremento de un contador no es una operación atómica -es decir, que puede causar una condición de carrera- , se evalúa como R. En este caso se debería sincronizar el acceso, o usar tipos atómicos como AtomicInteger).

		- Consistencia ante la concurrencia
			* Para garantizar la consistencia en la pelea entre dos inmortales, se debe sincronizar el acceso a cualquier otra pelea que involucre a uno, al otro, o a los dos simultáneamente:
			* En los bloques anidados de sincronización requeridos para lo anterior, se debe garantizar que si los mismos locks son usados en dos peleas simultánemante, éstos será usados en el mismo orden para evitar deadlocks.
			* En caso de sincronizar el acceso a la pelea con un LOCK común, se evaluará como M, pues esto hace secuencial todas las peleas.
			* La lista de inmortales debe reducirse en la medida que éstos mueran, pero esta operación debe realizarse SIN sincronización, sino haciendo uso de una colección concurrente (no bloqueante).

	

	* Funcionalidad:
		* Se cumple con el invariante al usar la aplicación con 10, 100 o 1000 hilos.
		* La aplicación puede reanudar y finalizar(stop) su ejecución.
		
		-->

<a rel="license" href="http://creativecommons.org/licenses/by-nc/4.0/"><img alt="Creative Commons License" style="border-width:0" src="https://i.creativecommons.org/l/by-nc/4.0/88x31.png" /></a><br />Este contenido hace parte del curso Arquitecturas de Software del programa de Ingeniería de Sistemas de la Escuela Colombiana de Ingeniería, y está licenciado como <a rel="license" href="http://creativecommons.org/licenses/by-nc/4.0/">Creative Commons Attribution-NonCommercial 4.0 International License</a>.


# RESPUESTAS AL LAB

## Parte I — Productor/Consumidor

### Punto 1

El consumo alto de CPU se debe a que el consumidor usa espera activa: el método `run()` de `Consumer` hace un `while(true)` consultando todo el tiempo `queue.size() > 0`, sin bloquearse nunca. Como la producción es lenta, la cola casi siempre está vacía y el consumidor se pasa el tiempo gastando CPU en un bucle vacío. La clase responsable es `Consumer`.

Capturas de jVisualVM:

![alt text](image.png)

![alt text](image-1.png)

### Punto 2

Se cambió la espera activa por una espera pasiva: el consumidor ahora usa `queue.take()`, que bloquea el hilo hasta que haya un elemento. Con eso el consumo de CPU baja a casi 0% y el consumidor pasa de estar siempre en RUNNABLE a quedar en WAITING esperando.

```java
int elem = queue.take();  // se bloquea si la cola está vacía
```

![alt text](image-2.png)

![alt text](image-3.png)

### Punto 3

Se hizo que el productor produzca rápido (sin sleep) y el consumidor consuma lento (con sleep). Para respetar el límite de stock se usó una cola acotada (`LinkedBlockingQueue<>(stockLimit)`) y el productor usa `put()`, que se bloquea cuando la cola está llena. Con un límite pequeño no hay consumo alto de CPU ni errores.

```java
queue.put(dataSeed);      // se bloquea si la cola está llena
int elem = queue.take();  // se bloquea si la cola está vacía
Thread.sleep(1000);       // consumidor lento
```

![alt text](image-4.png)

![alt text](image-5.png)

## Parte II — Buscador de listas negras

Antes, cada hilo revisaba todo su subconjunto y el hilo principal esperaba a que todos terminaran, así que siempre se revisaban los 80.000 servidores aunque ya se hubieran encontrado las 5 ocurrencias. Se cambió para que todos los hilos compartan un contador (`AtomicInteger`): cuando entre todos llegan a 5, la búsqueda se detiene.

```java
for (int i = startRange; i < endRange && occurrencesCount.get() < alarmCount; i++) {
    if (skds.isInBlackListServer(i, ipaddress)) {
        occurrencesCount.incrementAndGet();
    }
}
```

Con la IP `202.24.34.55` la búsqueda se detuvo tras revisar solo 8.029 de 80.000 servidores. Con una IP limpia se revisan todos, porque no se alcanza el umbral. Usar `AtomicInteger` evita condiciones de carrera sobre el contador.


## Parte III — Highlander Simulator

### Puntos 1 y 2

El juego tiene N inmortales, cada uno con 100 de vida, que se atacan entre sí. Cada pelea le quita 10 puntos a uno y se los da al otro, así que la vida total de todos debería mantenerse constante: **N × 100** (300 para 3 inmortales).

### Punto 3

No se cumple. Con "Pause and check" el Health sum cambia (290, 310, 320...) en vez de dar siempre 300. Pasa porque el botón lee la vida mientras los demás hilos siguen peleando, y además la pelea no está sincronizada (se pierden actualizaciones).

![alt text](image-6.png)

![alt text](image-7.png)

### Puntos 4 y 5

Se implementó pausa y resume con la clase `PauseControl`: cada inmortal se suspende a sí mismo cuando se pide pausa, y el hilo principal espera a que todos estén detenidos antes de mostrar el total. Resume los vuelve a activar.

![alt text](image-8.png)

### Punto 6

Se sincronizó la pelea tomando los locks de ambos inmortales siempre en el mismo orden (según `System.identityHashCode`), para evitar condiciones de carrera y deadlock. Con esto la suma vuelve a ser exactamente N × 100.

### Puntos 7, 8 y 9

No se presentaron deadlocks, así que los pasos 7 y 8 no hicieron falta. El programa funciona de forma consistente con 100 y 1000 inmortales, manteniendo el invariante.

![alt text](image-9.png)

![alt text](image-10.png)

### Punto 10

Se reemplazó la `LinkedList` por una `CopyOnWriteArrayList` para ir quitando los inmortales muertos de la lista sin sincronizarla (sincronizarla haría todo demasiado lento). Las conclusiones están en `RESPUESTAS.txt`.

### Punto 11

Se implementó el botón STOP: se usa un flag que los inmortales revisan en cada vuelta y, cuando se activa, terminan su ejecución.
