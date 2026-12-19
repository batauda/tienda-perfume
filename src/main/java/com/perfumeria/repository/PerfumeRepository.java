package com.perfumeria.repository;

import com.perfumeria.dao.PerfumeDAO;
import com.perfumeria.exception.PersistenciaException;
import com.perfumeria.model.Perfume;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Iterator;

/** Centraliza las operaciones sobre los perfumes: base de datos + colección observable. */
public class PerfumeRepository {

    private final PerfumeDAO dao;
    private final ObservableList<Perfume> perfumes = FXCollections.observableArrayList();

    public PerfumeRepository(PerfumeDAO dao) {
        this.dao = dao;
    }

    public ObservableList<Perfume> getPerfumes() {
        return perfumes;
    }

    public void cargarDesdeBD() throws PersistenciaException {
        perfumes.setAll(dao.listar());
    }

    public void agregar(Perfume perfume) throws PersistenciaException {
        dao.insertar(perfume);
        perfumes.add(perfume);
    }

    public void actualizar(Perfume perfume) throws PersistenciaException {
        dao.actualizar(perfume);
        for (int i = 0; i < perfumes.size(); i++) {
            if (perfumes.get(i).getId() == perfume.getId()) {
                perfumes.set(i, perfume);
                return;
            }
        }
    }

    public void eliminar(Perfume perfume) throws PersistenciaException {
        dao.eliminar(perfume.getId());
        perfumes.remove(perfume);
    }

    /** Polimorfismo: cada subtipo calcula su propio precio final. */
    public double calcularValorInventario() {
        double total = 0;
        Iterator<Perfume> it = perfumes.iterator();
        while (it.hasNext()) {
            Perfume p = it.next();
            total += p.calcularPrecioFinal(1) * p.getStock();
        }
        return total;
    }

    public int cantidad() {
        return perfumes.size();
    }
}
