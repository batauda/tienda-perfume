package com.perfumeria.model;

public class PerfumeGamaBaja extends Perfume {

    private static final double RECARGO = 0.05;
    private static final double DESCUENTO_MAXIMO = 20.0;

    public PerfumeGamaBaja(int id, String nombre, String marca, int mililitros, double precioBase, int stock) {
        super(id, nombre, marca, mililitros, precioBase, stock);
    }

    @Override
    public String getGama() {
        return "BAJA";
    }

    @Override
    public String getDescripcionGama() {
        return "Gama baja: perfumería económica, recargo del 5%";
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
