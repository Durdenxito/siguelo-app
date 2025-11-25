
package Interfaces;

import Modelo.ClsEmpleado;
import java.util.List;

public interface IEmpleadoDAO {
    
    public boolean registrarEmpleado(ClsEmpleado empleado);
    public int registrarEmpleadoConRetorno(ClsEmpleado empleado); 
    public List<ClsEmpleado> listarEmpleados();
    public ClsEmpleado obtenerEmpleadoPorId(int idempleado);
    public boolean actualizarEmpleado(ClsEmpleado empleado);

}
