package pe.backus.retornos.dao;

import pe.backus.retornos.model.Catalogo;
import java.util.List;

/** DAO de catálogos maestros (CU03): centros, transportistas y artículos activos. */
public interface CatalogoDAO {
    List<Catalogo> listarCentros();
    List<Catalogo> listarTransportistas();
    List<Catalogo> listarArticulos();
}
