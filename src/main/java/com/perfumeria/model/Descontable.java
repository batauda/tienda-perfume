package com.perfumeria.model;

import com.perfumeria.exception.DescuentoInvalidoException;

public interface Descontable {

    /** Porcentaje máximo de descuento permitido (0 a 100). */
    double getDescuentoMaximo();

    double calcularPrecioConDescuento(double porcentaje) throws DescuentoInvalidoException;
}
