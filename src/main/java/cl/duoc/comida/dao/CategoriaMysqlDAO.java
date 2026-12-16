package cl.duoc.comida.dao;

import cl.duoc.comida.conexion.ConexionBD;
import cl.duoc.comida.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoriaMysqlDAO implements CategoriaDAO {

    @Override
    public List<Categoria> obtenerTodas() throws PersistenciaException {
        String sql = "SELECT id, nombre, descripcion FROM categoria ORDER BY id";
        List<Categoria> categorias = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {

            while (filas.next()) {
                categorias.add(new Categoria(
                        filas.getInt("id"),
                        filas.getString("nombre"),
                        filas.getString("descripcion")
                ));
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "No se pudieron cargar las categorías. " + e.getMessage(), e);
        }

        return categorias;
    }

    @Override
    public void insertar(Categoria categoria) throws PersistenciaException {
        String sql = "INSERT INTO categoria(nombre, descripcion) VALUES (?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, categoria.getNombre());
            sentencia.setString(2, categoria.getDescripcion());
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    categoria.setId(claves.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo insertar la categoría. " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeNombre(String nombre) throws PersistenciaException {
        String sql = "SELECT 1 FROM categoria WHERE UPPER(nombre) = UPPER(?) LIMIT 1";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nombre);
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next();
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo verificar la categoría. " + e.getMessage(), e);
        }
    }
}