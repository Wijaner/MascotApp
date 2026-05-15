package com.mascotapp.dao;

import com.mascotapp.config.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/* Esta es una clase generica para que sirva para cualquier modelo (Usuario, Mascota, etc). 
    Es una clase abstracta y aqui contruimos el CRUD que luego van a usar los DAO  para hacer las consultas a la base de datos.
 */
public abstract class GenericoDAOImpl<T> implements GenericoDAO<T> {

    // Metodos que los DAOs van a heredar y definir
    protected abstract String getConsultaCrear();

    protected abstract String getConsultaLeer();

    protected abstract String getConsultaActualizar();

    protected abstract String getConsultaEliminar();

    protected abstract String getConsultaListarTodos();

    // Metodos para meter los datos en los "?" que son los parametros del SQL
    protected abstract void establecerParametrosCrear(PreparedStatement ps, T entidad) throws SQLException;

    protected abstract void establecerParametrosActualizar(PreparedStatement ps, T entidad) throws SQLException;

    // Metodo para convertir una fila de la DB en un objeto Java
    protected abstract T mapearResultSetAEntidad(ResultSet rs) throws SQLException;

    @Override
    public boolean crear(T entidad) {
        // Usamos ConexionBD aqui reutilizando la clase ConexionBD para obtener la
        // conexion a la base de datos
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(getConsultaCrear())) {
            establecerParametrosCrear(ps, entidad);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error SQL en crear: " + e.getMessage());
        }
    }

    // Metodo para obtener un registro por id
    @Override
    public T leer(int id) {
        T entidad = null;
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(getConsultaLeer())) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    entidad = mapearResultSetAEntidad(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entidad;
    }

    // Metodo para actualizar un registro
    @Override
    public boolean actualizar(T entidad) {
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(getConsultaActualizar())) {
            establecerParametrosActualizar(ps, entidad);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Metodo para eliminar un registro
    @Override
    public boolean eliminar(int id) {
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(getConsultaEliminar())) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Metodo para listar todos los registros
    @Override
    public List<T> listarTodos() {
        List<T> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(getConsultaListarTodos());
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearResultSetAEntidad(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
