package cl.duoc.pixelstore.model;

public class Proveedor {

    // Atributos privados
    private int idProveedor;
    private String rut;
    private String nombre;
    private String telefono;

    // Constructores
    public Proveedor(String rut, String nombre, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public Proveedor(int idProveedor, String rut, String nombre, String telefono) {
        this(rut, nombre, telefono);
        setIdProveedor(idProveedor);
    }

    // Getters y Setters con validación
    public int getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(int idProveedor) {
        if (idProveedor < 0) {
            throw new IllegalArgumentException("El ID del proveedor no puede ser negativo.");
        }
        this.idProveedor = idProveedor;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del proveedor no puede estar vacío.");
        }
        this.rut = rut.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del proveedor no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Proveedor otro = (Proveedor) obj;
        return this.idProveedor == otro.idProveedor;
    }
}
