package sistema.componente;

public interface MonitorSistema {

    void reportarFallo(Componente origen, String detalle, Exception error);

}
