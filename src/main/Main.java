package main;

import dao.SocioConsultaDAO;
import dao.SocioDAO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import modelo.Ranking;
import modelo.Socio;
import servicio.GestorEntrenamientos;

/**
 * Clase principal del sistema del gimnasio: muestra el menú de consola (a-h)
 * y conecta cada opción con los DAO y con el gestor de sesiones.
 */
public class Main {

    /**
     * Punto de entrada del programa; repite el menú hasta que se elige la opción h.
     *
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        SocioDAO socioDAO = new SocioDAO();
        SocioConsultaDAO consultaDAO = new SocioConsultaDAO();
        GestorEntrenamientos gestor = new GestorEntrenamientos();

        boolean continuar = true;

        // Bucle principal del menú en consola
        while (continuar) {
            imprimirMenu(gestor.getCantidadEnCola());
            System.out.print("Elige una opción (a-h): ");
            String entrada = sc.nextLine().trim().toLowerCase();

            // try-catch para que el programa no se detenga ante errores inesperados
            try {
                switch (entrada) {
                    case "a":
                        registrarSocioMenu(sc, socioDAO);
                        break;
                    case "b":
                        mostrarSociosEnArregloMenu(consultaDAO);
                        break;
                    case "c":
                        buscarSocioMenu(sc, socioDAO);
                        break;
                    case "d":
                        mostrarHistorialMenu(sc, gestor);
                        break;
                    case "e":
                        crearSesionEnColaMenu(sc, gestor);
                        break;
                    case "f":
                        consultarRankingMenu(consultaDAO);
                        break;
                    case "g":
                        gestor.ejecutarSiguienteSesion();
                        break;
                    case "h":
                        continuar = false;
                        System.out.println("Saliendo del sistema...");
                        break;
                    default:
                        System.out.println("Opción inválida. Ingresa una letra de la 'a' a la 'h'.");
                        break;
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                System.out.println("Eliga otra opción.");
            }
        }

        // Al terminar, se cierra el Scanner
        sc.close();
    }

    /**
     * Muestra en la consola todas las opciones del menú principal.
     *
     * @param sesionesEnCola cantidad de sesiones que esperan en la cola
     */
    private static void imprimirMenu(int sesionesEnCola) {
        System.out.println("\n================ MENÚ GIMNASIO ================");
        System.out.println("a. Registrar socio");
        System.out.println("b. Mostrar socios");
        System.out.println("c. Buscar socio por nombre o ID");
        System.out.println("d. Mostrar historial de sesiones por socio");
        System.out.println("e. Crear sesión de entrenamiento");
        System.out.println("f. Consultar ranking general");
        System.out.println("g. Ejecutar siguiente sesión de entrenamiento (En cola: " + sesionesEnCola + ")");
        System.out.println("h. Salir");
        System.out.println("===============================================");
    }

    /**
     * Opción a: solicita nombre y nivel, valida longitud y formato, y después
     * guarda el socio en MySQL.
     *
     * @param sc       lector de la consola
     * @param socioDAO DAO que guarda socios en la base de datos
     */
    private static void registrarSocioMenu(Scanner sc, SocioDAO socioDAO) {
        // Paso 1: lee y valida que el nombre no esté vacío ni supere la longitud de la columna
        System.out.print("Nombre del socio: ");
        String nombre = sc.nextLine().trim();
        if (nombre.isEmpty()) {
            System.out.println("Error: el nombre no puede estar vacío.");
            return;
        }
        if (nombre.length() > 100) {
            System.out.println("Error: el nombre no puede exceder 100 caracteres.");
            return;
        }

        // Paso 2: lee y normaliza el nivel
        System.out.print("Nivel (Principiante/Intermedio/Avanzado): ");
        String nivel = sc.nextLine().trim();
        if (!nivel.matches("(?i)Principiante|Intermedio|Avanzado")) {
            System.out.println("Nivel inválido. Se asignará 'Principiante' por defecto.");
            nivel = "Principiante";
        } else {
            nivel = nivel.substring(0, 1).toUpperCase() + nivel.substring(1).toLowerCase();
        }

        // Paso 3: crea el socio con puntaje inicial 0 y lo registra mediante SocioDAO
        Socio nuevoSocio = new Socio(nombre, nivel);
        if (socioDAO.registrarSocio(nuevoSocio)) {
            System.out.println("Socio registrado con éxito en MySQL.");
        } else {
            System.out.println("No se pudo registrar el socio.");
        }
    }

    /**
     * Opción b: carga todos los socios en un arreglo tradicional ({@code Socio[]})
     * y después los imprime sin un orden específico.
     *
     * @param consultaDAO DAO que consulta los socios de la base de datos
     */
    private static void mostrarSociosEnArregloMenu(SocioConsultaDAO consultaDAO) {
        // Paso 1: obtiene los socios en un arreglo
        Socio[] socios = consultaDAO.obtenerArregloSocios();
        if (socios.length == 0) {
            System.out.println("No hay socios registrados.");
            return;
        }

        // Paso 2: recorre el arreglo con índice para mostrar cada socio
        System.out.println("=== SOCIOS REGISTRADOS (ARREGLO) ===");
        for (int i = 0; i < socios.length; i++) {
            Socio s = socios[i];
            System.out.println((i + 1) + ". ID: " + s.getIdSocio()
                    + " | Nombre: " + s.getNombre()
                    + " | Nivel: " + s.getNivel()
                    + " | Puntos: " + s.getPuntajeAcumulado());
        }
    }

