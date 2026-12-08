package pe.backus.retornos.service;

import org.springframework.stereotype.Service;
import pe.backus.retornos.dao.MovimientoDAO;
import pe.backus.retornos.model.NegocioException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Capa de Aplicación - CU10 Generar reporte de movimientos con filtros y exportación CSV. */
@Service
public class ReporteService {
    private final MovimientoDAO movimientoDAO;
    public ReporteService(MovimientoDAO movimientoDAO) { this.movimientoDAO = movimientoDAO; }

    public List<Map<String, Object>> movimientos(int idCentro, LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) throw new NegocioException("La fecha inicial no puede ser posterior a la final.");
        return movimientoDAO.reporte(idCentro, desde, hasta);
    }

    public String aCsv(List<Map<String, Object>> filas) {
        StringBuilder sb = new StringBuilder("﻿Fecha;Operacion;Codigo;Articulo;Variacion;Unidad;Responsable\n");
        for (Map<String, Object> f : filas) {
            sb.append(f.get("fecha_movimiento")).append(';').append(f.get("tipo_operacion")).append(';')
              .append(f.get("codigo_articulo")).append(';').append(limpiar(f.get("nombre_articulo"))).append(';')
              .append(f.get("variacion_saldo")).append(';').append(f.get("unidad_medida")).append(';')
              .append(limpiar(f.get("responsable"))).append('\n');
        }
        return sb.toString();
    }

    private String limpiar(Object o) { return String.valueOf(o).replace(';', ',').replace('\n', ' '); }
}
