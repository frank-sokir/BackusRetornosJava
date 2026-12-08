package pe.backus.retornos.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** DAO de Movimiento (RF12, CU10). Los movimientos solo se insertan, nunca se editan. */
public interface MovimientoDAO {
    void registrar(Connection c, int idExistencia, int idUsuario, Integer idDetRecepcion, Integer idDetDespacho,
                   String tipo, int variacion) throws SQLException;
    List<Map<String, Object>> reporte(int idCentro, LocalDate desde, LocalDate hasta);
}
