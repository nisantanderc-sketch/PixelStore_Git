package cl.duoc.pixelstore.dao;

import cl.duoc.pixelstore.model.Proveedor;
import java.util.List;

public interface ProveedorDAO {
    List<Proveedor> obtenerTodos() throws PersistenciaException;
}
