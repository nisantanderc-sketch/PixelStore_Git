package cl.duoc.pixelstore.dao;

import cl.duoc.pixelstore.model.Videojuego;
import java.util.List;

public interface VideojuegoDAO {
    List<Videojuego> obtenerTodos() throws PersistenciaException;
    void insertar(Videojuego videojuego) throws PersistenciaException;
    void actualizar(Videojuego videojuego) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
