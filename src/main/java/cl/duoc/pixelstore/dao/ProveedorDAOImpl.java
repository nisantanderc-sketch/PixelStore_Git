package cl.duoc.pixelstore.dao;

import cl.duoc.pixelstore.conexion.ConexionBD;
import cl.duoc.pixelstore.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAOImpl implements ProveedorDAO {

    @Override
    public List<Proveedor> obtenerTodos() throws PersistenciaException {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT id_proveedor, rut, nombre, telefono FROM proveedor ORDER BY nombre";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_proveedor");
                String rut = rs.getString("rut");
                String nombre = rs.getString("nombre");
                String telefono = rs.getString("telefono");
                lista.add(new Proveedor(id, rut, nombre, telefono));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al leer proveedores desde la base de datos.", e);
        }
        return lista;
    }
}
