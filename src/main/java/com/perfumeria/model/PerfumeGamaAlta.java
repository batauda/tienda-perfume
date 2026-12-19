package com.perfumeria.model;

public class PerfumeGamaAlta extends Perfume {

    private static final double RECARGO = 0.20;
    private static final double DESCUENTO_MAXIMO = 5.0;

    public PerfumeGamaAlta(int id, String nombre, String marca, int mililitros, double precioBase, int stock) {
        super(id, nombre, marca, mililitros, precioBase, stock);
    }

    @Override
    public String getGama() {
        return "ALTA";
    }

    @Override
    public String getDescripcionGama() {
        return "Gama alta: perfumería exclusiva, recargo del 20%";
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
