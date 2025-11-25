
package Interfaces;

import Modelo.ClsUsuario;
import java.util.List;

public interface IUsuarioDAO {
    public ClsUsuario validarUsuario(String nickname, String password);
    public boolean registrarUsuario(ClsUsuario usuario);
    public List<ClsUsuario> listarUsuarios();
    public ClsUsuario obtenerUsuarioPorId(int idusuario);
    public boolean actualizarUsuario(ClsUsuario usuario);
    public boolean actualizarUsuarioSinPassword(ClsUsuario usuario);
    public boolean eliminarUsuario(int isusuario);
    public int registrarUsuarioConRetorno(ClsUsuario usuario);
    
}
