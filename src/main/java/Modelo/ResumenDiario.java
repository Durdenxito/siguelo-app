package Modelo;

import java.time.LocalDate;

public class ResumenDiario {
    private Integer id;
    private LocalDate fecha;
    private int ordenes;
    private int completadas;
    private int canceladas;
    private double ingresos;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public int getOrdenes() { return ordenes; }
    public void setOrdenes(int ordenes) { this.ordenes = ordenes; }

    public int getCompletadas() { return completadas; }
    public void setCompletadas(int completadas) { this.completadas = completadas; }

    public int getCanceladas() { return canceladas; }
    public void setCanceladas(int canceladas) { this.canceladas = canceladas; }

    public double getIngresos() { return ingresos; }
    public void setIngresos(double ingresos) { this.ingresos = ingresos; }
}