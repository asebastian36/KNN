# KNNRecommender – Sistema de Recomendación con K-Nearest Neighbors

## Descripción General

Este proyecto implementa un sistema de recomendación de películas basado en el algoritmo K-Nearest Neighbors (KNN).
El programa genera un conjunto de datos sintético (dataset) con calificaciones aleatorias de películas y, a partir de las calificaciones ingresadas por el usuario, encuentra los K registros más cercanos en el dataset para generar recomendaciones de películas según el género predominante.

---

## Fundamento del Algoritmo KNN

El algoritmo K-Nearest Neighbors es un método de aprendizaje supervisado que se basa en la similitud entre instancias.
Dado un nuevo dato (por ejemplo, las calificaciones del usuario), el algoritmo:

1. Calcula la distancia entre ese dato y todos los registros existentes en el conjunto de datos.
2. Selecciona los K vecinos más cercanos (aquellos con menor distancia).
3. Utiliza la información de esos vecinos para inferir o recomendar un resultado.

En este proyecto, el algoritmo se utiliza para recomendar películas basadas en la similitud entre las calificaciones del usuario y las calificaciones de registros previos en el dataset.

---

## Flujo General del Programa

1. Generar dataset aleatorio de 500 registros, cada uno con calificaciones y un género asociado.
2. Guardar el dataset en un archivo CSV llamado `dataset.csv`.
3. Visualizar los primeros registros generados para mostrar la estructura del conjunto de datos.
4. Solicitar calificaciones al usuario sobre 5 películas fijas.
5. Solicitar el valor de K (cantidad de vecinos a considerar).
6. Calcular la distancia euclidiana entre las calificaciones del usuario y las de cada registro del dataset.
7. Seleccionar los K vecinos más cercanos usando una estructura de prioridad.
8. Recomendar películas en función de los géneros de los vecinos más cercanos.

---

## Estructura de Datos

### Clase `Registro`

Representa cada registro del dataset, con:

* `int[] calificaciones`: arreglo de 5 calificaciones (1 a 10).
* `String genero`: género asociado al registro.

### Clase `RegistroDistancia`

Estructura auxiliar que asocia:

* `Registro registro`: el registro en cuestión.
* `double distancia`: distancia calculada entre el usuario y el registro.

Se utiliza para ordenar los registros por su similitud respecto al usuario.

---

## Implementación del Algoritmo

### Generación del Dataset (`generarDataset`)

Se crean 500 registros, asignando a cada uno calificaciones aleatorias y un género seleccionado al azar:

```java
for (int i = 0; i < NUM_REGISTROS; i++) {
    int[] califs = new int[5];
    for (int j = 0; j < 5; j++) {
        califs[j] = rand.nextInt(10) + 1;
    }
    String genero = GENEROS[rand.nextInt(GENEROS.length)];
    dataset.add(new Registro(califs, genero));
}
```

---

### Cálculo de Distancia Euclidiana (`calcularDistancia`)

Se calcula la distancia entre dos vectores de calificaciones (las del usuario y las de un registro).
Cuanto menor sea la distancia, mayor es la similitud entre el usuario y ese registro.

```java
private static double calcularDistancia(int[] a, int[] b) {
    double suma = 0;
    for (int i = 0; i < a.length; i++) {
        suma += Math.pow(a[i] - b[i], 2);
    }
    return Math.sqrt(suma);
}
```

---

### Selección de Vecinos Cercanos (`encontrarVecinosCercanos`)

Para determinar los K registros más cercanos, se usa una `PriorityQueue` (cola de prioridad).
Esta estructura mantiene los elementos ordenados por distancia, eliminando los más lejanos cuando la cola supera el tamaño K.

```java
PriorityQueue<RegistroDistancia> pq = new PriorityQueue<>(
    (a, b) -> Double.compare(b.distancia, a.distancia)
);

for (Registro r : dataset) {
    double dist = calcularDistancia(r.calificaciones, usuario);
    pq.offer(new RegistroDistancia(r, dist));
    if (pq.size() > k) {
        pq.poll();
    }
}
```

El resultado es una lista con los K vecinos más similares al usuario.

---

### Recomendación de Películas (`recomendarPeliculas`)

Cada registro del dataset pertenece a un género.
El sistema asocia cada género con una película recomendada mediante un mapa (`Map<String, String>`):

| Género  | Película Recomendada |
|---------|----------------------|
| Terror  | Actividad Paranormal |
| Acción  | Rápidos y Furiosos   |
| Drama   | El Pianista          |
| Romance | Diario de una Pasión |
| Comedia | ¿Qué pasó ayer?      |

A partir de los géneros de los vecinos cercanos, el programa muestra las recomendaciones sin repetirlas:

```java
for (Registro vecino : vecinos) {
    String recomendacion = RECOMENDACIONES.get(vecino.genero);
    if (recomendacionesUnicas.add(recomendacion)) {
        System.out.println("- " + recomendacion);
    }
}
```

---

## Ejemplo de Ejecución

```
Califique las siguientes películas (1-10):
El Resplandor: 9
Misión Imposible: 8
El Padrino: 10
Titanic: 6
Superbad: 5
Ingrese el valor de K: 3

Vecinos más cercanos:
Calificaciones: [8, 8, 9, 5, 6] - Género: Drama
Calificaciones: [9, 7, 10, 6, 4] - Género: Drama
Calificaciones: [8, 8, 9, 7, 5] - Género: Romance

Recomendaciones:
- El Pianista
- Diario de una Pasión
```

---

## Conceptos Clave

| Concepto                                  | Descripción                                                                                                                 |
|-------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------|
| KNN (K-Nearest Neighbors)                 | Método basado en similitud que usa distancia para encontrar los K vecinos más parecidos.                                    |
| Distancia Euclidiana                      | Métrica utilizada para medir la diferencia entre vectores de calificaciones.                                                |
| Dataset Sintético                         | Conjunto de datos generado aleatoriamente para simular preferencias.                                                        |
| K                                         | Número de vecinos considerados en la comparación. Un valor alto suaviza el resultado; un valor bajo lo hace más específico. |
| Estructura de Prioridad (`PriorityQueue`) | Permite conservar únicamente los K registros más cercanos al usuario.                                                       |

---

## Conclusión

El código demuestra cómo aplicar el algoritmo KNN en un contexto de recomendación de películas.
A través de la distancia euclidiana y la comparación con un dataset de registros simulados, el sistema identifica qué géneros son más cercanos a las preferencias del usuario y recomienda películas representativas de esos géneros.
Aunque se trabaja con datos aleatorios, el flujo del programa sigue el mismo principio que los sistemas de recomendación utilizados en plataformas reales.
