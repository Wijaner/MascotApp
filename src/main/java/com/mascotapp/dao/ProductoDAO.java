package com.mascotapp.dao;

import com.mascotapp.modelo.Producto;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProductoDAO extends GenericoDAOImpl<Producto> { // hereda los metodos de GenericoDAOImpl

    // metodo que crea un nuevo registro en la tabla producto
    @Override
    protected String getConsultaCrear() {
        return "INSERT INTO producto (id_vendedor, nombre, descripcion, precio, stock, categoria, foto_url) VALUES (?, ?, ?, ?, ?, ?, ?)";
    }

    // metodo que obtiene un registro por id
    @Override
    protected String getConsultaLeer() {
        return "SELECT * FROM producto WHERE id = ?";
    }

    // metodo que actualiza un registro
    @Override
    protected String getConsultaActualizar() {
        return "UPDATE producto SET id_vendedor=?, nombre=?, descripcion=?, precio=?, stock=?, categoria=?, foto_url=? WHERE id=?";
    }

    // metodo que elimina un registro
    @Override
    protected String getConsultaEliminar() {
        return "DELETE FROM producto WHERE id = ?";
    }

    // metodo que lista todos los registros
    @Override
    protected String getConsultaListarTodos() {
        return "SELECT p.*, u.primer_nombre, u.primer_apellido FROM producto p LEFT JOIN usuario u ON p.id_vendedor = u.id";
    }

    // metodo que establece los parametros para crear un registro
    @Override
    protected void establecerParametrosCrear(PreparedStatement ps, Producto entidad) throws SQLException {
        ps.setInt(1, entidad.getIdVendedor());
        ps.setString(2, entidad.getNombre());
        ps.setString(3, entidad.getDescripcion());
        ps.setDouble(4, entidad.getPrecio());
        ps.setInt(5, entidad.getStock());
        ps.setString(6, entidad.getCategoria());
        ps.setString(7, entidad.getFotoUrl());
    }

    // metodo que establece los parametros para actualizar un registro
    @Override
    protected void establecerParametrosActualizar(PreparedStatement ps, Producto entidad) throws SQLException {
        ps.setInt(1, entidad.getIdVendedor());
        ps.setString(2, entidad.getNombre());
        ps.setString(3, entidad.getDescripcion());
        ps.setDouble(4, entidad.getPrecio());
        ps.setInt(5, entidad.getStock());
        ps.setString(6, entidad.getCategoria());
        ps.setString(7, entidad.getFotoUrl());
        ps.setInt(8, entidad.getId());
    }

    // metodo que convierte una fila de la tabla producto en un objeto Producto
    @Override
    protected Producto mapearResultSetAEntidad(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setIdVendedor(rs.getInt("id_vendedor"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getDouble("precio"));
        p.setStock(rs.getInt("stock"));
        p.setCategoria(rs.getString("categoria"));
        p.setFotoUrl(rs.getString("foto_url"));
        p.setFechaRegistro(rs.getTimestamp("fecha_registro"));

        // Mapear nombre del vendedor si existe (en listas con join)
        try {
            String pNombre = rs.getString("primer_nombre");
            String pApellido = rs.getString("primer_apellido");
            if (pNombre != null) {
                p.setNombreVendedor(pNombre + " " + (pApellido != null ? pApellido : ""));
            }
        } catch (SQLException e) { // este try-catch es para evitar errores si la columna no existe
            // Ignorar si la columna no existe (en consultas simples como leer por ID)
        }

        return p;
    }
}
