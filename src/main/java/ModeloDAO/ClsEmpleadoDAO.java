
package ModeloDAO;

import Config.ConexionUtil;
import Interfaces.IEmpleadoDAO;
import Modelo.ClsEmpleado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class ClsEmpleadoDAO implements IEmpleadoDAO
{
    
    @Override
    public boolean registrarEmpleado(ClsEmpleado empleado) {
        String sql = "INSERT INTO tbempleado (nombres, apellidos, dni, celular) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, empleado.getNombres());
            ps.setString(2, empleado.getApellidos());
            ps.setString(3, empleado.getDni());
            ps.setString(4, empleado.getCelular());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public int registrarEmpleadoConRetorno(ClsEmpleado empleado) {
        String sql = "INSERT INTO tbempleado (nombres, apellidos, dni, celular) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, empleado.getNombres());
            ps.setString(2, empleado.getApellidos());
            ps.setString(3, empleado.getDni());
            ps.setString(4, empleado.getCelular());
            
            int filasAfectadas = ps.executeUpdate();
            
            if (filasAfectadas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1); // Retorna el ID generado
                    }
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0; // Error
    }
    @Override
    public List<ClsEmpleado> listarEmpleados() {
        List<ClsEmpleado> lista = new ArrayList<>();
        String sql = "SELECT * FROM tbempleado ORDER BY idempleado DESC";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                ClsEmpleado empleado = new ClsEmpleado();
                empleado.setIdempleado(rs.getInt("idempleado"));
                empleado.setNombres(rs.getString("nombres"));
                empleado.setApellidos(rs.getString("apellidos"));
                empleado.setDni(rs.getString("dni"));
                empleado.setCelular(rs.getString("celular"));

                lista.add(empleado);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lista;
    }
    
    @Override
    public ClsEmpleado obtenerEmpleadoPorId(int idempleado) {
        ClsEmpleado empleado = null;
        String sql = "SELECT * FROM tbempleado WHERE idempleado = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idempleado);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    empleado = new ClsEmpleado();
                    empleado.setIdempleado(rs.getInt("idempleado"));
                    empleado.setNombres(rs.getString("nombres"));
                    empleado.setApellidos(rs.getString("apellidos"));
                    empleado.setDni(rs.getString("dni"));
                    empleado.setCelular(rs.getString("celular"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return empleado;
    }
    
    @Override
    public boolean actualizarEmpleado(ClsEmpleado empleado) {
        String sql = "UPDATE tbempleado SET nombres = ?, apellidos = ?, dni = ?, celular = ? WHERE idempleado = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, empleado.getNombres());
            ps.setString(2, empleado.getApellidos());
            ps.setString(3, empleado.getDni());
            ps.setString(4, empleado.getCelular());

            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
