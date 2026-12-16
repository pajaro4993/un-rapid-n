package cl.duoc.comida.repository;

import cl.duoc.comida.dao.CategoriaDAO;
import cl.duoc.comida.dao.ComidaDAO;
import cl.duoc.comida.dao.PersistenciaException;
import cl.duoc.comida.model.Categoria;
import cl.duoc.comida.model.Comida;
import cl.duoc.comida.model.Completo;
import cl.duoc.comida.model.EstadoComida;

import java.util.ArrayList;
import java.util.List;

public class ComidaRepository {

    public static final int MAX_COMIDAS_POR_CATEGORIA = 10;
    public static final int MAX_COMPLETOS_NO_AGOTADOS = 8;
    public static final int MAX_HAMBURGUESAS_NO_AGOTADAS = 8;

    private final ComidaDAO comidaDAO;
    private final CategoriaDAO categoriaDAO;
    private final List<Comida> comidas = new ArrayList<>();

    public ComidaRepository(ComidaDAO comidaDAO, CategoriaDAO categoriaDAO) {
        this.comidaDAO = comidaDAO;
        this.categoriaDAO = categoriaDAO;
    }

    public List<Comida> listarTodas() throws PersistenciaException {
        comidas.clear();
        comidas.addAll(comidaDAO.obtenerTodos());
        return new ArrayList<>(comidas);
    }

    public void registrar(Comida comida) throws PersistenciaException {
        validarComida(comida);

        if (comidaDAO.existeCodigo(comida.getCodigo(), 0)) {
            throw new PersistenciaException(
                    "Ya existe una comida con el código " + comida.getCodigo() + "."
            );
        }

        int cantidadCategoria = 0;
        for (Comida c : comidas) {
            if (c.getCategoria().getId() == comida.getCategoria().getId()) {
                cantidadCategoria++;
            }
        }
        if (cantidadCategoria >= MAX_COMIDAS_POR_CATEGORIA) {
            throw new PersistenciaException(
                    "La categoría " + comida.getCategoria().getNombre()
                            + " alcanzó el máximo de " + MAX_COMIDAS_POR_CATEGORIA + " comidas."
            );
        }

        if (!EstadoComida.AGOTADO.equals(comida.getEstado())) {
            int noAgotadosMismoTipo = 0;
            for (Comida c : comidas) {
                if (c.getTipo().equals(comida.getTipo())
                        && !EstadoComida.AGOTADO.equals(c.getEstado())) {
                    noAgotadosMismoTipo++;
                }
            }

            int maximo = comida instanceof Completo
                    ? MAX_COMPLETOS_NO_AGOTADOS
                    : MAX_HAMBURGUESAS_NO_AGOTADAS;

            if (noAgotadosMismoTipo >= maximo) {
                throw new PersistenciaException(
                        "Se alcanzó la capacidad máxima de " + maximo
                                + " " + comida.getTipo().toLowerCase() + " no agotados."
                );
            }
        }

        comidaDAO.insertar(comida);
        comidas.add(comida);
    }

    public void actualizar(Comida comida) throws PersistenciaException {
        validarComida(comida);

        if (comidaDAO.existeCodigo(comida.getCodigo(), comida.getId())) {
            throw new PersistenciaException(
                    "Ya existe otra comida con el código " + comida.getCodigo() + "."
            );
        }

        comidaDAO.actualizar(comida);

        for (int i = 0; i < comidas.size(); i++) {
            if (comidas.get(i).getId() == comida.getId()) {
                comidas.set(i, comida);
                break;
            }
        }
    }

    public void eliminar(int id) throws PersistenciaException {
        comidaDAO.eliminar(id);
        comidas.removeIf(c -> c.getId() == id);
    }

    public List<Categoria> listarCategorias() throws PersistenciaException {
        return categoriaDAO.obtenerTodas();
    }

    public Categoria registrarCategoria(Categoria categoria) throws PersistenciaException {
        if (categoriaDAO.existeNombre(categoria.getNombre())) {
            throw new PersistenciaException(
                    "Ya existe una categoría con el nombre " + categoria.getNombre() + "."
            );
        }
        categoriaDAO.insertar(categoria);
        return categoria;
    }

    public int contarComidas() {
        return comidas.size();
    }

    public double calcularTotalVenta() {
        double total = 0;
        for (Comida c : comidas) {
            total += c.calcularCostoVenta();
        }
        return total;
    }

    private void validarComida(Comida comida) throws PersistenciaException {
        if (comida == null) {
            throw new PersistenciaException("La comida no puede ser nula.");
        }
        if (comida.getCategoria() == null || comida.getCategoria().getId() <= 0) {
            throw new PersistenciaException("Debe seleccionar una categoría válida.");
        }
    }
}