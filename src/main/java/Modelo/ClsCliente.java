package Modelo;

import java.sql.Timestamp;

public class ClsCliente {
    private int idcliente;
    private String nombres;
    private String celular;
    private Timestamp fechaRegistro;

    public ClsCliente() {
    }

    public ClsCliente(int idcliente, String nombres, String celular, Timestamp fechaRegistro) {
        this.idcliente = idcliente;
        this.nombres = nombres;
        this.celular = celular;
        this.fechaRegistro = fechaRegistro;
    }

    public int getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(int idcliente) {
        this.idcliente = idcliente;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public Timestamp getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Timestamp fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    
    
    
}
