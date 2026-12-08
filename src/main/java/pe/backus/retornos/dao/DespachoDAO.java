package pe.backus.retornos.dao;

import pe.backus.retornos.model.Despacho;
import java.sql.Connection;
import java.sql.SQLException;

/** DAO de Despacho y DetalleDespacho (CU07). */
public interface DespachoDAO {
    /** Inserta cabecera y detalle; devuelve el id del detalle insertado. */
    int insertar(Connection c, Despacho d, String referenciaUnica) throws SQLException;
}
