/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ModeloDAO;

import Config.ConexionUtil;
import Interfaces.IPedidoDAO;
import Modelo.ClsPedido;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class ClsPedidoDAO implements IPedidoDAO
{

    @Override
    public boolean registrarPedido(ClsPedido pedido) {
        String sql = "INSERT INTO tbpedido (idorden, descripcion, direccion_recojo, direccion_entrega, precio, estado, ruta) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, pedido.getIdorden());
            ps.setString(2, pedido.getDescripcion());
            ps.setString(3, pedido.getDireccionRecojo());
            ps.setString(4, pedido.getDireccionEntrega());
            if (pedido.getPrecio() != null) {
                ps.setBigDecimal(5, java.math.BigDecimal.valueOf(pedido.getPrecio()));
            } else {
                ps.setNull(5, java.sql.Types.DECIMAL);
            }
            ps.setString(6, pedido.getEstado());
            ps.setString(7, pedido.getRuta());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public int registrarPedidoConRetorno(ClsPedido pedido) {
        String sql = "INSERT INTO tbpedido (idorden, descripcion, direccion_recojo, direccion_entrega, precio, estado, ruta) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, pedido.getIdorden());
            ps.setString(2, pedido.getDescripcion());
            ps.setString(3, pedido.getDireccionRecojo());
            ps.setString(4, pedido.getDireccionEntrega());
            if (pedido.getPrecio() != null) {
                ps.setBigDecimal(5, java.math.BigDecimal.valueOf(pedido.getPrecio()));
            } else {
                ps.setNull(5, java.sql.Types.DECIMAL);
            }
            ps.setString(6, pedido.getEstado());
            ps.setString(7, pedido.getRuta());
            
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
    public ClsPedido obtenerPedidoPorId(int idpedido) {
        ClsPedido pedido = null;
        String sql = "SELECT idpedido, idorden, descripcion, direccion_recojo, direccion_entrega, precio, estado, fecha_recogida, fecha_entrega, ruta FROM tbpedido WHERE idpedido = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idpedido);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    pedido = new ClsPedido();
                    pedido.setIdpedido(rs.getInt("idpedido"));
                    pedido.setIdorden(rs.getInt("idorden"));
                    pedido.setDescripcion(rs.getString("descripcion"));
                    pedido.setDireccionRecojo(rs.getString("direccion_recojo"));
                    pedido.setDireccionEntrega(rs.getString("direccion_entrega"));
                    java.math.BigDecimal bdPrecio = rs.getBigDecimal("precio");
                    pedido.setPrecio(bdPrecio != null ? bdPrecio.doubleValue() : null);
                    pedido.setEstado(rs.getString("estado"));
                    pedido.setFechaRecogida(rs.getTimestamp("fecha_recogida"));
                    pedido.setFechaEntrega(rs.getTimestamp("fecha_entrega"));
                    pedido.setRuta(rs.getString("ruta"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return pedido;
    }
    
    @Override
    public List<ClsPedido> listarPedidosPorOrden(int idorden) {
        List<ClsPedido> lista = new ArrayList<>();
        String sql = "SELECT idpedido, idorden, descripcion, direccion_recojo, direccion_entrega, precio, estado, fecha_recogida, fecha_entrega, ruta FROM tbpedido WHERE idorden = ? ORDER BY idpedido";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idorden);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClsPedido pedido = new ClsPedido();
                    pedido.setIdpedido(rs.getInt("idpedido"));
                    pedido.setIdorden(rs.getInt("idorden"));
                    pedido.setDescripcion(rs.getString("descripcion"));
                    pedido.setDireccionRecojo(rs.getString("direccion_recojo"));
                    pedido.setDireccionEntrega(rs.getString("direccion_entrega"));
                    java.math.BigDecimal bdPrecio = rs.getBigDecimal("precio");
                    pedido.setPrecio(bdPrecio != null ? bdPrecio.doubleValue() : null);
                    pedido.setEstado(rs.getString("estado"));
                    pedido.setFechaRecogida(rs.getTimestamp("fecha_recogida"));
                    pedido.setFechaEntrega(rs.getTimestamp("fecha_entrega"));
                    pedido.setRuta(rs.getString("ruta"));
                    lista.add(pedido);
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lista;
    }
    
    @Override
    public List<ClsPedido> listarPedidos() {
        List<ClsPedido> lista = new ArrayList<>();
        String sql = "SELECT idpedido, idorden, descripcion, direccion_recojo, direccion_entrega, precio, estado, fecha_recogida, fecha_entrega, ruta FROM tbpedido ORDER BY idpedido DESC";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                ClsPedido pedido = new ClsPedido();
                pedido.setIdpedido(rs.getInt("idpedido"));
                pedido.setIdorden(rs.getInt("idorden"));
                pedido.setDescripcion(rs.getString("descripcion"));
                pedido.setDireccionRecojo(rs.getString("direccion_recojo"));
                pedido.setDireccionEntrega(rs.getString("direccion_entrega"));
                java.math.BigDecimal bdPrecio = rs.getBigDecimal("precio");
                pedido.setPrecio(bdPrecio != null ? bdPrecio.doubleValue() : null);
                pedido.setEstado(rs.getString("estado"));
                pedido.setFechaRecogida(rs.getTimestamp("fecha_recogida"));
                pedido.setFechaEntrega(rs.getTimestamp("fecha_entrega"));
                pedido.setRuta(rs.getString("ruta"));
                lista.add(pedido);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lista;
    }
    
    @Override
    public boolean actualizarPedido(ClsPedido pedido) {
        String sql = "UPDATE tbpedido SET descripcion = ?, direccion_recojo = ?, direccion_entrega = ?, precio = ?, estado = ?, ruta = ?, fecha_recogida = ?, fecha_entrega = ? WHERE idpedido = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, pedido.getDescripcion());
            ps.setString(2, pedido.getDireccionRecojo());
            ps.setString(3, pedido.getDireccionEntrega());
            if (pedido.getPrecio() != null) {
                ps.setBigDecimal(4, java.math.BigDecimal.valueOf(pedido.getPrecio()));
            } else {
                ps.setNull(4, java.sql.Types.DECIMAL);
            }
            ps.setString(5, pedido.getEstado());
            ps.setString(6, pedido.getRuta());
            
            if (pedido.getFechaRecogida() != null) {
                ps.setTimestamp(7, pedido.getFechaRecogida());
            } else {
                ps.setNull(7, java.sql.Types.TIMESTAMP);
            }
            
            if (pedido.getFechaEntrega() != null) {
                ps.setTimestamp(8, pedido.getFechaEntrega());
            } else {
                ps.setNull(8, java.sql.Types.TIMESTAMP);
            }
            
            ps.setInt(9, pedido.getIdpedido());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean cambiarEstadoPedido(int idpedido, String estado) {
        String sql = "UPDATE tbpedido SET estado = ? WHERE idpedido = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, estado);
            ps.setInt(2, idpedido);
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean marcarRecogido(int idpedido) {
        try (Connection conn = ConexionUtil.getConexion();
             java.sql.CallableStatement cs = conn.prepareCall("{ call sp_marcar_recogido(?) }")) {
            cs.setInt(1, idpedido);
            cs.execute();
            return true;
        } catch (SQLException e) {
            String sql = "UPDATE tbpedido SET estado = 'RECOGIDO', fecha_recogida = NOW() WHERE idpedido = ?";
            try (Connection conn2 = ConexionUtil.getConexion();
                 PreparedStatement ps = conn2.prepareStatement(sql)) {
                ps.setInt(1, idpedido);
                return ps.executeUpdate() > 0;
            } catch (SQLException ex) {
                return false;
            }
        }
    }
    
    public boolean marcarEntregado(int idpedido) {
        try (Connection conn = ConexionUtil.getConexion();
             java.sql.CallableStatement cs = conn.prepareCall("{ call sp_marcar_entregado(?) }")) {
        cs.setInt(1, idpedido);
        cs.execute();
        
        // ⭐ VERIFICAR SI LA ORDEN SE COMPLETÓ Y FINALIZAR TRACKING
        try (PreparedStatement psSel = conn.prepareStatement(
            "SELECT o.codigo_seguimiento, o.estado FROM tborden o " +
            "INNER JOIN tbpedido p ON o.idorden = p.idorden " +
            "WHERE p.idpedido = ?")) {
            psSel.setInt(1, idpedido);
            try (ResultSet rs = psSel.executeQuery()) {
                if (rs.next()) {
                    String estado = rs.getString("estado");
                    String codigo = rs.getString("codigo_seguimiento");
                    
                        if ("COMPLETADO".equals(estado) && codigo != null) {
                        }
                }
            }
        }
        
        return true;
        } catch (SQLException e) {
            try (Connection conn2 = ConexionUtil.getConexion()) {
                boolean oldAuto = conn2.getAutoCommit();
                conn2.setAutoCommit(false);
                try {
                    int idorden = 0;
                    try (PreparedStatement psSel = conn2.prepareStatement("SELECT idorden FROM tbpedido WHERE idpedido = ?")) {
                        psSel.setInt(1, idpedido);
                        try (ResultSet rs = psSel.executeQuery()) {
                            if (rs.next()) {
                                idorden = rs.getInt(1);
                            } else {
                                conn2.rollback();
                                conn2.setAutoCommit(oldAuto);
                                return false;
                            }
                        }
                    }
                    try (PreparedStatement psUpd = conn2.prepareStatement("UPDATE tbpedido SET estado = 'ENTREGADO', fecha_entrega = NOW() WHERE idpedido = ?")) {
                        psUpd.setInt(1, idpedido);
                        psUpd.executeUpdate();
                    }
                    boolean todosEntregados = false;
                    try (PreparedStatement psCheck = conn2.prepareStatement("SELECT COUNT(*) FROM tbpedido WHERE idorden = ? AND estado <> 'ENTREGADO'")) {
                        psCheck.setInt(1, idorden);
                        try (ResultSet rs2 = psCheck.executeQuery()) {
                            if (rs2.next()) {
                                todosEntregados = rs2.getInt(1) == 0;
                            }
                        }
                    }
                    if (todosEntregados) {
                        try (PreparedStatement psOrd = conn2.prepareStatement("UPDATE tborden SET estado = 'COMPLETADO', fecha_completado = NOW() WHERE idorden = ?")) {
                            psOrd.setInt(1, idorden);
                            psOrd.executeUpdate();
                        }
                        Integer idrepartidor = null;
                        try (PreparedStatement psGetRep = conn2.prepareStatement("SELECT idrepartidor FROM tborden WHERE idorden = ?")) {
                            psGetRep.setInt(1, idorden);
                            try (ResultSet rs3 = psGetRep.executeQuery()) {
                                if (rs3.next()) {
                                    idrepartidor = (Integer) rs3.getObject(1);
                                }
                            }
                        }
                        if (idrepartidor != null) {
                            try (PreparedStatement psRep = conn2.prepareStatement("UPDATE tbrepartidor SET estado = 'DISPONIBLE' WHERE idrepartidor = ?")) {
                                psRep.setInt(1, idrepartidor);
                                psRep.executeUpdate();
                            }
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
    
    public boolean eliminarPedido(int idpedido) {
        String sql = "DELETE FROM tbpedido WHERE idpedido = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idpedido);
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public int contarPedidosPorOrden(int idorden) {
        String sql = "SELECT COUNT(*) FROM tbpedido WHERE idorden = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idorden);
            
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
    
    public boolean cambiarEstadoPedidosPorOrden(int idorden, String estado) {
        String sql = "UPDATE tbpedido SET estado = ? WHERE idorden = ?";
        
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
    
    public boolean todosPedidosEntregados(int idorden) {
        String sql = "SELECT COUNT(*) FROM tbpedido WHERE idorden = ? AND estado != 'ENTREGADO'";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idorden);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0; // Si hay 0 pedidos NO entregados, todos están entregados
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
}
