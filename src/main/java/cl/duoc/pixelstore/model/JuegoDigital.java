package cl.duoc.pixelstore.model;

public class JuegoDigital extends Videojuego {

    public static final String TIPO = "Digital";
    public static final double TAMANO_MIN = 0.5;
    public static final double TAMANO_MAX = 500.0;
    private static final double DESCUENTO_DIGITAL = 0.10;
    private static final double RECARGO_SUSCRIPCION = 2500;

    // Atributos propios
    private double tamanoGb;
    private boolean requiereSuscripcion;

    // Constructor
    public JuegoDigital(String codigo, String titulo, int anioLanzamiento, double precioBase,
                        EstadoVideojuego estado, Proveedor proveedor,
                        double tamanoGb, boolean requiereSuscripcion) {
        super(codigo, titulo, anioLanzamiento, precioBase, estado, proveedor);
        setTamanoGb(tamanoGb);
        this.requiereSuscripcion = requiereSuscripcion;
    }

    // Getters y Setters
    public double getTamanoGb() {
        return tamanoGb;
    }

    public void setTamanoGb(double tamanoGb) {
        if (tamanoGb < TAMANO_MIN || tamanoGb > TAMANO_MAX) {
            throw new IllegalArgumentException("El tamaño debe estar entre 0,5 GB y 500 GB.");
        }
        this.tamanoGb = tamanoGb;
    }

    public boolean isRequiereSuscripcion() {
        return requiereSuscripcion;
    }

    public void setRequiereSuscripcion(boolean requiereSuscripcion) {
        this.requiereSuscripcion = requiereSuscripcion;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase() - (getPrecioBase() * DESCUENTO_DIGITAL);
        if (requiereSuscripcion) {
            precio += RECARGO_SUSCRIPCION;
        }
        return precio;
    }

    @Override
    public String obtenerDetalleComercial() {
        String texto = tamanoGb + " GB";
        if (requiereSuscripcion) {
            return texto + " (Con suscripción)";
        } else {
            return texto + " (Sin suscripción)";
        }
    }
}
