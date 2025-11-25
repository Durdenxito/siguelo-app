package ModeloDAO;

import Config.ConexionUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Repository;

@Repository
public class ClsReporteDAO {

    // Rendimiento por repartidor en un rango (completadas, canceladas, ingresos)
    public List<Map<String, Object>> rendimientoRepartidorPorRango(LocalDate inicio, LocalDate fin) {
        String sql = "SELECT o.idrepartidor, r.nombres, r.apellidos, " +
                     "SUM(CASE WHEN o.estado = 'COMPLETADO' THEN 1 ELSE 0 END) AS completadas, " +
                     "SUM(CASE WHEN o.estado = 'CANCELADO' THEN 1 ELSE 0 END) AS canceladas, " +
                     "COALESCE(SUM(CASE WHEN o.estado = 'COMPLETADO' THEN o.total ELSE 0 END), 0) AS ingresos " +
                     "FROM tborden o " +
                     "LEFT JOIN tbrepartidor r ON r.idrepartidor = o.idrepartidor " +
                     "WHERE o.idrepartidor IS NOT NULL AND DATE(o.fecha_orden) BETWEEN ? AND ? " +
                     "GROUP BY o.idrepartidor, r.nombres, r.apellidos " +
                     "ORDER BY completadas DESC";

        List<Map<String, Object>> lista = new ArrayList<>();

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(inicio));
            ps.setDate(2, java.sql.Date.valueOf(fin));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    fila.put("idrepartidor", rs.getObject("idrepartidor", Integer.class));
                    String nombre = rs.getString("nombres");
                    String apellido = rs.getString("apellidos");
                    String nombreCompleto = (nombre != null ? nombre : "") + (apellido != null ? (" " + apellido) : "");
                    fila.put("nombre", nombreCompleto.trim());
                    fila.put("completadas", rs.getInt("completadas"));
                    fila.put("canceladas", rs.getInt("canceladas"));
                    fila.put("ingresos", rs.getDouble("ingresos"));
                    lista.add(fila);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    // Ingresos diarios por rango (sum(total) solo COMPLETADO)
    public List<Map<String, Object>> ingresosDiariosPorRango(LocalDate inicio, LocalDate fin) {
        String sql = "SELECT DATE(fecha_orden) AS fecha, COALESCE(SUM(total), 0) AS ingresos " +
                     "FROM tborden WHERE estado = 'COMPLETADO' AND DATE(fecha_orden) BETWEEN ? AND ? " +
                     "GROUP BY DATE(fecha_orden) ORDER BY DATE(fecha_orden)";

        List<Map<String, Object>> lista = new ArrayList<>();

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(inicio));
            ps.setDate(2, java.sql.Date.valueOf(fin));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    fila.put("fecha", rs.getDate("fecha").toLocalDate());
                    fila.put("ingresos", rs.getDouble("ingresos"));
                    lista.add(fila);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    // KPI mensual de negocio (ordenes, ingresos) por rango
    public List<Map<String, Object>> kpiNegocioMensual(LocalDate inicio, LocalDate fin) {
        String sql = "SELECT DATE_FORMAT(fecha_orden, '%Y-%m') AS mes, " +
                     "COUNT(*) AS ordenes, " +
                     "COALESCE(SUM(CASE WHEN estado = 'COMPLETADO' THEN total ELSE 0 END), 0) AS ingresos " +
                     "FROM tborden WHERE DATE(fecha_orden) BETWEEN ? AND ? " +
                     "GROUP BY DATE_FORMAT(fecha_orden, '%Y-%m') ORDER BY DATE_FORMAT(fecha_orden, '%Y-%m')";

        List<Map<String, Object>> lista = new ArrayList<>();

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(inicio));
            ps.setDate(2, java.sql.Date.valueOf(fin));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    fila.put("mes", rs.getString("mes"));
                    fila.put("ordenes", rs.getInt("ordenes"));
                    fila.put("ingresos", rs.getDouble("ingresos"));
                    lista.add(fila);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }
}