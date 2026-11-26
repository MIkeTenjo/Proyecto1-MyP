

public class Main {

    private static final int PUERTO_DEFECTO = 1099;

    public static void main(String[] args) {
        if (args.length == 0 || args.length > 2) {
            mostrarAyuda();
            return;
        }

        String modo = args[0].toLowerCase();
        int puerto = 0;
        if (args.length == 1) {
            puerto = PUERTO_DEFECTO;
        } else {
            try {
                puerto = Integer.parseInt(args[1]);
            } catch (IllegalArgumentException e) {
                System.err.println("Puerto ingresado invalido.");
                mostrarAyuda();
            }
        }

        switch (modo) {
            case "servidor":
                ejecutarServidor(puerto);
                break;

            case "cliente":
                ejecutarCliente(puerto);
                break;

            default:
                System.out.println(" Error: Opción no reconocida '" + args[0] + "'.\n");
                mostrarAyuda();
                break;
        }
    }

    private static void mostrarAyuda() {
        System.out.println("==================================================");
        System.out.println("         SISTEMA TIENDA VIRTUAL CHEEMSMART        ");
        System.out.println("==================================================");
        System.out.println("Debes especificar un modo de ejecución:\n");
        System.out.println("  1. Iniciar el Servidor CheemsMart:");
        System.out.println("     java Main servidor\n");
        System.out.println("  2. Iniciar la aplic:");
        System.out.println("     java Main cliente\n ");
        System.out.println("  3. Iniciar con un servidor especifico:");
        System.out.println("     java Main servidor(cliente) Número_puerto");
        System.out.println("==================================================");
    }

    private static void ejecutarServidor(int puerto) {
        String inicio = "Iniciando el Servidor. Espere...";
        System.out.println(Color.aplicar(inicio, Color.NEGRITA, Color.AZUL));
    }

    private static void ejecutarCliente(int puerto) {
        System.out.println(" Cliente " + puerto);
    }
}