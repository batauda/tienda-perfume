package com.perfumeria.model;

public class PerfumeGamaMedia extends Perfume {

    private static final double RECARGO = 0.10;
    private static final double DESCUENTO_MAXIMO = 10.0;

    public PerfumeGamaMedia(int id, String nombre, String marca, int mililitros, double precioBase, int stock) {
        super(id, nombre, marca, mililitros, precioBase, stock);
    }

    @Override
    public String getGama() {
        return "MEDIA";
    }

    @Override
    public String getDescripcionGama() {
        return "Gama media: perfumería de diseñador, recargo del 10%";
    }

    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase() * (1 + RECARGO);
    }

    @Override
    public double getDescuentoMaximo() {
        return DESCUENTO_MAXIMO;
    }
}
