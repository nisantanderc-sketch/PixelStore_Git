package cl.duoc.pixelstore.model;

public enum EstadoVideojuego {
    DISPONIBLE(1, "Disponible"),
    RESERVADO(2, "Reservado"),
    VENDIDO(3, "Vendido");

    private final int id;
    private final String etiqueta;

    EstadoVideojuego(int id, String etiqueta) {
        this.id = id;
        this.etiqueta = etiqueta;
    }

    public int getId() {
        return id;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoVideojuego desdeEtiqueta(String etiqueta) {
        if (etiqueta == null || etiqueta.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un estado válido.");
        }
        for (EstadoVideojuego estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(etiqueta.trim())) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado no válido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
