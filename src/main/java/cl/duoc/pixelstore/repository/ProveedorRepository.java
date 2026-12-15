package cl.duoc.pixelstore.repository;

import cl.duoc.pixelstore.dao.PersistenciaException;
import cl.duoc.pixelstore.dao.ProveedorDAO;
import cl.duoc.pixelstore.model.Proveedor;
import java.util.List;

public class ProveedorRepository {

    private final ProveedorDAO dao;

    public ProveedorRepository(ProveedorDAO dao) {
        this.dao = dao;
    }

    public List<Proveedor> listarTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }
}
