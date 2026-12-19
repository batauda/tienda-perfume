package com.perfumeria.model;

import com.perfumeria.exception.DescuentoInvalidoException;

public abstract class Perfume implements Descontable {

    private int id;
    private String nombre;
    private String marca;
    private int mililitros;
    private double precioBase;
    private int stock;

    protected Perfume(int id, String nombre, String marca, int mililitros, double precioBase, int stock) {
        this.id = id;
        setNombre(nombre);
        setMarca(marca);
        setMililitros(mililitros);
        setPrecioBase(precioBase);
        setStock(stock);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getMarca() {
        return marca;
    }

    public final void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public int getMililitros() {
        return mililitros;
    }

    public final void setMililitros(int mililitros) {
        if (mililitros <= 0) {
            throw new IllegalArgumentException("Los mililitros deben ser mayores a 0.");
        }
        this.mililitros = mililitros;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public final void setPrecioBase(double precioBase) {
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor a 0.");
        }
        this.precioBase = precioBase;
    }

    public int getStock() {
        return stock;
    }

    public final void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        this.stock = stock;
    }

    public abstract String getGama();

    public abstract String getDescripcionGama();

    /** Precio de venta de una unidad. Las gamas lo redefinen con su propio recargo. */
    public double calcularPrecioFinal() {
        return precioBase;
    }

    /** Sobrecarga: precio total para una cantidad de unidades. */
    public double calcularPrecioFinal(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
        }
        return calcularPrecioFinal() * cantidad;
    }

    @Override
    public double calcularPrecioConDescuento(double porcentaje) throws DescuentoInvalidoException {
        if (porcentaje < 0 || porcentaje > getDescuentoMaximo()) {
            throw new DescuentoInvalidoException("El descuento debe estar entre 0% y "
                    + getDescuentoMaximo() + "% para la gama " + getGama() + ".");
        }
        return calcularPrecioFinal() * (1 - porcentaje / 100);
    }

    @Override
    public String toString() {
        return nombre + " (" + marca + ", " + mililitros + " ml, gama " + getGama() + ")";
    }
}