    /**
     * Opción c: busca socios por ID numérico o por nombre.
     *
     * @param sc       lector de la consola
     * @param socioDAO DAO que busca socios en la base de datos
     */
    private static void buscarSocioMenu(Scanner sc, SocioDAO socioDAO) {
        // Paso 1: validar que el criterio de búsqueda no esté vacío
        System.out.print("Ingrese ID o Nombre a buscar: ");
        String criterio = sc.nextLine().trim();
        if (criterio.isEmpty()) {
            System.out.println("Error: debes ingresar un ID o nombre.");
            return;
        }

        // Paso 2: ejecuta la búsqueda y muestra los resultados si existen
        List<Socio> resultados = socioDAO.buscarSocio(criterio);
        if (resultados.isEmpty()) {
            System.out.println("No se encontraron resultados.");
        } else {
            System.out.println("=== RESULTADOS ===");
            for (Socio s : resultados) {
                System.out.println("ID: " + s.getIdSocio()
                        + " | Nombre: " + s.getNombre()
                        + " | Nivel: " + s.getNivel()
                        + " | Puntos: " + s.getPuntajeAcumulado());
            }
        }
    }

    /**
     * Opción d: solicita el ID del socio y muestra sus últimas 5 sesiones usando una pila.
     *
     * @param sc     lector de la consola
     * @param gestor gestor que administra la cola y el historial de sesiones
     */
    private static void mostrarHistorialMenu(Scanner sc, GestorEntrenamientos gestor) {
        int idSocio = leerEnteroPositivo(sc, "Ingrese el ID del socio: ");
        if (idSocio == -1) {
            return;
        }
        gestor.mostrarUltimasSesiones(idSocio);
    }

    /**
     * Opción e: pide los datos de la sesión, valida números positivos y fecha,
     * y luego envía la sesión a la cola de espera.
     *
     * @param sc     lector de la consola
     * @param gestor gestor que administra la cola de sesiones
     */
    private static void crearSesionEnColaMenu(Scanner sc, GestorEntrenamientos gestor) {
        // Paso 1: lee y valida ID del socio, ID del entrenador y calorías (> 0)
        int idSocio = leerEnteroPositivo(sc, "ID del socio que entrena: ");
        if (idSocio == -1) {
            return;
        }

        int idEntrenador = leerEnteroPositivo(sc, "ID del entrenador o compañero: ");
        if (idEntrenador == -1) {
            return;
        }

        int calorias = leerEnteroPositivo(sc, "Calorías / puntos obtenidos (número positivo): ");
        if (calorias == -1) {
            return;
        }

        // Paso 2: lee y valida la fecha en formato AAAA-MM-DD
        LocalDate fecha = leerFechaValida(sc, "Fecha de la sesión (AAAA-MM-DD, ej. 2026-11-29): ");
        if (fecha == null) {
            return;
        }

        // Paso 3: encola la sesión
        gestor.encolarSesion(idSocio, idEntrenador, calorias, fecha);
    }

    /**
     * Opción f: obtiene los socios actuales y muestra el ranking ordenado
     * de mayor a menor puntaje.
     *
     * @param consultaDAO DAO que consulta los socios de la base de datos
     */
    private static void consultarRankingMenu(SocioConsultaDAO consultaDAO) {
        List<Socio> socios = consultaDAO.listarSocios();
        Ranking.mostrar(Arrays.asList(socios.toArray(new Socio[0])));
    }

    /**
     * Solicita un número entero y valida que tenga formato numérico y sea mayor que 0.
     *
     * @param sc      lector de la consola
     * @param mensaje texto que se muestra al pedir el dato
     * @return el número ingresado, o -1 si el dato no es válido
     */
    private static int leerEnteroPositivo(Scanner sc, String mensaje) {
        System.out.print(mensaje);
        String texto = sc.nextLine().trim();
        try {
            int valor = Integer.parseInt(texto);
            if (valor <= 0) {
                System.out.println("Error: el número debe ser mayor que 0.");
                return -1;
            }
            return valor;
        } catch (NumberFormatException e) {
            // Captura letras, símbolos o decimales para evitar que el programa falle
            System.out.println("Error: debes ingresar un número entero válido.");
            return -1;
        }
    }

    /**
     * Solicita una fecha en formato AAAA-MM-DD y valida que exista en el calendario.
     *
     * @param sc      lector de la consola
     * @param mensaje texto que se muestra al pedir el dato
     * @return la fecha ingresada, o null si es inválida
     */
    private static LocalDate leerFechaValida(Scanner sc, String mensaje) {
        System.out.print(mensaje);
        String texto = sc.nextLine().trim();
        try {
            // LocalDate.parse valida días reales por mes y años bisiestos
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            System.out.println("Error: fecha inválida o formato incorrecto. Usa AAAA-MM-DD (ej. 2026-11-29).");
            return null;
        }
    }
}