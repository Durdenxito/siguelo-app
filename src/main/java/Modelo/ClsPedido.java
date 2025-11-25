package Modelo;

import java.sql.Timestamp;

public class ClsPedido {
    private int idpedido;
    private int idorden;
    private String descripcion;
    private String direccionRecojo;
    private String direccionEntrega;
    private Double precio;
    private String estado;
    private Timestamp fechaRecogida;
    private Timestamp fechaEntrega;
    private String ruta;

    public ClsPedido() {
    }

    public ClsPedido(int idpedido, int idorden, String descripcion, String direccionRecojo, String direccionEntrega, Double precio, String estado, Timestamp fechaRecogida, Timestamp fechaEntrega, String ruta) {
        this.idpedido = idpedido;
        this.idorden = idorden;
        this.descripcion = descripcion;
        this.direccionRecojo = direccionRecojo;
        this.direccionEntrega = direccionEntrega;
        this.precio = precio;
        this.estado = estado;
        this.fechaRecogida = fechaRecogida;
        this.fechaEntrega = fechaEntrega;
        this.ruta = ruta;
    }

    public int getIdpedido() {
        return idpedido;
    }

    public void setIdpedido(int idpedido) {
        this.idpedido = idpedido;
    }

    public int getIdorden() {
        return idorden;
    }

    public void setIdorden(int idorden) {
        this.idorden = idorden;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDireccionRecojo() {
        return direccionRecojo;
    }

    public void setDireccionRecojo(String direccionRecojo) {
        this.direccionRecojo = direccionRecojo;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Timestamp getFechaRecogida() {
        return fechaRecogida;
    }

    public void setFechaRecogida(Timestamp fechaRecogida) {
        this.fechaRecogida = fechaRecogida;
    }

    public Timestamp getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(Timestamp fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }


}
