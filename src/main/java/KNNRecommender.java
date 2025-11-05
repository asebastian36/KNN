import java.util.*;
import java.io.*;

public class KNNRecommender {
    // Nombres de las películas fijas
    private static final String[] PELICULAS = {"El Resplandor", "Misión Imposible", "El Padrino", "Titanic", "Superbad"};
    private static final String[] GENEROS = {"Terror", "Acción", "Drama", "Romance", "Comedia"};

    // Constantes del programa
    private static final int NUM_REGISTROS = 500;
    private static final String FILENAME = "dataset.csv";

    // Mapa de recomendaciones por género
    private static final Map<String, String> RECOMENDACIONES = Map.of(
            "Terror", "Actividad Paranormal",
            "Acción", "Rápidos y Furiosos",
            "Drama", "El Pianista",
            "Romance", "Diario de una Pasión",
            "Comedia", "¿Qué pasó ayer?"
    );

    public static void main(String[] args) {
        List<Registro> dataset = generarDataset();
        guardarDataset(dataset);
        visualizarDataset(dataset); // Agregado para cumplir "visualizarse"

        Scanner scanner = new Scanner(System.in);
        int[] calificacionesUsuario = obtenerCalificacionesUsuario(scanner);
        // Se pasa NUM_REGISTROS para validar K
        int k = obtenerK(scanner);

        List<Registro> vecinos = encontrarVecinosCercanos(dataset, calificacionesUsuario, k);
        mostrarVecinos(vecinos);
        recomendarPeliculas(vecinos);
    }

    // Clase interna para representar cada registro
    static class Registro {
        int[] calificaciones;
        String genero;

        Registro(int[] califs, String gen) {
            this.calificaciones = califs;
            this.genero = gen;
        }
    }

    // Clase auxiliar para almacenar registros con su distancia
    static class RegistroDistancia {
        Registro registro;
        double distancia;

        RegistroDistancia(Registro r, double d) {
            this.registro = r;
            this.distancia = d;
        }
    }

    // Genera dataset aleatorio
    private static List<Registro> generarDataset() {
        List<Registro> dataset = new ArrayList<>();
        Random rand = new Random();

        // Usa la constante NUM_REGISTROS
        for (int i = 0; i < NUM_REGISTROS; i++) {
            int[] califs = new int[5];
            for (int j = 0; j < 5; j++) {
                califs[j] = rand.nextInt(10) + 1;
            }
            String genero = GENEROS[rand.nextInt(GENEROS.length)];
            dataset.add(new Registro(califs, genero));
        }
        return dataset;
    }

    // Guarda dataset en archivo CSV
    private static void guardarDataset(List<Registro> dataset) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILENAME))) {
            pw.println("Pelicula1,Pelicula2,Pelicula3,Pelicula4,Pelicula5,Genero");
            for (Registro r : dataset) {
                pw.printf("%d,%d,%d,%d,%d,%s%n",
                        r.calificaciones[0], r.calificaciones[1],
                        r.calificaciones[2], r.calificaciones[3],
                        r.calificaciones[4], r.genero);
            }
            System.out.println("Dataset guardado en " + FILENAME);
        } catch (IOException e) {
            System.err.println("Error guardando dataset: " + e.getMessage());
        }
    }

    // Visualiza los N primeros registros del dataset
    private static void visualizarDataset(List<Registro> dataset) {
        System.out.println("\n--- Visualizando primeros " + 10 + " registros ---");
        System.out.println("Películas: " + Arrays.toString(PELICULAS));
        for(int i = 0; i < 10 && i < dataset.size(); i++) {
            Registro r = dataset.get(i);
            System.out.printf("Registro %d: %s - Género: %s%n",
                    i + 1, Arrays.toString(r.calificaciones), r.genero);
        }
        System.out.println("----------------------------------------\n");
    }

    // Para leer enteros de forma segura
    private static int leerEntradaInt(Scanner scanner, String prompt, int max) {
        int valor;
        while (true) {
            try {
                System.out.print(prompt);
                valor = scanner.nextInt();
                if (valor >= 1 && valor <= max) {
                    break; // Valor válido, salimos del bucle
                } else {
                    System.out.printf("Error: Ingrese un número entre %d y %d.%n", 1, max);
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Ingrese solo números enteros.");
                scanner.next(); // Limpia el buffer del scanner
            }
        }
        return valor;
    }

    // Obtiene calificaciones del usuario
    private static int[] obtenerCalificacionesUsuario(Scanner scanner) {
        int[] califs = new int[5];
        System.out.println("Califique las siguientes películas (1-10):");
        for (int i = 0; i < PELICULAS.length; i++) {
            // Usa el helper de validación
            String prompt = PELICULAS[i] + ": ";
            califs[i] = leerEntradaInt(scanner, prompt, 10);
        }
        return califs;
    }

    private static int obtenerK(Scanner scanner) {
        // Usa el helper de validación
        return leerEntradaInt(scanner, "Ingrese el valor de K: ", KNNRecommender.NUM_REGISTROS);
    }

    // Calcula distancia euclidiana
    private static double calcularDistancia(int[] a, int[] b) {
        double suma = 0;
        for (int i = 0; i < a.length; i++) {
            suma += Math.pow(a[i] - b[i], 2);
        }
        return Math.sqrt(suma);
    }

    // Encuentra los K vecinos más cercanos
    private static List<Registro> encontrarVecinosCercanos(List<Registro> dataset, int[] usuario, int k) {
        PriorityQueue<RegistroDistancia> pq = new PriorityQueue<>(
                (a, b) -> Double.compare(b.distancia, a.distancia) // Orden descendente por distancia
        );

        for (Registro r : dataset) {
            double dist = calcularDistancia(r.calificaciones, usuario);
            pq.offer(new RegistroDistancia(r, dist));
            // Si la cola excede K, se elimina el mayor (el más lejano)
            if (pq.size() > k) {
                pq.poll();
            }
        }

        List<Registro> vecinos = new ArrayList<>();
        while (!pq.isEmpty()) {
            vecinos.addFirst(pq.poll().registro); // Agrega al inicio para ordenar de más cercano a más lejano
        }
        return vecinos;
    }

    // Muestra los vecinos encontrados
    private static void mostrarVecinos(List<Registro> vecinos) {
        System.out.println("\nVecinos más cercanos:");
        System.out.println("Películas: " + Arrays.toString(PELICULAS));
        for (Registro vecino : vecinos) {
            System.out.printf("Calificaciones: %s - Género: %s%n",
                    Arrays.toString(vecino.calificaciones), vecino.genero);
        }
    }

    // Genera recomendaciones basadas en los vecinos
    private static void recomendarPeliculas(List<Registro> vecinos) {
        System.out.println("\nRecomendaciones:");
        Set<String> recomendacionesUnicas = new HashSet<>();

        for (Registro vecino : vecinos) {
            String recomendacion = RECOMENDACIONES.get(vecino.genero);
            // .add() retorna true si el elemento no estaba en el set
            if (recomendacionesUnicas.add(recomendacion)) {
                System.out.println("- " + recomendacion);
            }
        }
    }
}