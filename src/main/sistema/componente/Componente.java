package sistema.componente;

/**
 * Interfaz que define el comportamiento básico para cualquier componente del sistema.
 * Gestiona el ciclo de vida del componente, su estado de actividad y permite la integración 
 * con un sistema de monitoreo para el reporte de fallos.
 */
public interface Componente {

    /**
     * Obtiene el nombre identificador del componente.
     * 
     * @return El nombre representativo del componente.
     */
    String getNombre();

    /**
     * Inicializa el componente, preparándolo para su operación normal.
     * El método debe asignar recursos, arrancar procesos necesarios y cambiar el estado a activo.
     */
    void inicializar();

    /**
     * Detiene de manera segura la ejecución del componente.
     * Este método debe liberar recursos, cerrar conexiones y cambiar el estado a inactivo.
     */
    void detener();

    /**
     * Verifica si el componente se encuentra actualmente activo y en funcionamiento.
     * 
     * @return true si el componente está activo, false en caso contrario.
     */
    boolean estaActivo();

    /**
     * Establece el monitor del sistema al que este componente le reportará fallos.
     * 
     * @param monitor El monitor encargado de registrar o manejar los errores.
     */
    void setMonitor(MonitorSistema monitor);

}