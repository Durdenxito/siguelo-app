/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Interfaces;

import Modelo.ClsOrden;
import java.util.List;

public interface IOrdenDAO {
    public boolean registrarOrden(ClsOrden orden);
    public int registrarOrdenConRetorno(ClsOrden orden);
    public ClsOrden obtenerOrdenPorId(int idorden);
    public ClsOrden obtenerOrdenPorCodigo(String codigoSeguimiento);
    public List<ClsOrden> listarOrdenes();
    public List<ClsOrden> listarOrdenesPorEstado(String estado);
    public List<ClsOrden> listarOrdenesPorCliente(int idcliente);
    public boolean actualizarOrden(ClsOrden orden);
    public boolean asignarRepartidor(int idorden, int idrepartidor);
    public boolean cambiarEstadoOrden(int idorden, String estado);
    public ClsOrden obtenerOrdenActivaPorRepartidor(int idrepartidor);
}
