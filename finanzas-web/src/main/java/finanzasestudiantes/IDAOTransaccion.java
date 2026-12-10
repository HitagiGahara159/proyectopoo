package finanzasestudiantes;

import java.util.List;

public interface IDAOTransaccion {
    void crear(Transaccion transaccion);
    List<Transaccion> listar();
}