package cl.duoc.pixelstore.model;

public abstract class Videojuego implements Comercializable {

    // Constantes de validación
    public static final int ANIO_MINIMO = 1980;
    public static final int ANIO_MAXIMO = 2026;
    public static final String PATRON_CODIGO = "^VID-\\d{4}$";

    // Atributos comunes
    private String codigo;
    private String titulo;
    private int anioLanzamiento;
    private double precioBase;
    private EstadoVideojuego estado;
    private Proveedor proveedor;

    // Constructor
    protected Videojuego(String codigo, String titulo, int anioLanzamiento,
                         double precioBase, EstadoVideojuego estado, Proveedor proveedor) {
        setCodigo(codigo);
        setTitulo(titulo);
        setAnioLanzamiento(anioLanzamiento);
        setPrecioBase(precioBase);
        setEstado(estado);
        setProveedor(proveedor);
    }

    // Getters y Setters
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase().matches(PATRON_CODIGO)) {
            throw new IllegalArgumentException("El código debe tener formato VID-0000 (ej: VID-1004).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        if (anioLanzamiento < ANIO_MINIMO || anioLanzamiento > ANIO_MAXIMO) {
            throw new IllegalArgumentException("El año debe estar entre 1980 y 2026.");
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor que cero.");
        }
        this.precioBase = precioBase;
    }

    public EstadoVideojuego getEstado() {
        return estado;
    }

    public void setEstado(EstadoVideojuego estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe seleccionar un estado.");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("Debe seleccionar un proveedor.");
        }
        this.proveedor = proveedor;
    }

    // Métodos abstractos para polimorfismo
    public abstract String getTipo();

    public abstract double calcularPrecioFinal();

    // Sobrecarga de método (aplicar un descuento porcentual opcional)
    public double calcularPrecioFinal(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 50) {
            throw new IllegalArgumentException("El descuento debe estar entre 0% y 50%.");
        }
        double precio = calcularPrecioFinal();
        return precio - (precio * (porcentajeDescuento / 100.0));
    }

    @Override
    public boolean estaDisponibleParaVenta() {
        return this.estado == EstadoVideojuego.DISPONIBLE;
    }
}

