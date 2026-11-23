package sistema.componente.bdd;

import java.io.IOException;
import modelo.Oferta;

public class BaseDeDatosOfertasSerializable extends BaseDeDatosSerializable<Oferta> {

    public BaseDeDatosOfertasSerializable(String url, String nombreBD) throws IOException {
        super(url, nombreBD);
    }

    @Override
    protected String extraerId(Oferta oferta) {
        return oferta.getIdOferta();
    }
}