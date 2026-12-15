package cl.duoc.pixelstore.model;

import java.util.List;

public class JuegoFisico extends Videojuego {

    public static final String TIPO = "Físico";
    public static final List<String> PLATAFORMAS = List.of("PS5", "Nintendo Switch", "Xbox Series");
    private static final double RECARGO_CAJA = 3500;
    private static final double DESCUENTO_SIN_CAJA = 2000;

    // Atributos propios
    private String plataforma;
    private boolean cajaOriginal;

    // Constructor
    public JuegoFisico(String codigo, String titulo, int anioLanzamiento, double precioBase,
                       EstadoVideojuego estado, Proveedor proveedor,
                       String plataforma, boolean cajaOriginal) {
        super(codigo, titulo, anioLanzamiento, precioBase, estado, proveedor);
        setPlataforma(plataforma);
        this.cajaOriginal = cajaOriginal;
    }

    // Getters y Setters
    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        if (plataforma == null || !PLATAFORMAS.contains(plataforma)) {
            throw new IllegalArgumentException("Seleccione una plataforma válida.");
        }
        this.plataforma = plataforma;
    }

    public boolean isCajaOriginal() {
        return cajaOriginal;
    }

    public void setCajaOriginal(boolean cajaOriginal) {
        this.cajaOriginal = cajaOriginal;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        if (cajaOriginal) {
            return getPrecioBase() + RECARGO_CAJA;
        } else {
            return Math.max(1000, getPrecioBase() - DESCUENTO_SIN_CAJA);
        }
    }

    @Override
    public String obtenerDetalleComercial() {
        if (cajaOriginal) {
            return plataforma + " (Con caja)";
        } else {
            return plataforma + " (Sin caja)";
        }
    }
}

