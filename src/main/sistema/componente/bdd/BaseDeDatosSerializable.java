package sistema.componente.bdd;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;

public abstract class BaseDeDatosSerializable<T extends Serializable> implements BaseDeDatos<String, T> {
    /** Ruta del directorio donde se guardarán los archivos de la base de datos. */
    protected final String url;
    
    /** Nombre del archivo de la base de datos (sin extensión). */
    protected final String nombreBD;
    
    /** 
     * Almacenamiento en memoria de los registros. 
     * Se utiliza ConcurrentHashMap para permitir accesos concurrentes seguros. 
     */
    protected Map<String, T> registros;

    /**
     * Construye e inicializa la base de datos.
     * Crea los directorios necesarios y carga los datos existentes desde el disco,
     * o crea un nuevo archivo si no existe.
     *
     * @param url      Directorio base para la base de datos.
     * @param nombreBD Nombre lógico de la base de datos.
     * @throws IOException Si ocurre un error al crear los directorios o leer el archivo.
     */
    public BaseDeDatosSerializable(String url, String nombreBD) throws IOException {
        this.url = url;
        this.nombreBD = nombreBD;
        this.registros = new ConcurrentHashMap<>();
        inicializarAlmacenamiento();
    }

    /**
     * Método abstracto que las subclases deben implementar para definir 
     * cómo extraer el identificador único (clave primaria) de una entidad.
     *
     * @param entidad La entidad de la cual extraer el ID.
     * @return El identificador único en formato String.
     */
    protected abstract String extraerId(T entidad);

    /**
     * Construye la ruta completa hacia el archivo físico de la base de datos.
     *
     * @return Objeto Path con la ruta del archivo .db.
     */
    private Path obtenerRutaArchivo() {
        return Paths.get(url, nombreBD + ".db");
    }

    /**
     * Inicializa el sistema de almacenamiento físico. 
     * Crea el directorio si no existe y determina si debe cargar datos previos
     * o crear un archivo nuevo en blanco.
     *
     * @throws IOException Si hay problemas de permisos o de lectura/escritura.
     */
    private void inicializarAlmacenamiento() throws IOException {
        Path directorio = Paths.get(url);
        if (!Files.exists(directorio)) {
            Files.createDirectories(directorio);
        }
        if (Files.exists(obtenerRutaArchivo())) {
            cargarDesdeDisco();
        } else {
            persistirEnDisco();
        }
    }

    @Override 
    public void guardar(T entidad) throws IOException {
        String id = extraerId(entidad);
        registros.put(id, entidad);
        persistirEnDisco();
    }

    @Override 
    public Optional<T> obtenerPorId(String id) {
        return Optional.ofNullable(registros.get(id));
    }

    @Override 
    public boolean eliminar(String id) throws IOException {
        if (registros.remove(id) != null) {
            persistirEnDisco();
            return true;
        }
        return false;
    }

    @Override 
    public void actualizar(String id, T entidad) throws IOException{
        if (!existe(id)) {
            return;
        }
        registros.put(id, entidad);
        persistirEnDisco();
    }

    @Override 
    public List<T> obtenerTodos() {
        return new ArrayList<>(registros.values());
    }

    @Override 
    public boolean existe(String id) {
        return registros.containsKey(id);
    }

    @Override 
    public int elementos() {
        return registros.size();
    }

    /**
     * Guarda el mapa de registros completo en un archivo binario en el disco.
     * Es un método sincronizado para evitar que múltiples hilos escriban al mismo tiempo.
     *
     * @throws IOException Si ocurre un error de entrada/salida.
     */
    private synchronized void persistirEnDisco() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(obtenerRutaArchivo().toFile()))) {
            out.writeObject(registros);
        }
    }

    /**
     * Carga el mapa de registros desde el archivo binario en el disco hacia la memoria.
     *
     * @throws IOException Si ocurre un error de lectura o el archivo está corrupto.
     */
    @SuppressWarnings("unchecked")
    private synchronized void cargarDesdeDisco() throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(obtenerRutaArchivo().toFile()))) {
            Map<String, T> datosLeidos = (Map<String, T>) in.readObject();
            this.registros = new ConcurrentHashMap<>(datosLeidos);
        } catch (ClassNotFoundException e) {
            throw new IOException("Error de compatibilidad al leer la base de datos: " + nombreBD, e);
        }
    }
}