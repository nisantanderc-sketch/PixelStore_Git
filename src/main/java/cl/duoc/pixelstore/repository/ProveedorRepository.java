package cl.duoc.pixelstore.repository;

import cl.duoc.pixelstore.dao.PersistenciaException;
import cl.duoc.pixelstore.dao.VideojuegoDAO;
import cl.duoc.pixelstore.model.Videojuego;

import java.util.ArrayList;
import java.util.List;

public class VideojuegoRepository {

    private final VideojuegoDAO dao;
    private final List<Videojuego> listaVideojuegos;

    public VideojuegoRepository(VideojuegoDAO dao) {
        this.dao = dao;
        this.listaVideojuegos = new ArrayList<>();
    }

    public List<Videojuego> listarTodos() throws PersistenciaException {
        listaVideojuegos.clear();
        listaVideojuegos.addAll(dao.obtenerTodos());
        return listaVideojuegos;
    }

    public void registrar(Videojuego videojuego) throws PersistenciaException {
        for (Videojuego v : listaVideojuegos) {
            if (v.getCodigo().equalsIgnoreCase(videojuego.getCodigo())) {
                throw new PersistenciaException("El código " + videojuego.getCodigo() + " ya está registrado.");
            }
        }
        dao.insertar(videojuego);
        listaVideojuegos.add(videojuego);
    }

    public void actualizar(Videojuego videojuego) throws PersistenciaException {
        dao.actualizar(videojuego);
        for (int i = 0; i < listaVideojuegos.size(); i++) {
            if (listaVideojuegos.get(i).getCodigo().equalsIgnoreCase(videojuego.getCodigo())) {
                listaVideojuegos.set(i, videojuego);
                break;
            }
        }
    }

    public void eliminar(String codigo) throws PersistenciaException {
        dao.eliminar(codigo);
        for (int i = 0; i < listaVideojuegos.size(); i++) {
            if (listaVideojuegos.get(i).getCodigo().equalsIgnoreCase(codigo)) {
                listaVideojuegos.remove(i);
                break;
            }
        }
    }

    public List<Videojuego> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return new ArrayList<>(listaVideojuegos);
        }
        String filtro = texto.trim().toLowerCase();
        List<Videojuego> resultado = new ArrayList<>();
        for (Videojuego v : listaVideojuegos) {
            boolean porCodigo = v.getCodigo().toLowerCase().contains(filtro);
            boolean porProveedor = v.getProveedor().getNombre().toLowerCase().contains(filtro);
            if (porCodigo || porProveedor) {
                resultado.add(v);
            }
        }
        return resultado;
    }
}

