package cl.duoc.comida.dao;

import cl.duoc.comida.conexion.ConexionBD;
import cl.duoc.comida.model.Categoria;
import cl.duoc.comida.model.Comida;
import cl.duoc.comida.model.Completo;
import cl.duoc.comida.model.Hamburguesa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ComidaMysqlDAO implements ComidaDAO {

    private static final int TIPO_COMPLETO = 1;
    private static final int TIPO_HAMBURGUESA = 2;

    @Override
    public List<Comida> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT c.id, c.id_tipo, c.codigo, c.nombre, c.precio_base,
                       c.id_categoria,
                       cat.nombre AS categoria_nombre,
                       cat.descripcion AS categoria_descripcion,
                       c.estado, c.tipo_salchicha, c.tipo_carne,
                       c.cantidad_medallones, c.con_extra, c.con_tomate
                FROM comida c
                JOIN categoria cat ON c.id_categoria = cat.id
                ORDER BY c.id
                """;

        List<Comida> comidas = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {

            while (filas.next()) {
                comidas.add(leerComida(filas));
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw error("cargar las comidas", e);
        }

        return comidas;
    }

    @Override
    public void insertar(Comida comida) throws PersistenciaException {
        String sql = """
                INSERT INTO comida(
                    id_tipo, codigo, nombre, precio_base,
                    id_categoria, estado, tipo_salchicha,
                    tipo_carne, cantidad_medallones, con_extra, con_tomate
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            asignarDatos(sentencia, comida);
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new PersistenciaException("No se pudo obtener el ID de la comida.");
                }
                comida.setId(claves.getInt(1));
            }

        } catch (SQLException e) {
            throw error("insertar la comida", e);
        }
    }

    @Override
    public void actualizar(Comida comida) throws PersistenciaException {
        String sql = """
                UPDATE comida
                SET id_tipo = ?, codigo = ?, nombre = ?, precio_base = ?,
                    id_categoria = ?, estado = ?, tipo_salchicha = ?,
                    tipo_carne = ?, cantidad_medallones = ?,
                    con_extra = ?, con_tomate = ?
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            asignarDatos(sentencia, comida);
            sentencia.setInt(12, comida.getId());

            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la comida a actualizar.");
            }

        } catch (SQLException e) {
            throw error("actualizar la comida", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM comida WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la comida a eliminar.");
            }

        } catch (SQLException e) {
            throw error("eliminar la comida", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo, int idExcluir) throws PersistenciaException {
        String sql = "SELECT 1 FROM comida WHERE codigo = ? AND id <> ? LIMIT 1";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);
            sentencia.setInt(2, idExcluir);
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next();
            }

        } catch (SQLException e) {
            throw error("verificar el código de la comida", e);
        }
    }

    private Comida leerComida(ResultSet fila) throws SQLException {
        int id = fila.getInt("id");
        String codigo = fila.getString("codigo");
        String nombre = fila.getString("nombre");
        double precioBase = fila.getDouble("precio_base");

        Categoria categoria = new Categoria(
                fila.getInt("id_categoria"),
                fila.getString("categoria_nombre"),
                fila.getString("categoria_descripcion")
        );

        String estado = fila.getString("estado");

        Comida comida = switch (fila.getInt("id_tipo")) {
            case TIPO_COMPLETO -> new Completo(
                    codigo, nombre, precioBase, categoria,
                    fila.getString("tipo_salchicha"),
                    fila.getBoolean("con_extra"),
                    fila.getBoolean("con_tomate")
            );
            case TIPO_HAMBURGUESA -> new Hamburguesa(
                    codigo, nombre, precioBase, categoria,
                    fila.getString("tipo_carne"),
                    fila.getInt("cantidad_medallones"),
                    fila.getBoolean("con_extra")
            );
            default -> throw new SQLException(
                    "Tipo de comida fuera de las opciones contempladas."
            );
        };

        comida.setId(id);
        comida.setEstado(estado);
        return comida;
    }

    private void asignarDatos(PreparedStatement sentencia, Comida comida)
            throws SQLException {

        sentencia.setString(2, comida.getCodigo());
        sentencia.setString(3, comida.getNombre());
        sentencia.setDouble(4, comida.getPrecioBase());
        sentencia.setInt(5, comida.getCategoria().getId());
        sentencia.setString(6, comida.getEstado());

        if (comida instanceof Completo completo) {
            sentencia.setInt(1, TIPO_COMPLETO);
            sentencia.setString(7, completo.getTipoSalchicha());
            sentencia.setNull(8, Types.VARCHAR);
            sentencia.setNull(9, Types.INTEGER);
            sentencia.setBoolean(10, completo.isConExtra());
            sentencia.setBoolean(11, completo.isConTomate());

        } else if (comida instanceof Hamburguesa hamburguesa) {
            sentencia.setInt(1, TIPO_HAMBURGUESA);
            sentencia.setNull(7, Types.VARCHAR);
            sentencia.setString(8, hamburguesa.getTipoCarne());
            sentencia.setInt(9, hamburguesa.getCantidadMedallones());
            sentencia.setBoolean(10, hamburguesa.isConExtra());
            sentencia.setBoolean(11, false);

        } else {
            throw new SQLException("Tipo de comida fuera de las opciones contempladas.");
        }
    }

    private PersistenciaException error(String operacion, Exception causa) {
        String ayuda = "Verifica la conexión y la configuración de MySQL.";

        if (causa instanceof SQLException sql && sql.getSQLState() != null) {
            ayuda = "No hay conexión con MySQL. Verifica Laragon y la base de datos.";
        }

        return new PersistenciaException(
                "No se pudo " + operacion + ". " + ayuda,
                causa
        );
    }
}