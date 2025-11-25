package ModeloDAO;

import Config.ConexionUtil;
import Interfaces.IClienteDAO;
import Modelo.ClsCliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class ClsClienteDAO implements IClienteDAO
{

    @Override
    public boolean registrarCliente(ClsCliente cliente) {
        String sql = "INSERT INTO tbcliente (nombre, celular) VALUES (?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, cliente.getNombres());
            ps.setString(2, cliente.getCelular());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public int registrarClienteConRetorno(ClsCliente cliente) {
        String sql = "INSERT INTO tbcliente (nombre, celular) VALUES (?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, cliente.getNombres());
            ps.setString(2, cliente.getCelular());
            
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
    public ClsCliente buscarClientePorCelular(String celular) {
        ClsCliente cliente = null;
        String sql = "SELECT * FROM tbcliente WHERE celular = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, celular);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cliente = new ClsCliente();
                    cliente.setIdcliente(rs.getInt("idcliente"));
                    cliente.setNombres(rs.getString("nombre"));
                    cliente.setCelular(rs.getString("celular"));
                    cliente.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return cliente;
    }
   
    @Override
    public ClsCliente obtenerClientePorId(int idcliente) {
        ClsCliente cliente = null;
        String sql = "SELECT * FROM tbcliente WHERE idcliente = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idcliente);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cliente = new ClsCliente();
                    cliente.setIdcliente(rs.getInt("idcliente"));
                    cliente.setNombres(rs.getString("nombre"));
                    cliente.setCelular(rs.getString("celular"));
                    cliente.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return cliente;
    }
    
    @Override
    public List<ClsCliente> listarClientes() {
        List<ClsCliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM tbcliente ORDER BY idcliente DESC";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                ClsCliente cliente = new ClsCliente();
                cliente.setIdcliente(rs.getInt("idcliente"));
                cliente.setNombres(rs.getString("nombre"));
                cliente.setCelular(rs.getString("celular"));
                cliente.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                lista.add(cliente);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lista;
    }
    
    @Override
    public boolean actualizarCliente(ClsCliente cliente) {
        String sql = "UPDATE tbcliente SET nombre = ?, celular = ? WHERE idcliente = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, cliente.getNombres());
            ps.setString(2, cliente.getCelular());
            ps.setInt(3, cliente.getIdcliente());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public int contarTotalClientes() {
        String sql = "SELECT COUNT(*) FROM tbcliente";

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
}
