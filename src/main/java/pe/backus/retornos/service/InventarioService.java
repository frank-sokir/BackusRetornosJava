package pe.backus.retornos.service;

import org.springframework.stereotype.Service;
import pe.backus.retornos.dao.*;
import pe.backus.retornos.model.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Capa de Aplicación: coordina los casos de uso CU04, CU06, CU07, CU08 y CU09.
 * Cada operación que modifica stock se ejecuta como una transacción ACID:
 * bloqueo FOR UPDATE, commit si todo sale bien y rollback ante cualquier error.
 */
@Service
public class InventarioService {
    private static final DateTimeFormatter COD = DateTimeFormatter.ofPattern("yyMMddHHmmss");

    private final DataSource ds;
    private final ExistenciaDAO existenciaDAO;
    private final RecepcionDAO recepcionDAO;
    private final DespachoDAO despachoDAO;
    private final MovimientoDAO movimientoDAO;
    private final AlertaDAO alertaDAO;

    public InventarioService(DataSource ds, ExistenciaDAO existenciaDAO, RecepcionDAO recepcionDAO,
                             DespachoDAO despachoDAO, MovimientoDAO movimientoDAO, AlertaDAO alertaDAO) {
        this.ds = ds;
        this.existenciaDAO = existenciaDAO;
        this.recepcionDAO = recepcionDAO;
        this.despachoDAO = despachoDAO;
        this.movimientoDAO = movimientoDAO;
        this.alertaDAO = alertaDAO;
    }

    /** Operación transaccional genérica. */
    private interface Operacion<T> { T ejecutar(Connection c) throws SQLException; }

    private <T> T enTransaccion(Operacion<T> op) {
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            try {
                T r = op.ejecutar(c);
                c.commit();
                return r;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                if (e instanceof NegocioException ne) throw ne;
                throw new NegocioException("No se pudo completar la operación; no se guardó ningún cambio. Detalle: " + e.getMessage());
            }
        } catch (SQLException e) {
            throw new NegocioException("Sin conexión con la base de datos: " + e.getMessage());
        }
    }

    public List<Existencia> consultarExistencias(int idCentro) { return existenciaDAO.listarPorCentro(idCentro); }
    public List<Map<String, Object>> consultarAlertas(int idCentro) { return alertaDAO.listarAbiertas(idCentro); }
    public List<Map<String, Object>> recepcionesRecientes(int idCentro) { return recepcionDAO.listarRecientes(idCentro, 10); }
    public Map<String, Object> buscarRecepcion(String numero) { return recepcionDAO.buscarPorNumero(numero); }

    /** CU04 Registrar recepción (RF04, RF05, RF12). */
    public String registrarRecepcion(Recepcion r) {
        String error = r.validar();
        if (error != null) throw new NegocioException(error);
        return enTransaccion(c -> {
            if (recepcionDAO.existeGuia(c, r.getNumeroGuia()))
                throw new NegocioException("La guía " + r.getNumeroGuia() + " ya fue registrada; consulte la recepción existente.");
            Existencia ex = existenciaDAO.bloquearPorCentroArticulo(c, r.getIdCentro(), r.getIdArticulo())
                    .orElseThrow(() -> new NegocioException("No hay existencia configurada para ese artículo en el centro."));
            String numero = "REC-" + LocalDateTime.now().format(COD);
            int idDetalle = recepcionDAO.insertar(c, r, numero);
            ex.setSaldoDisponible(ex.getSaldoDisponible() + r.getCantidadUtil());
            ex.setSaldoMerma(ex.getSaldoMerma() + r.getCantidadDanada());
            existenciaDAO.actualizarSaldos(c, ex.getIdExistencia(), ex.getSaldoDisponible(), ex.getSaldoMerma());
            movimientoDAO.registrar(c, ex.getIdExistencia(), r.getIdUsuarioResponsable(), idDetalle, null, "RECEPCION", r.getCantidadUtil());
            alertaDAO.sincronizar(c, ex.getIdExistencia(), ex.evaluarSemaforo());
            return numero;
        });
    }

    /** CU07 Registrar despacho (RF08, RF12): nunca deja saldos negativos. */
    public String registrarDespacho(Despacho d) {
        String error = d.validar();
        if (error != null) throw new NegocioException(error);
        return enTransaccion(c -> {
            Existencia ex = existenciaDAO.bloquearPorCentroArticulo(c, d.getIdCentro(), d.getIdArticulo())
                    .orElseThrow(() -> new NegocioException("No hay existencia configurada para ese artículo en el centro."));
            if (ex.getSaldoDisponible() < d.getCantidadSalida())
                throw new NegocioException("Stock insuficiente: solo hay " + ex.getSaldoDisponible() + " " + ex.getUnidadMedida() + " disponibles.");
            String referencia = "DES-" + LocalDateTime.now().format(COD);
            int idDetalle = despachoDAO.insertar(c, d, referencia);
            ex.setSaldoDisponible(ex.getSaldoDisponible() - d.getCantidadSalida());
            existenciaDAO.actualizarSaldos(c, ex.getIdExistencia(), ex.getSaldoDisponible(), ex.getSaldoMerma());
            movimientoDAO.registrar(c, ex.getIdExistencia(), d.getIdUsuarioResponsable(), null, idDetalle, "DESPACHO", -d.getCantidadSalida());
            alertaDAO.sincronizar(c, ex.getIdExistencia(), ex.evaluarSemaforo());
            return referencia;
        });
    }

    /** CU08 Configurar umbrales (RF09) y reevaluar la alerta. */
    public void configurarUmbrales(int idCentro, int idArticulo, int critico, int preventivo) {
        if (!Existencia.umbralesValidos(critico, preventivo))
            throw new NegocioException("Los umbrales deben cumplir 0 ≤ crítico < preventivo.");
        enTransaccion(c -> {
            Existencia ex = existenciaDAO.bloquearPorCentroArticulo(c, idCentro, idArticulo)
                    .orElseThrow(() -> new NegocioException("No hay existencia configurada para ese artículo en el centro."));
            existenciaDAO.actualizarUmbrales(c, ex.getIdExistencia(), critico, preventivo);
            ex.setUmbralCritico(critico);
            ex.setUmbralPreventivo(preventivo);
            alertaDAO.sincronizar(c, ex.getIdExistencia(), ex.evaluarSemaforo());
            return null;
        });
    }
}
