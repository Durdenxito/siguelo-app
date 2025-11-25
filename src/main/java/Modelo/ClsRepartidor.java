
package Modelo;


public class ClsRepartidor {
    private int idrepartidor;
    private String nombres;
    private String apellidos;
    private String dni;
    private String celular;
    private String estado; 
    // Campos de integración con Telegram
    private Long telegramUserId; // puede ser null hasta que se vincule
    private String telegramUsername; // opcional
    private Integer telegramVinculado; // 0/1

    public ClsRepartidor() {
    }

    public ClsRepartidor(int idrepartidor, String nombres, String apellidos, String dni, String celular, String estado, Long telegramUserId, String telegramUsername, Integer telegramVinculado) {
        this.idrepartidor = idrepartidor;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dni = dni;
        this.celular = celular;
        this.estado = estado;
        this.telegramUserId = telegramUserId;
        this.telegramUsername = telegramUsername;
        this.telegramVinculado = telegramVinculado;
    }

    public int getIdrepartidor() {
        return idrepartidor;
    }

    public void setIdrepartidor(int idrepartidor) {
        this.idrepartidor = idrepartidor;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Long getTelegramUserId() {
        return telegramUserId;
    }

    public void setTelegramUserId(Long telegramUserId) {
        this.telegramUserId = telegramUserId;
    }

    public String getTelegramUsername() {
        return telegramUsername;
    }

    public void setTelegramUsername(String telegramUsername) {
        this.telegramUsername = telegramUsername;
    }

    public Integer getTelegramVinculado() {
        return telegramVinculado;
    }

    public void setTelegramVinculado(Integer telegramVinculado) {
        this.telegramVinculado = telegramVinculado;
    }

   
}
