package pe.backus.retornos.dao;

import pe.backus.retornos.model.Recepcion;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** DAO de Recepcion y DetalleRecepcion (CU04, CU05). */
public interface RecepcionDAO {
    boolean existeGuia(Connection c, String numeroGuia) throws SQLException;
    /** Inserta cabecera y detalle; devuelve el id del detalle insertado. */
    int insertar(Connection c, Recepcion r, String numeroRecepcion) throws SQLException;
    List<Map<String, Object>> listarRecientes(int idCentro, int limite);
    Map<String, Object> buscarPorNumero(String numeroRecepcion);
}
