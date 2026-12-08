package pe.backus.retornos.dao;

import pe.backus.retornos.model.Semaforo;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** DAO de Alerta (CU09): una sola alerta abierta por existencia. */
public interface AlertaDAO {
    void sincronizar(Connection c, int idExistencia, Semaforo nivel) throws SQLException;
    List<Map<String, Object>> listarAbiertas(int idCentro);
}
