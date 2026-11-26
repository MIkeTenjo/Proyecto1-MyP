public final class Color {

    // Constructor privado para evitar instanciar la clase de utilidad
    private Color() {}

    // ==========================================
    // RESET
    // ==========================================
    public static final String RESET = "\u001B[0m";

    // ==========================================
    // ESTILOS DE TEXTO
    // ==========================================
    public static final String NEGRITA   = "\u001B[1m";
    public static final String ATENUADO  = "\u001B[2m";
    public static final String CURSIVA   = "\u001B[3m";
    public static final String SUBRAYADO = "\u001B[4m";
    public static final String PARPADEO  = "\u001B[5m";
    public static final String INVERTIDO = "\u001B[7m"; // Intercambia color de texto y fondo
    public static final String OCULTO    = "\u001B[8m";
    public static final String TACHADO   = "\u001B[9m";

    // ==========================================
    // COLORES DE TEXTO (ESTÁNDAR)
    // ==========================================
    public static final String NEGRO    = "\u001B[30m";
    public static final String ROJO     = "\u001B[31m";
    public static final String VERDE    = "\u001B[32m";
    public static final String AMARILLO = "\u001B[33m";
    public static final String AZUL     = "\u001B[34m";
    public static final String MAGENTA  = "\u001B[35m";
    public static final String CIAN     = "\u001B[36m";
    public static final String BLANCO   = "\u001B[37m";

    // ==========================================
    // COLORES DE TEXTO (BRILLANTES / ALTA INTENSIDAD)
    // ==========================================
    public static final String GRIS              = "\u001B[90m";
    public static final String ROJO_BRILLANTE    = "\u001B[91m";
    public static final String VERDE_BRILLANTE   = "\u001B[92m";
    public static final String AMARILLO_BRILLANTE = "\u001B[93m";
    public static final String AZUL_BRILLANTE    = "\u001B[94m";
    public static final String MAGENTA_BRILLANTE = "\u001B[95m";
    public static final String CIAN_BRILLANTE    = "\u001B[96m";
    public static final String BLANCO_BRILLANTE  = "\u001B[97m";

    // ==========================================
    // COLORES DE FONDO (ESTÁNDAR)
    // ==========================================
    public static final String FONDO_NEGRO    = "\u001B[40m";
    public static final String FONDO_ROJO     = "\u001B[41m";
    public static final String FONDO_VERDE    = "\u001B[42m";
    public static final String FONDO_AMARILLO = "\u001B[43m";
    public static final String FONDO_AZUL     = "\u001B[44m";
    public static final String FONDO_MAGENTA  = "\u001B[45m";
    public static final String FONDO_CIAN     = "\u001B[46m";
    public static final String FONDO_BLANCO   = "\u001B[47m";

    // ==========================================
    // COLORES DE FONDO (BRILLANTES / ALTA INTENSIDAD)
    // ==========================================
    public static final String FONDO_GRIS               = "\u001B[100m";
    public static final String FONDO_ROJO_BRILLANTE     = "\u001B[101m";
    public static final String FONDO_VERDE_BRILLANTE    = "\u001B[102m";
    public static final String FONDO_AMARILLO_BRILLANTE = "\u001B[103m";
    public static final String FONDO_AZUL_BRILLANTE     = "\u001B[104m";
    public static final String FONDO_MAGENTA_BRILLANTE  = "\u001B[105m";
    public static final String FONDO_CIAN_BRILLANTE     = "\u001B[106m";
    public static final String FONDO_BLANCO_BRILLANTE   = "\u001B[107m";

    // ==========================================
    // COLORES PERSONALIZADOS (RGB 24-BIT Y 256 COLORES)
    // ==========================================
    public static String rgb(int r, int g, int b) {
        return String.format("\u001B[38;2;%d;%d;%dm", r, g, b);
    }

    public static String fondoRgb(int r, int g, int b) {
        return String.format("\u001B[48;2;%d;%d;%dm", r, g, b);
    }

    public static String color256(int codigo) {
        return String.format("\u001B[38;5;%dm", codigo);
    }

    public static String fondo256(int codigo) {
        return String.format("\u001B[48;5;%dm", codigo);
    }

    // ==========================================
    // MÉTODO PRINCIPAL DE APLICACIÓN
    // ==========================================
    public static String aplicar(String texto, String... estilos) {
        if (texto == null) return "";
        StringBuilder sb = new StringBuilder();
        for (String estilo : estilos) {
            if (estilo != null) {
                sb.append(estilo);
            }
        }
        return sb.append(texto).append(RESET).toString();
    }
}
