package cl.duoc.comida.dao;

import cl.duoc.comida.model.Comida;

import java.util.List;

public interface ComidaDAO {

    List<Comida> obtenerTodos() throws PersistenciaException;

    void insertar(Comida comida) throws PersistenciaException;

    void actualizar(Comida comida) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    boolean existeCodigo(String codigo, int idExcluir) throws PersistenciaException;

}