package modelo;

/**
 * Socio del gimnasio, con su nivel y su puntaje acumulado.
 */
public class Socio {

    /** Id del socio (lo asigna la base de datos). */
    private int idSocio;

    /** Nombre del socio. */
    private String nombre;

    /** Nivel del socio: Principiante, Intermedio o Avanzado. */
    private String nivel;

    /** Puntos (calorías) acumulados en sus sesiones. */
    private int puntajeAcumulado;

    /** Constructor vacío; lo usan los DAO al leer datos de la base. */
    public Socio() {
    }

    /**
     * Crea un socio nuevo con puntaje 0; el id lo asigna la base de datos.
     *
     * @param nombre nombre del socio
     * @param nivel  nivel del socio
     */
    public Socio(String nombre, String nivel) {
        this.nombre = nombre;
        this.nivel = nivel;
        this.puntajeAcumulado = 0;
    }

    /** @return el id del socio */
    public int getIdSocio() {
        return idSocio;
    }

    /** @param idSocio el id del socio */
    public void setIdSocio(int idSocio) {
        this.idSocio = idSocio;
    }

    /** @return el nombre del socio */
    public String getNombre() {
        return nombre;
    }

    /** @param nombre el nombre del socio */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return el nivel del socio */
    public String getNivel() {
        return nivel;
    }

    /** @param nivel el nivel del socio */
    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    /** @return el puntaje acumulado del socio */
    public int getPuntajeAcumulado() {
        return puntajeAcumulado;
    }

    /** @param puntajeAcumulado el puntaje acumulado del socio */
    public void setPuntajeAcumulado(int puntajeAcumulado) {
        this.puntajeAcumulado = puntajeAcumulado;
    }
}