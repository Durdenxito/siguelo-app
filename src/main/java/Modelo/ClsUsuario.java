package Modelo;


public class ClsUsuario {
    private int idusuario;
    private String nickname;
    private String password;
    private String rol;
    private Integer idempleado;

    public ClsUsuario() {
    }

    public ClsUsuario(int idusuario, String nickname, String password, String rol, Integer idempleado) {
        this.idusuario = idusuario;
        this.nickname = nickname;
        this.password = password;
        this.rol = rol;
        this.idempleado = idempleado;
    }

    public int getIdusuario() {
        return idusuario;
    }

    public void setIdusuario(int idusuario) {
        this.idusuario = idusuario;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Integer getIdempleado() {
        return idempleado;
    }

    public void setIdempleado(Integer idempleado) {
        this.idempleado = idempleado;
    }

    
    
}
