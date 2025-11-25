
package ModeloDAO;

import Config.ConexionUtil;
import Interfaces.IUsuarioDAO;
import Modelo.ClsUsuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.Statement;

/**
 * DAO para la gestión de usuarios del sistema
 * Implementa operaciones CRUD y validación de usuarios
 */
@Repository
public class ClsUsuarioDAO implements IUsuarioDAO
{
    // ===========================
    // MÉTODOS DE ACCESO A DATOS
    // ===========================

    /**
     * Valida las credenciales de un usuario
     * 
     * @param nickname Nombre de usuario
     * @param password Contraseña del usuario
     * @return Usuario válido o null si no existe
     */
    @Override
    public ClsUsuario validarUsuario(String nickname, String password) 
    {
        ClsUsuario usuario = null;
        String sql = "SELECT idusuario, nickname, password, rol, idempleado FROM tbusuarios WHERE nickname = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) 
        {
            // Establecer parámetros de consulta
            ps.setString(1, nickname);
            
            // Ejecutar consulta
            try (ResultSet rs = ps.executeQuery()) 
            {
                if (rs.next()) {
                    String dbPass = rs.getString("password");
                    boolean isBCrypt = dbPass != null && dbPass.startsWith("$2") && dbPass.length() >= 60;
                    if (isBCrypt) {
                        if (BCrypt.checkpw(password, dbPass)) {
                            usuario = new ClsUsuario();
                            usuario.setIdusuario(rs.getInt("idusuario"));
                            usuario.setNickname(rs.getString("nickname"));
                            usuario.setPassword(dbPass);
                            usuario.setRol(rs.getString("rol"));
                            Integer idempleado = rs.getObject("idempleado", Integer.class);
                            usuario.setIdempleado(idempleado);
                        }
                    } else {
                        if (dbPass != null && dbPass.equals(password)) {
                            usuario = new ClsUsuario();
                            usuario.setIdusuario(rs.getInt("idusuario"));
                            usuario.setNickname(rs.getString("nickname"));
                            usuario.setPassword(dbPass);
                            usuario.setRol(rs.getString("rol"));
                            Integer idempleado = rs.getObject("idempleado", Integer.class);
                            usuario.setIdempleado(idempleado);
                            try (PreparedStatement psUpd = conn.prepareStatement("UPDATE tbusuarios SET password = ? WHERE idusuario = ?")) {
                                String hashedNew = BCrypt.hashpw(password, BCrypt.gensalt(12));
                                psUpd.setString(1, hashedNew);
                                psUpd.setInt(2, usuario.getIdusuario());
                                psUpd.executeUpdate();
                            }
                        }
                    }
                }
            }
        }
        catch (SQLException e) 
        {
            // Log del error para debugging
            e.printStackTrace();
        }
        
        return usuario;
    }
    
