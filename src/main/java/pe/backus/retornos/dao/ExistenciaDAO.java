package pe.backus.retornos.dao;

import pe.backus.retornos.model.Existencia;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** DAO de Existencia (CU06, CU08). Los métodos con Connection participan en una transacción. */
public interface ExistenciaDAO {
    List<Existencia> listarPorCentro(int idCentro);
    Optional<Existencia> bloquearPorCentroArticulo(Connection c, int idCentro, int idArticulo) throws SQLException;
    void actualizarSaldos(Connection c, int idExistencia, int disponible, int merma) throws SQLException;
    void actualizarUmbrales(Connection c, int idExistencia, int critico, int preventivo) throws SQLException;
}
