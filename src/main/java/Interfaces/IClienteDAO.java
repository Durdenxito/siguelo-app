package Interfaces;

import Modelo.ClsCliente;
import java.util.List;

public interface IClienteDAO {
    public boolean registrarCliente(ClsCliente cliente);
    public int registrarClienteConRetorno(ClsCliente cliente);
    public ClsCliente buscarClientePorCelular(String celular);
    public ClsCliente obtenerClientePorId(int idcliente);
    public List<ClsCliente> listarClientes();
    public boolean actualizarCliente(ClsCliente cliente);
}
