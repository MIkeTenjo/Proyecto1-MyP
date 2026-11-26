package sistema.componente;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import modelo.Oferta;
import modelo.Producto;
import sistema.componente.bdd.BaseDeDatos;
import sistema.componente.bdd.BaseDeDatosOfertasSerializable;

public class GestorOfertas implements Componente {
    private final String nombreComponente = "Gestor de Ofertas";
    private boolean activo;
    private MonitorSistema monitor;
    
    private BaseDeDatos<String, Oferta> bdOfertas;
    private HashMap<String, List<Oferta>> ofertas;
    private final String urlBD;
    private final String nombreBD;

    public GestorOfertas(String urlBD, String nombreBD) {
        this.urlBD = urlBD;
        this.nombreBD = nombreBD;
        this.ofertas = new HashMap<>();
    }

    @Override
    public String getNombre() { 
        return nombreComponente; 
    }

    @Override
    public void setMonitor(MonitorSistema monitor) { 
        this.monitor = monitor; 
    }

    @Override
    public void inicializar() {
        try {
            this.bdOfertas = new BaseDeDatosOfertasSerializable(urlBD, nombreBD);
            this.activo = true;
        } catch (Exception e) {
            reportarError("Fallo al inicializar base de datos de ofertas", e, true);
        }
    }

    @Override
    public void detener() { 
        this.activo = false; 
    }

    @Override
    public boolean estaActivo() { 
        return activo; 
    }

    private void reportarError(String detalle, Exception e, boolean apagar) {
        if (apagar) this.activo = false;
        if (monitor != null) monitor.reportarFallo(this, detalle, e);
    }
}
