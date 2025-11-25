
package Modelo;

import java.sql.Timestamp;

public class ClsOrden {
    
    private int idorden;
    private int idcliente;
    private String codigoSeguimiento;
    private Timestamp fechaOrden;
    private String estado;
    private Double total;
    private Integer idusuario;
    private Integer idrepartidor;

    public ClsOrden() {
    }

    public ClsOrden(int idorden, int idcliente, String codigoSeguimiento, Timestamp fechaOrden, String estado, Double total, Integer idusuario, Integer idrepartidor) {
        this.idorden = idorden;
        this.idcliente = idcliente;
        this.codigoSeguimiento = codigoSeguimiento;
        this.fechaOrden = fechaOrden;
        this.estado = estado;
        this.total = total;
        this.idusuario = idusuario;
        this.idrepartidor = idrepartidor;
    }

    public int getIdorden() {
        return idorden;
    }

    public void setIdorden(int idorden) {
        this.idorden = idorden;
    }

    public int getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(int idcliente) {
        this.idcliente = idcliente;
    }

    public String getCodigoSeguimiento() {
        return codigoSeguimiento;
    }

    public void setCodigoSeguimiento(String codigoSeguimiento) {
        this.codigoSeguimiento = codigoSeguimiento;
    }

    public Timestamp getFechaOrden() {
        return fechaOrden;
    }

    public void setFechaOrden(Timestamp fechaOrden) {
        this.fechaOrden = fechaOrden;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public Integer getIdusuario() {
        return idusuario;
    }

    public void setIdusuario(Integer idusuario) {
        this.idusuario = idusuario;
    }

    public Integer getIdrepartidor() {
        return idrepartidor;
    }

    public void setIdrepartidor(Integer idrepartidor) {
        this.idrepartidor = idrepartidor;
    }



          
}
