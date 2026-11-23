package modelo;

/**
 * Enumeración que representa los diferentes departamentos de productos disponibles en la tienda.
 * Cada departamento tiene un nombre y un código único asociado.
 * Departamento solo distingue los diferentes tipos de productos que se pueden encontrar en la tienda.
 */
public enum Departamento {

    ELECTRONICA("Electrónica", "01"),
    ROPA_Y_MODA("Ropa y Moda", "02"),
    CALZADO("Calzado", "03"),
    HOGAR_Y_MUEBLES("Hogar y Muebles", "04"),
    ALIMENTOS_Y_BEBIDAS("Alimentos y Bebidas", "05"),
    BELLEZA_Y_CUIDADO_PERSONAL("Belleza y Cuidado Personal", "06"),
    DEPORTES("Deportes", "07"),
    JUGUETERIA("Juguetería", "08"),
    AUTOMOTRIZ("Automotriz", "09"),
    PAPELERIA_Y_OFICINA("Papelería y Oficina", "10"),
    MASCOTAS("Mascotas", "11"),
    SALUD_Y_BIENESTAS("Salud y Bienestar", "12"),
    VIDEOJUEGOS("Videojuegos", "13"),
    LIBROS_Y_REVISTAS("Libros y Revistas", "14"),
    JARDINERIA("Jardinería", "15"),
    OTROS("Otros", "16");

    private final String nombre;

    private final String codigo;

    /**
     * Constructor privado para inicializar los atributos de cada departamento.
     * @param nombre El nombre del departamento.
     * @param codigo El código único del departamento.
     */
    private Departamento(String nombre, String codigo){
        this.nombre = nombre;
        this.codigo = codigo;
    }

    /**
     * Obtiene el nombre del departamento.
     * @return El nombre del departamento.
     */
    public String getNombre(){
        return nombre;
    }

    /**
     * Obtiene el código único del departamento.
     * @return El código único del departamento.
     */
    public String getCodigo() {
        return codigo;
    }

}