    /**
     * Registra un nuevo usuario en el sistema
     * 
     * @param usuario Datos del usuario a registrar
     * @return true si el registro fue exitoso, false en caso contrario
     */
    @Override
    public boolean registrarUsuario(ClsUsuario usuario) 
    {
        String sql = "INSERT INTO tbusuarios (nickname, password, rol, idempleado) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) 
        {
            // Establecer parámetros básicos
            ps.setString(1, usuario.getNickname());
            String hashed = (usuario.getPassword() != null) ? BCrypt.hashpw(usuario.getPassword(), BCrypt.gensalt(12)) : null;
            if (hashed != null) {
                ps.setString(2, hashed);
            } else {
                ps.setNull(2, java.sql.Types.VARCHAR);
            }
            ps.setString(3, usuario.getRol());
            
            // Manejar posible valor nulo para idempleado
            if (usuario.getIdempleado() != null)
            {
                ps.setInt(4, usuario.getIdempleado());
            }
            else
            {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            
            // Ejecutar inserción
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            // Log del error para debugging
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Registra un nuevo usuario y retorna el ID generado
     * 
     * @param usuario Datos del usuario a registrar
     * @return ID del usuario registrado, 0 en caso de error
     */
    @Override
    public int registrarUsuarioConRetorno(ClsUsuario usuario) 
    {
        String sql = "INSERT INTO tbusuarios (nickname, password, rol, idempleado) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) 
        {
            // Establecer parámetros
            ps.setString(1, usuario.getNickname());
            String hashed = (usuario.getPassword() != null) ? BCrypt.hashpw(usuario.getPassword(), BCrypt.gensalt(12)) : null;
            if (hashed != null) {
                ps.setString(2, hashed);
            } else {
                ps.setNull(2, java.sql.Types.VARCHAR);
            }
            ps.setString(3, usuario.getRol());
            
            // Manejar posible valor nulo para idempleado
            if (usuario.getIdempleado() != null)
            {
                ps.setInt(4, usuario.getIdempleado());
            }
            else
            {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            
            // Ejecutar inserción
            int filasAfectadas = ps.executeUpdate();
            
            // Obtener ID generado
            if (filasAfectadas > 0)
            {
                try (ResultSet rs = ps.getGeneratedKeys())
                {
                    if (rs.next())
                    {
                        return rs.getInt(1); // Retorna el ID generado
                    }
                }
            }
        }
        catch (SQLException e)
        {
            // Log del error para debugging
            e.printStackTrace();
        }
        
        return 0; // Error
    }
    
    /**
     * Lista todos los usuarios del sistema
     * 
     * @return Lista de usuarios
     */
    @Override
    public List<ClsUsuario> listarUsuarios() 
    {
        List<ClsUsuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM tbusuarios";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) 
        {
            // Procesar resultados
            while (rs.next())
            {
                ClsUsuario usuario = new ClsUsuario();
                usuario.setIdusuario(rs.getInt("idusuario"));
                usuario.setNickname(rs.getString("nickname"));
                usuario.setPassword(rs.getString("password"));
                usuario.setRol(rs.getString("rol"));
                
                // Manejar posible valor nulo para idempleado
                Integer idempleado = rs.getObject("idempleado", Integer.class);
                usuario.setIdempleado(idempleado);
                
                lista.add(usuario);
            }
        }
        catch (SQLException e)
        {
            // Log del error para debugging
            e.printStackTrace();
        }
        
        return lista;
    }
    
    /**
     * Obtiene un usuario específico por su ID
     * 
     * @param idusuario ID del usuario a obtener
     * @return Usuario encontrado o null si no existe
     */
    @Override
    public ClsUsuario obtenerUsuarioPorId(int idusuario){
        ClsUsuario usuario = null;
        String sql = "SELECT * FROM tbusuarios WHERE idusuario = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idusuario);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usuario = new ClsUsuario();
                    usuario.setIdusuario(rs.getInt("idusuario"));
                    usuario.setNickname(rs.getString("nickname"));
                    usuario.setPassword(rs.getString("password"));
                    usuario.setRol(rs.getString("rol"));
                    
                    Integer idempleado = rs.getObject("idempleado", Integer.class);
                    usuario.setIdempleado(idempleado);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return usuario;
    }
    
    /**
     * Actualiza la información de un usuario existente
     * 
     * @param usuario Datos del usuario a actualizar
     * @return true si la actualización fue exitosa, false en caso contrario
     */
    @Override
    public boolean actualizarUsuario(ClsUsuario usuario) 
    {
        String sql = "UPDATE tbusuarios SET nickname = ?, password = ?, rol = ? WHERE idusuario = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) 
        {
            // Establecer parámetros de actualización
            ps.setString(1, usuario.getNickname());
            String hashed = (usuario.getPassword() != null) ? BCrypt.hashpw(usuario.getPassword(), BCrypt.gensalt(12)) : null;
            if (hashed != null) {
                ps.setString(2, hashed);
            } else {
                ps.setNull(2, java.sql.Types.VARCHAR);
            }
            ps.setString(3, usuario.getRol());
            ps.setInt(4, usuario.getIdusuario());
            
            // Ejecutar actualización
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            // Log del error para debugging
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean actualizarUsuarioSinPassword(ClsUsuario usuario) 
    {
        String sql = "UPDATE tbusuarios SET nickname = ?, rol = ? WHERE idusuario = ?";
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) 
        {
            ps.setString(1, usuario.getNickname());
            ps.setString(2, usuario.getRol());
            ps.setInt(3, usuario.getIdusuario());
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Elimina un usuario del sistema
     * 
     * @param idusuario ID del usuario a eliminar
     * @return true si la eliminación fue exitosa, false en caso contrario
     */
    @Override
    public boolean eliminarUsuario(int idusuario) 
    {
        String sql = "DELETE FROM tbusuarios WHERE idusuario = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) 
        {
            // Establecer parámetro de eliminación
            ps.setInt(1, idusuario);
            
            // Ejecutar eliminación
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            // Log del error para debugging
            e.printStackTrace();
            return false;
        }
    }
}
