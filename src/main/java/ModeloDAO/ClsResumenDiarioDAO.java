package ModeloDAO;

import Config.ConexionUtil;
import Modelo.ResumenDiario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class ClsResumenDiarioDAO {

    public boolean existePorFecha(java.time.LocalDate fecha) {
        String sql = "SELECT 1 FROM tb_resumen_diario WHERE fecha = ?";
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean insertar(ResumenDiario r) {
        String sql = "INSERT INTO tb_resumen_diario (fecha, ordenes, completadas, canceladas, ingresos) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(r.getFecha()));
            ps.setInt(2, r.getOrdenes());
            ps.setInt(3, r.getCompletadas());
            ps.setInt(4, r.getCanceladas());
            if (Double.isNaN(r.getIngresos())) {
                ps.setNull(5, java.sql.Types.DECIMAL);
            } else {
                ps.setBigDecimal(5, java.math.BigDecimal.valueOf(r.getIngresos()));
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean actualizar(ResumenDiario r) {
        String sql = "UPDATE tb_resumen_diario SET ordenes = ?, completadas = ?, canceladas = ?, ingresos = ? WHERE fecha = ?";
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getOrdenes());
            ps.setInt(2, r.getCompletadas());
            ps.setInt(3, r.getCanceladas());
            if (Double.isNaN(r.getIngresos())) {
                ps.setNull(4, java.sql.Types.DECIMAL);
            } else {
                ps.setBigDecimal(4, java.math.BigDecimal.valueOf(r.getIngresos()));
            }
            ps.setDate(5, java.sql.Date.valueOf(r.getFecha()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean guardarOActualizar(java.time.LocalDate fecha, int ordenes, double ingresos, int completadas, int canceladas) {
        try (Connection conn = ConexionUtil.getConexion();
             java.sql.CallableStatement cs = conn.prepareCall("{ call sp_resumen_diario_upsert(?) }")) {
            cs.setDate(1, java.sql.Date.valueOf(fecha));
            cs.execute();
            return true;
        } catch (SQLException e) {
            ResumenDiario r = new ResumenDiario();
            r.setFecha(fecha);
            r.setOrdenes(ordenes);
            r.setCompletadas(completadas);
            r.setCanceladas(canceladas);
            r.setIngresos(ingresos);
            if (existePorFecha(fecha)) {
                return actualizar(r);
            } else {
                return insertar(r);
            }
        }
    }

    public boolean upsertPorFecha(java.time.LocalDate fecha) {
        try (Connection conn = ConexionUtil.getConexion();
             java.sql.CallableStatement cs = conn.prepareCall("{ call sp_resumen_diario_upsert(?) }")) {
            cs.setDate(1, java.sql.Date.valueOf(fecha));
            cs.execute();
            return true;
        } catch (SQLException e) {
            try (Connection conn2 = ConexionUtil.getConexion()) {
                int vOrdenes = 0;
                int vCompletadas = 0;
                int vCanceladas = 0;
                java.math.BigDecimal vIngresos = java.math.BigDecimal.ZERO;
                try (PreparedStatement psAgg = conn2.prepareStatement("SELECT COUNT(*), SUM(estado='COMPLETADO'), SUM(estado='CANCELADO'), COALESCE(SUM(CASE WHEN estado='COMPLETADO' THEN total ELSE 0 END),0) FROM tborden WHERE DATE(fecha_orden)=?")) {
                    psAgg.setDate(1, java.sql.Date.valueOf(fecha));
                    try (ResultSet rs = psAgg.executeQuery()) {
                        if (rs.next()) {
                            vOrdenes = rs.getInt(1);
                            vCompletadas = rs.getInt(2);
                            vCanceladas = rs.getInt(3);
                            vIngresos = rs.getBigDecimal(4);
                        }
                    }
                }
                String sql = "INSERT INTO tb_resumen_diario (fecha, ordenes, ingresos, completadas, canceladas) VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE ordenes = VALUES(ordenes), ingresos = VALUES(ingresos), completadas = VALUES(completadas), canceladas = VALUES(canceladas)";
                try (PreparedStatement psIns = conn2.prepareStatement(sql)) {
                    psIns.setDate(1, java.sql.Date.valueOf(fecha));
                    psIns.setInt(2, vOrdenes);
                    psIns.setBigDecimal(3, vIngresos);
                    psIns.setInt(4, vCompletadas);
                    psIns.setInt(5, vCanceladas);
                    return psIns.executeUpdate() > 0;
                }
            } catch (SQLException ex) {
                return false;
            }
        }
    }

    public ResumenDiario obtenerPorFecha(java.time.LocalDate fecha) {
        String sql = "SELECT id, fecha, ordenes, completadas, canceladas, ingresos FROM tb_resumen_diario WHERE fecha = ?";
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ResumenDiario r = new ResumenDiario();
                    r.setId(rs.getInt("id"));
                    r.setFecha(rs.getDate("fecha").toLocalDate());
                    r.setOrdenes(rs.getInt("ordenes"));
                    r.setCompletadas(rs.getInt("completadas"));
                    r.setCanceladas(rs.getInt("canceladas"));
                    {
                        java.math.BigDecimal bd = rs.getBigDecimal("ingresos");
                        r.setIngresos(bd != null ? bd.doubleValue() : 0.0);
                    }
                    return r;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<ResumenDiario> listarPorRango(java.time.LocalDate inicio, java.time.LocalDate fin) {
        String sql = "SELECT id, fecha, ordenes, completadas, canceladas, ingresos FROM tb_resumen_diario WHERE fecha BETWEEN ? AND ? ORDER BY fecha";
        List<ResumenDiario> lista = new ArrayList<>();
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(inicio));
            ps.setDate(2, java.sql.Date.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ResumenDiario r = new ResumenDiario();
                    r.setId(rs.getInt("id"));
                    r.setFecha(rs.getDate("fecha").toLocalDate());
                    r.setOrdenes(rs.getInt("ordenes"));
                    r.setCompletadas(rs.getInt("completadas"));
                    r.setCanceladas(rs.getInt("canceladas"));
                    {
                        java.math.BigDecimal bd = rs.getBigDecimal("ingresos");
                        r.setIngresos(bd != null ? bd.doubleValue() : 0.0);
                    }
                    lista.add(r);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}