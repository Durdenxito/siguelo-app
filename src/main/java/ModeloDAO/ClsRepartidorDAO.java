
package ModeloDAO;
import Config.ConexionUtil;
import Interfaces.IRepartidorDAO;
import Modelo.ClsRepartidor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;


@Repository
public class ClsRepartidorDAO implements IRepartidorDAO
{
    @Override
    public boolean registrarRepartidor(ClsRepartidor repartidor) {
        String sql = "INSERT INTO tbrepartidor (nombres, apellidos, dni, celular, estado) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, repartidor.getNombres());
            ps.setString(2, repartidor.getApellidos());
            ps.setString(3, repartidor.getDni());
            ps.setString(4, repartidor.getCelular());
            ps.setString(5, repartidor.getEstado());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public List<ClsRepartidor> listarRepartidores() {
        List<ClsRepartidor> lista = new ArrayList<>();
        String sql = "SELECT idrepartidor, nombres, apellidos, dni, celular, estado, telegram_user_id, telegram_username, telegram_vinculado FROM tbrepartidor ORDER BY idrepartidor DESC";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                ClsRepartidor repartidor = new ClsRepartidor();
                repartidor.setIdrepartidor(rs.getInt("idrepartidor"));
                repartidor.setNombres(rs.getString("nombres"));
                repartidor.setApellidos(rs.getString("apellidos"));
                repartidor.setDni(rs.getString("dni"));
                repartidor.setCelular(rs.getString("celular"));
                repartidor.setEstado(rs.getString("estado"));
                // Campos Telegram (pueden ser NULL)
                Object tgIdObj = rs.getObject("telegram_user_id");
                if (tgIdObj != null) {
                    repartidor.setTelegramUserId(((Number) tgIdObj).longValue());
                }
                repartidor.setTelegramUsername(rs.getString("telegram_username"));
                Object tgVincObj = rs.getObject("telegram_vinculado");
                if (tgVincObj != null) {
                    repartidor.setTelegramVinculado(((Number) tgVincObj).intValue());
                }
                lista.add(repartidor);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lista;
    }
    
    @Override
    public List<ClsRepartidor> listarRepartidoresActivos() {
        List<ClsRepartidor> lista = new ArrayList<>();
        String sql = "SELECT idrepartidor, nombres, apellidos, dni, celular, estado, telegram_user_id, telegram_username, telegram_vinculado FROM tbrepartidor WHERE estado = 'DISPONIBLE' ORDER BY nombres";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                ClsRepartidor repartidor = new ClsRepartidor();
                repartidor.setIdrepartidor(rs.getInt("idrepartidor"));
                repartidor.setNombres(rs.getString("nombres"));
                repartidor.setApellidos(rs.getString("apellidos"));
                repartidor.setDni(rs.getString("dni"));
                repartidor.setCelular(rs.getString("celular"));
                repartidor.setEstado(rs.getString("estado"));
                Object tgIdObj = rs.getObject("telegram_user_id");
                if (tgIdObj != null) {
                    repartidor.setTelegramUserId(((Number) tgIdObj).longValue());
                }
                repartidor.setTelegramUsername(rs.getString("telegram_username"));
                Object tgVincObj = rs.getObject("telegram_vinculado");
                if (tgVincObj != null) {
                    repartidor.setTelegramVinculado(((Number) tgVincObj).intValue());
                }
                lista.add(repartidor);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lista;
    }
    
    @Override
    public ClsRepartidor obtenerRepartidorPorId(int idrepartidor) {
        ClsRepartidor repartidor = null;
        String sql = "SELECT idrepartidor, nombres, apellidos, dni, celular, estado, telegram_user_id, telegram_username, telegram_vinculado FROM tbrepartidor WHERE idrepartidor = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idrepartidor);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    repartidor = new ClsRepartidor();
                    repartidor.setIdrepartidor(rs.getInt("idrepartidor"));
                    repartidor.setNombres(rs.getString("nombres"));
                    repartidor.setApellidos(rs.getString("apellidos"));
                    repartidor.setDni(rs.getString("dni"));
                    repartidor.setCelular(rs.getString("celular"));
                    repartidor.setEstado(rs.getString("estado"));
                    Object tgIdObj = rs.getObject("telegram_user_id");
                    if (tgIdObj != null) {
                        repartidor.setTelegramUserId(((Number) tgIdObj).longValue());
                    }
                    repartidor.setTelegramUsername(rs.getString("telegram_username"));
                    Object tgVincObj = rs.getObject("telegram_vinculado");
                    if (tgVincObj != null) {
                        repartidor.setTelegramVinculado(((Number) tgVincObj).intValue());
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return repartidor;
    }
    
    @Override
    public boolean actualizarRepartidor(ClsRepartidor repartidor) {
        String sql = "UPDATE tbrepartidor SET nombres = ?, apellidos = ?, dni = ?, celular = ?, estado = ? WHERE idrepartidor = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, repartidor.getNombres());
            ps.setString(2, repartidor.getApellidos());
            ps.setString(3, repartidor.getDni());
            ps.setString(4, repartidor.getCelular());
            ps.setString(5, repartidor.getEstado());
            ps.setInt(6, repartidor.getIdrepartidor());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean cambiarEstadoRepartidor(int idrepartidor, String estado) {
        String sql = "UPDATE tbrepartidor SET estado = ? WHERE idrepartidor = ?";
        
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, estado);
            ps.setInt(2, idrepartidor);
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public ClsRepartidor obtenerRepartidorPorTelegramUserId(long telegramUserId) {
        String sql = "SELECT idrepartidor, nombres, apellidos, dni, celular, estado, telegram_user_id, telegram_username, telegram_vinculado FROM tbrepartidor WHERE telegram_user_id = ?";
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, telegramUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ClsRepartidor r = new ClsRepartidor();
                    r.setIdrepartidor(rs.getInt("idrepartidor"));
                    r.setNombres(rs.getString("nombres"));
                    r.setApellidos(rs.getString("apellidos"));
                    r.setDni(rs.getString("dni"));
                    r.setCelular(rs.getString("celular"));
                    r.setEstado(rs.getString("estado"));
                    Object tgIdObj = rs.getObject("telegram_user_id");
                    if (tgIdObj != null) {
                        r.setTelegramUserId(((Number) tgIdObj).longValue());
                    }
                    r.setTelegramUsername(rs.getString("telegram_username"));
                    Object tgVincObj = rs.getObject("telegram_vinculado");
                    if (tgVincObj != null) {
                        r.setTelegramVinculado(((Number) tgVincObj).intValue());
                    }
                    return r;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public ClsRepartidor buscarRepartidorPorCelular(String celular) {
        String sql = "SELECT idrepartidor, nombres, apellidos, dni, celular, estado, telegram_user_id, telegram_username, telegram_vinculado FROM tbrepartidor WHERE celular = ?";
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, celular);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ClsRepartidor r = new ClsRepartidor();
                    r.setIdrepartidor(rs.getInt("idrepartidor"));
                    r.setNombres(rs.getString("nombres"));
                    r.setApellidos(rs.getString("apellidos"));
                    r.setDni(rs.getString("dni"));
                    r.setCelular(rs.getString("celular"));
                    r.setEstado(rs.getString("estado"));
                    Object tgIdObj = rs.getObject("telegram_user_id");
                    if (tgIdObj != null) {
                        r.setTelegramUserId(((Number) tgIdObj).longValue());
                    }
                    r.setTelegramUsername(rs.getString("telegram_username"));
                    Object tgVincObj = rs.getObject("telegram_vinculado");
                    if (tgVincObj != null) {
                        r.setTelegramVinculado(((Number) tgVincObj).intValue());
                    }
                    return r;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean vincularTelegramPorCelular(String celular, Long telegramUserId, String telegramUsername) {
        String sql = "UPDATE tbrepartidor SET telegram_user_id = ?, telegram_username = ?, telegram_vinculado = 1 WHERE celular = ?";
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (telegramUserId != null) {
                ps.setLong(1, telegramUserId);
            } else {
                ps.setNull(1, java.sql.Types.BIGINT);
            }
            ps.setString(2, telegramUsername);
            ps.setString(3, celular);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean desvincularTelegramPorId(int idrepartidor) {
        String sql = "UPDATE tbrepartidor SET telegram_user_id = NULL, telegram_username = NULL, telegram_vinculado = 0 WHERE idrepartidor = ?";
        try (Connection conn = ConexionUtil.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idrepartidor);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public int contarRepartidoresActivos() {
        String sql = "SELECT COUNT(*) FROM tbrepartidor WHERE estado = 'DISPONIBLE'";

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

    // Conteo genérico por estado (DISPONIBLE/OCUPADO)
    public int contarRepartidoresPorEstado(String estado) {
        String sql = "SELECT COUNT(*) FROM tbrepartidor WHERE estado = ?";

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
}
