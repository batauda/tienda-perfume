package com.perfumeria.dao;

import com.perfumeria.exception.PersistenciaException;
import com.perfumeria.model.Perfume;

import java.util.List;

/** Contrato de acceso a datos de los perfumes. */
public interface PerfumeDAO {

    List<Perfume> listar() throws PersistenciaException;

    void insertar(Perfume perfume) throws PersistenciaException;

    void actualizar(Perfume perfume) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
