package cl.duoc.pixelstore.dao;

import cl.duoc.pixelstore.conexion.ConexionBD;
import cl.duoc.pixelstore.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VideojuegoDAOImpl implements VideojuegoDAO {

    @Override
    public List<Videojuego> obtenerTodos() throws PersistenciaException {
        List<Videojuego> lista = new ArrayList<>();
        String sql = "SELECT v.codigo, t.descripcion AS tipo, e.descripcion AS estado, "
                + "v.titulo, v.anio_lanzamiento, v.precio_base, "
                + "v.plataforma, v.caja_original, v.tamano_gb, v.requiere_suscripcion, "
                + "p.id_proveedor, p.rut, p.nombre AS nombre_proveedor, p.telefono "
                + "FROM videojuego v "
                + "INNER JOIN tipo_videojuego t ON v.id_tipo = t.id_tipo "
                + "INNER JOIN estado_videojuego e ON v.id_estado = e.id_estado "
                + "INNER JOIN proveedor p ON v.id_proveedor = p.id_proveedor "
                + "ORDER BY v.codigo";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                Proveedor proveedor = new Proveedor(
                        rs.getInt("id_proveedor"),
                        rs.getString("rut"),
                        rs.getString("nombre_proveedor"),
                        rs.getString("telefono")
                );

                EstadoVideojuego estado = EstadoVideojuego.desdeEtiqueta(rs.getString("estado"));
                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo");
                String titulo = rs.getString("titulo");
                int anio = rs.getInt("anio_lanzamiento");
                double precioBase = rs.getDouble("precio_base");

                if (JuegoFisico.TIPO.equals(tipo)) {
                    String plataforma = rs.getString("plataforma");
                    boolean caja = rs.getBoolean("caja_original");
                    lista.add(new JuegoFisico(codigo, titulo, anio, precioBase, estado, proveedor, plataforma, caja));
                } else if (JuegoDigital.TIPO.equals(tipo)) {
                    double tamano = rs.getDouble("tamano_gb");
                    boolean suscripcion = rs.getBoolean("requiere_suscripcion");
                    lista.add(new JuegoDigital(codigo, titulo, anio, precioBase, estado, proveedor, tamano, suscripcion));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al leer videojuegos de la base de datos.", e);
        }
        return lista;
    }

    @Override
    public void insertar(Videojuego videojuego) throws PersistenciaException {
        String sql = "INSERT INTO videojuego (codigo, id_tipo, id_estado, id_proveedor, titulo, anio_lanzamiento, "
                + "precio_base, plataforma, caja_original, tamano_gb, requiere_suscripcion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, videojuego.getCodigo());
            if (videojuego instanceof JuegoFisico) {
                pst.setInt(2, 1);
            } else {
                pst.setInt(2, 2);
            }
            pst.setInt(3, videojuego.getEstado().getId());
            pst.setInt(4, videojuego.getProveedor().getIdProveedor());
            pst.setString(5, videojuego.getTitulo());
            pst.setInt(6, videojuego.getAnioLanzamiento());
            pst.setDouble(7, videojuego.getPrecioBase());

            if (videojuego instanceof JuegoFisico) {
                JuegoFisico fisico = (JuegoFisico) videojuego;
                pst.setString(8, fisico.getPlataforma());
                pst.setBoolean(9, fisico.isCajaOriginal());
                pst.setNull(10, Types.DECIMAL);
                pst.setNull(11, Types.BOOLEAN);
            } else {
                JuegoDigital digital = (JuegoDigital) videojuego;
                pst.setNull(8, Types.VARCHAR);
                pst.setNull(9, Types.BOOLEAN);
                pst.setDouble(10, digital.getTamanoGb());
                pst.setBoolean(11, digital.isRequiereSuscripcion());
            }

            int filas = pst.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo guardar el videojuego.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un videojuego con el código " + videojuego.getCodigo() + ".", e);
            }
            throw new PersistenciaException("Error al guardar en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Videojuego videojuego) throws PersistenciaException {
        String sql = "UPDATE videojuego SET id_estado = ?, id_proveedor = ?, titulo = ?, "
                + "anio_lanzamiento = ?, precio_base = ?, plataforma = ?, caja_original = ?, "
                + "tamano_gb = ?, requiere_suscripcion = ? WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, videojuego.getEstado().getId());
            pst.setInt(2, videojuego.getProveedor().getIdProveedor());
            pst.setString(3, videojuego.getTitulo());
            pst.setInt(4, videojuego.getAnioLanzamiento());
            pst.setDouble(5, videojuego.getPrecioBase());

            if (videojuego instanceof JuegoFisico) {
                JuegoFisico fisico = (JuegoFisico) videojuego;
                pst.setString(6, fisico.getPlataforma());
                pst.setBoolean(7, fisico.isCajaOriginal());
                pst.setNull(8, Types.DECIMAL);
                pst.setNull(9, Types.BOOLEAN);
            } else {
                JuegoDigital digital = (JuegoDigital) videojuego;
                pst.setNull(6, Types.VARCHAR);
                pst.setNull(7, Types.BOOLEAN);
                pst.setDouble(8, digital.getTamanoGb());
                pst.setBoolean(9, digital.isRequiereSuscripcion());
            }

            pst.setString(10, videojuego.getCodigo());

            int filas = pst.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el videojuego para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM videojuego WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, codigo);
            int filas = pst.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el videojuego para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar en la base de datos.", e);
        }
    }
}
