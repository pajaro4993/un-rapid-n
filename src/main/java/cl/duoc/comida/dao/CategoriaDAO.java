package cl.duoc.comida.dao;

import cl.duoc.comida.model.Categoria;

import java.util.List;

public interface CategoriaDAO {

    List<Categoria> obtenerTodas() throws PersistenciaException;

    void insertar(Categoria categoria) throws PersistenciaException;

    boolean existeNombre(String nombre) throws PersistenciaException;
}