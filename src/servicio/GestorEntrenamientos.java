package servicio;

import dao.SesionDAO;
import dao.SocioConsultaDAO;
import dao.SocioDAO;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;
import modelo.SesionEntrenamiento;
import modelo.Socio;

public class GestorEntrenamientos {

    /** Cola FIFO: las sesiones entran al final y salen en el orden en el que fueron entrando*/
    private final Queue<SesionEntrenamiento> colaSesiones;

    /** DAO es el encargado de guardar sesiones en MySQL y obtener las últimas de un socio */
    private final SesionDAO sesionDAO;

    /** DAO tambien es el encargadp de listar socios y sumar puntos/calorías en la base de datos */
    private final SocioConsultaDAO socioConsultaDAO;

    /** DAO luego se encarga de buscar socios por ID o nombre*/
    private final SocioDAO socioDAO;

    /**Creamos una nueva instancia para iniciar la cola vacía y los DAOs */
    public GestorEntrenamientos() {
        // LinkedList implementa Queue de forma sencilla para operaciones FIFO (offer / poll)
        this.colaSesiones = new LinkedList<>();
        this.sesionDAO = new SesionDAO();
        this.socioConsultaDAO = new SocioConsultaDAO();
        this.socioDAO = new SocioDAO();
    }

    /* Busca un socio específico verificando que su ID coincida exactamente */
    public Socio buscarSocioPorId(int idSocio) {
        // Paso 1: rechazar IDs no positivos antes de consultar la base de datos
        if (idSocio <= 0) {
            return null;
        }

        // Paso 2: busca coincidencias usando SocioDAO y filtrar por ID exacto
        List<Socio> encontrados = socioDAO.buscarSocio(String.valueOf(idSocio));
        for (Socio s : encontrados) {
            if (s.getIdSocio() == idSocio) {
                return s;
            }
        }
        return null;
    }

    /*Opción e: valida los datos de la sesión y las agrega a la cola en espera
     *
     * @param idSocio      ID del socio que realizará la sesión
     * @param idEntrenador ID del socio que actúa como entrenador
     * @param calorias     calorías o puntos a otorgar (mayor que 0)
     * @param fecha        fecha válida de la sesión
     */
    public boolean encolarSesion(int idSocio, int idEntrenador, int calorias, LocalDate fecha) {
        // Paso 1: valida que las calorías/puntos sean positivos y la fecha exista
        if (calorias <= 0) {
            System.out.println("Error: las calorías o puntos deben ser mayores a 0.");
            return false;
        }
        if (fecha == null) {
            System.out.println("Error: la fecha no es válida.");
            return false;
        }

        // Paso 2: evita que el socio y el entrenador sean la misma persona
        if (idSocio == idEntrenador) {
            System.out.println("Error: el socio y el entrenador/compañero deben ser distintos");
            return false;
        }

        // Paso 3: comprueba que ambos socios existan en el sistema
        Socio socio = buscarSocioPorId(idSocio);
        if (socio == null) {
            System.out.println("Error: no existe un socio con el ID " + idSocio + ".");
            return false;
        }

        Socio entrenador = buscarSocioPorId(idEntrenador);
        if (entrenador == null) {
            System.out.println("Error: no existe un entrenador/compañero con el ID " + idEntrenador + ".");
            return false;
        }

        // Paso 4: crea el objeto SesionEntrenamiento y lo mete al final de la cola
        SesionEntrenamiento nuevaSesion = new SesionEntrenamiento(socio, entrenador, calorias, fecha);
        colaSesiones.offer(nuevaSesion);
        System.out.println("Sesión agregada a la cola. Sesiones en espera: " + colaSesiones.size());
        return true;
    }

    /* Opción g: saca la siguiente sesión de la cola */
    public boolean ejecutarSiguienteSesion() {
        // Paso 1: verifica si hay sesiones esperando turno en la cola
        if (colaSesiones.isEmpty()) {
            System.out.println("No hay sesiones de entrenamiento en la cola.");
            return false;
        }

        // Paso 2: extrae la sesión más antigua de la cola (el primero que llegó sale primero)
        SesionEntrenamiento siguiente = colaSesiones.poll();

        // Paso 3: guarda la sesión ejecutada en la tabla sesion de MySQL
        boolean guardada = sesionDAO.registrarSesion(siguiente);
        if (!guardada) {
            System.out.println("No se pudo guardar la sesión en la base de datos.");
            return false;
        }

        // Paso 4: suma las calorías/puntos al socio en MySQL para que el ranking se actualice
        int idSocio = siguiente.getSocio().getIdSocio();
        int calorias = siguiente.getCalorias();
        boolean puntajeActualizado = socioConsultaDAO.sumarPuntaje(idSocio, calorias);
        if (!puntajeActualizado) {
            System.out.println("La sesión se guardó, pero no se pudo actualizar el puntaje del socio.");
            return false;
        }

        // Paso 5: sincroniza el puntaje en el objeto Socio en memoria y muestra una confirmación
        int nuevoPuntaje = siguiente.getSocio().getPuntajeAcumulado() + calorias;
        siguiente.getSocio().setPuntajeAcumulado(nuevoPuntaje);

        System.out.println("Sesión ejecutada con éxito:");
        System.out.println("  " + siguiente);
        System.out.println("  Puntaje actualizado de " + siguiente.getSocio().getNombre()
                + ": " + nuevoPuntaje + " puntos.");
        return true;
    }

    /*Opción d: recupera las últimas 5 sesiones de un socio en una pila */
    public void mostrarUltimasSesiones(int idSocio) {
        // Paso 1: verifica que el socio exista
        Socio socio = buscarSocioPorId(idSocio);
        if (socio == null) {
            System.out.println("Error: no existe un socio con el ID " + idSocio + ".");
            return;
        }

        // Paso 2: obtiene la pila con las últimas 5 sesiones (la más reciente está en el tope)
        Stack<SesionEntrenamiento> pila = sesionDAO.ultimasSesiones(idSocio);
        if (pila.isEmpty()) {
            System.out.println("El socio " + socio.getNombre() + " no tiene sesiones registradas.");
            return;
        }

        // Paso 3: desapila elemento por elemento para mostrar de la más nueva a la más vieja
        System.out.println("=== ÚLTIMAS " + pila.size() + " SESIONES DE "
                + socio.getNombre().toUpperCase() + " ===");
        int numero = 1;
        while (!pila.isEmpty()) {
            SesionEntrenamiento sesion = pila.pop();
            System.out.println(numero + ". " + sesion);
            numero++;
        }
    }

    /** Consulta cuántas sesiones permanecen en espera dentro de la cola*/
    public int getCantidadEnCola() {
        return colaSesiones.size();
    }
}