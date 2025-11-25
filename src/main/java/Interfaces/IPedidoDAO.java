package Interfaces;

import Modelo.ClsPedido;
import java.util.List;

public interface IPedidoDAO {
    public boolean registrarPedido(ClsPedido pedido);
    public int registrarPedidoConRetorno(ClsPedido pedido);
    public ClsPedido obtenerPedidoPorId(int idpedido);
    public List<ClsPedido> listarPedidosPorOrden(int idorden);
    public List<ClsPedido> listarPedidos();
    public boolean actualizarPedido(ClsPedido pedido);
    public boolean cambiarEstadoPedido(int idpedido, String estado);
}
