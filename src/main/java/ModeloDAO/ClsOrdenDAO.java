package ModeloDAO;

import Config.ConexionUtil;
import Interfaces.IOrdenDAO;
import Modelo.ClsOrden;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository 
public class ClsOrdenDAO implements IOrdenDAO
{
    
    @Override
    public boolean registrarOrden(ClsOrden orden) {
        String sql = "INSERT INTO tborden (idcliente, fecha_orden, estado, total, idusuario, idrepartidor) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, orden.getIdcliente());
            
            if (orden.getFechaOrden() != null) {
                ps.setTimestamp(2, orden.getFechaOrden());
            } else {
                ps.setTimestamp(2, new java.sql.Timestamp(System.currentTimeMillis()));
            }
            
            ps.setString(3, orden.getEstado());
            if (orden.getTotal() != null) {
                ps.setBigDecimal(4, java.math.BigDecimal.valueOf(orden.getTotal()));
            } else {
                ps.setNull(4, java.sql.Types.DECIMAL);
            }
            
            if (orden.getIdusuario()!= null) {
                ps.setInt(5, orden.getIdusuario());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }
            
            if (orden.getIdrepartidor() != null) {
                ps.setInt(6, orden.getIdrepartidor());
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public int registrarOrdenConRetorno(ClsOrden orden) {
        String sql = "INSERT INTO tborden (idcliente, fecha_orden, estado, total, idusuario, idrepartidor) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, orden.getIdcliente());
            
            if (orden.getFechaOrden() != null) {
                ps.setTimestamp(2, orden.getFechaOrden());
            } else {
                ps.setTimestamp(2, new java.sql.Timestamp(System.currentTimeMillis()));
            }
            
            ps.setString(3, orden.getEstado());
            if (orden.getTotal() != null) {
                ps.setBigDecimal(4, java.math.BigDecimal.valueOf(orden.getTotal()));
            } else {
                ps.setNull(4, java.sql.Types.DECIMAL);
            }
            
            if (orden.getIdusuario()!= null) {
                ps.setInt(5, orden.getIdusuario());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }
            
            if (orden.getIdrepartidor() != null) {
                ps.setInt(6, orden.getIdrepartidor());
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }
            
            int filasAfectadas = ps.executeUpdate();
            
            if (filasAfectadas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    @Override
    public ClsOrden obtenerOrdenPorId(int idorden) {
        ClsOrden orden = null;
        String sql = "SELECT idorden, idcliente, codigo_seguimiento, fecha_orden, estado, total, idusuario, idrepartidor FROM tborden WHERE idorden = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idorden);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    orden = new ClsOrden();
                    orden.setIdorden(rs.getInt("idorden"));
                    orden.setIdcliente(rs.getInt("idcliente"));
                    orden.setCodigoSeguimiento(rs.getString("codigo_seguimiento"));
                    orden.setFechaOrden(rs.getTimestamp("fecha_orden"));
                    orden.setEstado(rs.getString("estado"));
                    java.math.BigDecimal bdTotal = rs.getBigDecimal("total");
                    orden.setTotal(bdTotal != null ? bdTotal.doubleValue() : null);
                    
                    Integer idusuario = rs.getObject("idusuario", Integer.class);
                    orden.setIdusuario(idusuario);
                    
                    Integer idrepartidor = rs.getObject("idrepartidor", Integer.class);
                    orden.setIdrepartidor(idrepartidor);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return orden;
    }
    
    @Override
    public ClsOrden obtenerOrdenPorCodigo(String codigoSeguimiento) {
        ClsOrden orden = null;
        String sql = "SELECT idorden, idcliente, codigo_seguimiento, fecha_orden, estado, total, idusuario, idrepartidor FROM tborden WHERE codigo_seguimiento = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, codigoSeguimiento);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    orden = new ClsOrden();
                    orden.setIdorden(rs.getInt("idorden"));
                    orden.setIdcliente(rs.getInt("idcliente"));
                    orden.setCodigoSeguimiento(rs.getString("codigo_seguimiento"));
                    orden.setFechaOrden(rs.getTimestamp("fecha_orden"));
                    orden.setEstado(rs.getString("estado"));
                    java.math.BigDecimal bdTotal = rs.getBigDecimal("total");
                    orden.setTotal(bdTotal != null ? bdTotal.doubleValue() : null);
                    
                    Integer idusuario = rs.getObject("idusuario", Integer.class);
                    orden.setIdusuario(idusuario);
                    
                    Integer idrepartidor = rs.getObject("idrepartidor", Integer.class);
                    orden.setIdrepartidor(idrepartidor);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return orden;
    }
    
    @Override
    public List<ClsOrden> listarOrdenes() {
        List<ClsOrden> lista = new ArrayList<>();
        String sql = "SELECT idorden, idcliente, codigo_seguimiento, fecha_orden, estado, total, idusuario, idrepartidor FROM tborden ORDER BY idorden DESC";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                ClsOrden orden = new ClsOrden();
                orden.setIdorden(rs.getInt("idorden"));
                orden.setIdcliente(rs.getInt("idcliente"));
                orden.setCodigoSeguimiento(rs.getString("codigo_seguimiento"));
                orden.setFechaOrden(rs.getTimestamp("fecha_orden"));
                orden.setEstado(rs.getString("estado"));
                java.math.BigDecimal bdTotal = rs.getBigDecimal("total");
                orden.setTotal(bdTotal != null ? bdTotal.doubleValue() : null);
                
                Integer idusuario = rs.getObject("idusuario", Integer.class);
                orden.setIdusuario(idusuario);
                
                Integer idrepartidor = rs.getObject("idrepartidor", Integer.class);
                orden.setIdrepartidor(idrepartidor);
                
                lista.add(orden);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lista;
    }
    
    @Override
    public List<ClsOrden> listarOrdenesPorEstado(String estado) {
        List<ClsOrden> lista = new ArrayList<>();
        String sql = "SELECT idorden, idcliente, codigo_seguimiento, fecha_orden, estado, total, idusuario, idrepartidor FROM tborden WHERE estado = ? ORDER BY idorden DESC";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, estado);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClsOrden orden = new ClsOrden();
                    orden.setIdorden(rs.getInt("idorden"));
                    orden.setIdcliente(rs.getInt("idcliente"));
                    orden.setCodigoSeguimiento(rs.getString("codigo_seguimiento"));
                    orden.setFechaOrden(rs.getTimestamp("fecha_orden"));
                    orden.setEstado(rs.getString("estado"));
                    java.math.BigDecimal bdTotal = rs.getBigDecimal("total");
                    orden.setTotal(bdTotal != null ? bdTotal.doubleValue() : null);
                    
                    Integer idusuario = rs.getObject("idusuario", Integer.class);
                    orden.setIdusuario(idusuario);
                    
                    Integer idrepartidor = rs.getObject("idrepartidor", Integer.class);
                    orden.setIdrepartidor(idrepartidor);
                    
                    lista.add(orden);
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lista;
    }

    @Override
    public List<ClsOrden> listarOrdenesPorCliente(int idcliente) {
        List<ClsOrden> lista = new ArrayList<>();
        String sql = "SELECT idorden, idcliente, codigo_seguimiento, fecha_orden, estado, total, idusuario, idrepartidor FROM tborden WHERE idcliente = ? ORDER BY idorden DESC";

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idcliente);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClsOrden orden = new ClsOrden();
                    orden.setIdorden(rs.getInt("idorden"));
                    orden.setIdcliente(rs.getInt("idcliente"));
                    orden.setCodigoSeguimiento(rs.getString("codigo_seguimiento"));
                    orden.setFechaOrden(rs.getTimestamp("fecha_orden"));
                    orden.setEstado(rs.getString("estado"));
                    java.math.BigDecimal bdTotal = rs.getBigDecimal("total");
                    orden.setTotal(bdTotal != null ? bdTotal.doubleValue() : null);

                    Integer idusuario = rs.getObject("idusuario", Integer.class);
                    orden.setIdusuario(idusuario);

                    Integer idrepartidor = rs.getObject("idrepartidor", Integer.class);
                    orden.setIdrepartidor(idrepartidor);

                    lista.add(orden);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }
    
    @Override
    public boolean actualizarOrden(ClsOrden orden) {
        String sql = "UPDATE tborden SET idcliente = ?, estado = ?, total = ?, idusuario = ?, idrepartidor = ? WHERE idorden = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, orden.getIdcliente());
            ps.setString(2, orden.getEstado());
            
            if (orden.getTotal() != null) {
                ps.setBigDecimal(3, java.math.BigDecimal.valueOf(orden.getTotal()));
            } else {
                ps.setNull(3, java.sql.Types.DECIMAL);
            }
            
            if (orden.getIdusuario()!= null) {
                ps.setInt(4, orden.getIdusuario());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            
            if (orden.getIdrepartidor() != null) {
                ps.setInt(5, orden.getIdrepartidor());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }
            
            ps.setInt(6, orden.getIdorden());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean asignarRepartidor(int idorden, int idrepartidor) {
        try (Connection conn = ConexionUtil.getConexion();
             java.sql.CallableStatement cs = conn.prepareCall("{ call sp_asignar_repartidor(?, ?) }")) {
            cs.setInt(1, idorden);
            cs.setInt(2, idrepartidor);
            cs.execute();
            return true;
        } catch (SQLException e) {
            try (Connection conn2 = ConexionUtil.getConexion()) {
                boolean oldAuto = conn2.getAutoCommit();
                conn2.setAutoCommit(false);
                try (PreparedStatement ps1 = conn2.prepareStatement("UPDATE tborden SET idrepartidor = ?, estado = 'EN_PROCESO', fecha_asignacion = NOW(), fecha_inicio_proceso = IFNULL(fecha_inicio_proceso, NOW()) WHERE idorden = ?");
                     PreparedStatement ps2 = conn2.prepareStatement("UPDATE tbrepartidor SET estado = 'OCUPADO' WHERE idrepartidor = ?")) {
                    ps1.setInt(1, idrepartidor);
                    ps1.setInt(2, idorden);
                    int a1 = ps1.executeUpdate();
                    ps2.setInt(1, idrepartidor);
                    int a2 = ps2.executeUpdate();
                    conn2.commit();
                    conn2.setAutoCommit(oldAuto);
                    return a1 > 0 && a2 > 0;
                } catch (SQLException ex) {
                    try { conn2.rollback(); } catch (SQLException ignored) {}
                    try { conn2.setAutoCommit(true); } catch (SQLException ignored) {}
                    return false;
                }
            } catch (SQLException ex2) {
                return false;
            }
        }
    }

    public boolean reasignarRepartidor(int idorden, int idrepartidorNuevo) {
        try (Connection conn = ConexionUtil.getConexion();
             java.sql.CallableStatement cs = conn.prepareCall("{ call sp_reasignar_repartidor(?, ?) }")) {
            cs.setInt(1, idorden);
            cs.setInt(2, idrepartidorNuevo);
            cs.execute();
            return true;
        } catch (SQLException e) {
            try (Connection conn2 = ConexionUtil.getConexion()) {
                boolean oldAuto = conn2.getAutoCommit();
                conn2.setAutoCommit(false);
                try {
                    Integer repAnterior = null;
                    try (PreparedStatement psSel = conn2.prepareStatement("SELECT idrepartidor FROM tborden WHERE idorden = ?")) {
                        psSel.setInt(1, idorden);
                        try (ResultSet rs = psSel.executeQuery()) {
                            if (rs.next()) {
                                repAnterior = (Integer) rs.getObject(1);
                            }
                        }
                    }
                    if (repAnterior != null) {
                        try (PreparedStatement psLib = conn2.prepareStatement("UPDATE tbrepartidor SET estado = 'DISPONIBLE' WHERE idrepartidor = ?")) {
                            psLib.setInt(1, repAnterior);
                            psLib.executeUpdate();
                        }
                    }
                    try (PreparedStatement psOrd = conn2.prepareStatement("UPDATE tborden SET idrepartidor = ?, estado = 'EN_PROCESO', fecha_asignacion = NOW(), fecha_inicio_proceso = IFNULL(fecha_inicio_proceso, NOW()) WHERE idorden = ?")) {
                        psOrd.setInt(1, idrepartidorNuevo);
                        psOrd.setInt(2, idorden);
                        psOrd.executeUpdate();
                    }
                    try (PreparedStatement psOc = conn2.prepareStatement("UPDATE tbrepartidor SET estado = 'OCUPADO' WHERE idrepartidor = ?")) {
                        psOc.setInt(1, idrepartidorNuevo);
                        psOc.executeUpdate();
                    }
                    conn2.commit();
                    conn2.setAutoCommit(oldAuto);
                    return true;
                } catch (SQLException ex) {
                    try { conn2.rollback(); } catch (SQLException ignored) {}
                    try { conn2.setAutoCommit(true); } catch (SQLException ignored) {}
                    return false;
                }
            } catch (SQLException ex2) {
                return false;
            }
        }
    }

    public boolean desvincularRepartidorDeOrden(int idorden) {
        try (Connection conn = ConexionUtil.getConexion();
             java.sql.CallableStatement cs = conn.prepareCall("{ call sp_desvincular_repartidor_de_orden(?) }")) {
            cs.setInt(1, idorden);
            cs.execute();
            return true;
        } catch (SQLException e) {
            try (Connection conn2 = ConexionUtil.getConexion()) {
                boolean oldAuto = conn2.getAutoCommit();
                conn2.setAutoCommit(false);
                try {
                    Integer rep = null;
                    try (PreparedStatement psSel = conn2.prepareStatement("SELECT idrepartidor FROM tborden WHERE idorden = ?")) {
                        psSel.setInt(1, idorden);
                        try (ResultSet rs = psSel.executeQuery()) {
                            if (rs.next()) {
                                rep = (Integer) rs.getObject(1);
                            }
                        }
                    }
                    try (PreparedStatement psOrd = conn2.prepareStatement("UPDATE tborden SET idrepartidor = NULL WHERE idorden = ?")) {
                        psOrd.setInt(1, idorden);
                        psOrd.executeUpdate();
                    }
                    if (rep != null) {
                        try (PreparedStatement psLib = conn2.prepareStatement("UPDATE tbrepartidor SET estado = 'DISPONIBLE' WHERE idrepartidor = ?")) {
                            psLib.setInt(1, rep);
                            psLib.executeUpdate();
                        }
                    }
                    conn2.commit();
                    conn2.setAutoCommit(oldAuto);
                    return true;
                } catch (SQLException ex) {
                    try { conn2.rollback(); } catch (SQLException ignored) {}
                    try { conn2.setAutoCommit(true); } catch (SQLException ignored) {}
                    return false;
                }
            } catch (SQLException ex2) {
                return false;
            }
        }
    }

    public boolean cancelarOrdenCompleta(int idorden) {
        try (Connection conn = ConexionUtil.getConexion();
             java.sql.CallableStatement cs = conn.prepareCall("{ call sp_cancelar_orden_completa(?) }")) {
            cs.setInt(1, idorden);
            cs.execute();
            return true;
        } catch (SQLException e) {
            try (Connection conn2 = ConexionUtil.getConexion()) {
                boolean oldAuto = conn2.getAutoCommit();
                conn2.setAutoCommit(false);
                try {
                    String estado = null;
                    try (PreparedStatement psEst = conn2.prepareStatement("SELECT estado FROM tborden WHERE idorden = ?")) {
                        psEst.setInt(1, idorden);
                        try (ResultSet rsEst = psEst.executeQuery()) {
                            if (rsEst.next()) {
                                estado = rsEst.getString(1);
                            }
                        }
                    }
                    if ("RECIBIDO".equals(estado)) {
                        try (PreparedStatement psOrd = conn2.prepareStatement("UPDATE tborden SET estado = 'CANCELADO' WHERE idorden = ?");
                             PreparedStatement psPed = conn2.prepareStatement("UPDATE tbpedido SET estado = 'CANCELADO' WHERE idorden = ?")) {
                            psOrd.setInt(1, idorden);
                            psOrd.executeUpdate();
                            psPed.setInt(1, idorden);
                            psPed.executeUpdate();
                        }
                    }
                    conn2.commit();
                    conn2.setAutoCommit(oldAuto);
                    return true;
                } catch (SQLException ex) {
                    try { conn2.rollback(); } catch (SQLException ignored) {}
                    try { conn2.setAutoCommit(true); } catch (SQLException ignored) {}
                    return false;
                }
            } catch (SQLException ex2) {
                return false;
            }
        }
    }
    
    @Override
    public boolean cambiarEstadoOrden(int idorden, String estado) {
        String sql = "UPDATE tborden SET estado = ? WHERE idorden = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, estado);
            ps.setInt(2, idorden);
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ClsOrden obtenerOrdenActivaPorRepartidor(int idrepartidor) {
        ClsOrden orden = null;
        String sql = "SELECT idorden, idcliente, codigo_seguimiento, fecha_orden, estado, total, idusuario, idrepartidor " +
                     "FROM tborden WHERE idrepartidor = ? AND estado = 'EN_PROCESO' " +
                     "ORDER BY fecha_asignacion DESC LIMIT 1";
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idrepartidor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    orden = new ClsOrden();
                    orden.setIdorden(rs.getInt("idorden"));
                    orden.setIdcliente(rs.getInt("idcliente"));
                    orden.setCodigoSeguimiento(rs.getString("codigo_seguimiento"));
                    orden.setFechaOrden(rs.getTimestamp("fecha_orden"));
                    orden.setEstado(rs.getString("estado"));
                    java.math.BigDecimal bdTotal = rs.getBigDecimal("total");
                    orden.setTotal(bdTotal != null ? bdTotal.doubleValue() : null);
                    Integer idusuario = rs.getObject("idusuario", Integer.class);
                    orden.setIdusuario(idusuario);
                    Integer rep = rs.getObject("idrepartidor", Integer.class);
                    orden.setIdrepartidor(rep);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orden;
    }
    
    public int contarOrdenesPorEstado(String estado) {
        String sql = "SELECT COUNT(*) FROM tborden WHERE estado = ?";

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, estado);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
    
    public int contarTotalOrdenes() {
        String sql = "SELECT COUNT(*) FROM tborden";

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
    
    public double calcularIngresosTotales() {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM tborden WHERE estado = 'COMPLETADO'";

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    // ================= MÉTRICAS DIARIAS (RF-008) =================
    public int contarOrdenesPorDia(java.time.LocalDate fecha) {
        String sql = "SELECT COUNT(*) FROM tborden WHERE DATE(fecha_orden) = ?";

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public double calcularIngresosPorDia(java.time.LocalDate fecha) {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM tborden WHERE estado = 'COMPLETADO' AND DATE(fecha_orden) = ?";

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    // Conteo diario por estado específico (p.ej., COMPLETADO, CANCELADO)
    public int contarOrdenesPorDiaYEstado(java.time.LocalDate fecha, String estado) {
        String sql = "SELECT COUNT(*) FROM tborden WHERE estado = ? AND DATE(fecha_orden) = ?";

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setDate(2, java.sql.Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
    
    public List<ClsOrden> obtenerUltimasOrdenes(int limite) {
        List<ClsOrden> lista = new ArrayList<>();
        String sql = "SELECT idorden, idcliente, codigo_seguimiento, fecha_orden, estado, total, idusuario, idrepartidor FROM tborden ORDER BY idorden DESC LIMIT ?";

        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limite);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClsOrden orden = new ClsOrden();
                    orden.setIdorden(rs.getInt("idorden"));
                    orden.setIdcliente(rs.getInt("idcliente"));
                    orden.setCodigoSeguimiento(rs.getString("codigo_seguimiento"));
                    orden.setFechaOrden(rs.getTimestamp("fecha_orden"));
                    orden.setEstado(rs.getString("estado"));
                    java.math.BigDecimal bdTotal = rs.getBigDecimal("total");
                    orden.setTotal(bdTotal != null ? bdTotal.doubleValue() : null);

                    Integer idusuario = rs.getObject("idusuario", Integer.class);
                    orden.setIdusuario(idusuario);

                    Integer idrepartidor = rs.getObject("idrepartidor", Integer.class);
                    orden.setIdrepartidor(idrepartidor);

                    lista.add(orden);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }
}
