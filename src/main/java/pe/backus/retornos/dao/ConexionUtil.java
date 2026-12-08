package pe.backus.retornos.dao;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.*;

/** Utilidad de la capa de acceso a datos: convierte filas a mapas para vistas y reportes. */
final class ConexionUtil {
    private ConexionUtil() {}

    static List<Map<String, Object>> filas(ResultSet rs) throws SQLException {
        List<Map<String, Object>> lista = new ArrayList<>();
        ResultSetMetaData md = rs.getMetaData();
        while (rs.next()) {
            Map<String, Object> fila = new LinkedHashMap<>();
            for (int i = 1; i <= md.getColumnCount(); i++) fila.put(md.getColumnLabel(i), rs.getObject(i));
            lista.add(fila);
        }
        return lista;
    }
}
