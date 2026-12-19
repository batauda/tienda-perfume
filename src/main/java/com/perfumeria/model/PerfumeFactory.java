package com.perfumeria.model;

public final class PerfumeFactory {

    private PerfumeFactory() {
    }

    public static Perfume crear(String gama, int id, String nombre, String marca,
                                int mililitros, double precioBase, int stock) {
        if (gama == null) {
            throw new IllegalArgumentException("La gama es obligatoria.");
        }
        return switch (gama) {
            case "ALTA" -> new PerfumeGamaAlta(id, nombre, marca, mililitros, precioBase, stock);
            case "MEDIA" -> new PerfumeGamaMedia(id, nombre, marca, mililitros, precioBase, stock);
            case "BAJA" -> new PerfumeGamaBaja(id, nombre, marca, mililitros, precioBase, stock);
            default -> throw new IllegalArgumentException("Gama desconocida: " + gama);
        };
    }
}
