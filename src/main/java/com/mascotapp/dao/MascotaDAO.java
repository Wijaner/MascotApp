package com.mascotapp.dao;

import com.mascotapp.modelo.Mascota;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MascotaDAO extends GenericoDAOImpl<Mascota> { // hereda los metodos de GenericoDAOImpl mediante una extension

    // metodo que crea un nuevo registro en la tabla mascota
    @Override
    protected String getConsultaCrear() {
        return "INSERT INTO mascota (id_usuario, nombre, especie, raza, fecha_nacimiento, foto_url) VALUES (?, ?, ?, ?, ?, ?)";
    }
    
    // metodo que obtiene un registro por id
    @Override
    protected String getConsultaLeer() {
        return "SELECT * FROM mascota WHERE id = ?";
    }

    // metodo que actualiza un registro
    @Override
    protected String getConsultaActualizar() {
        return "UPDATE mascota SET id_usuario=?, nombre=?, especie=?, raza=?, fecha_nacimiento=?, foto_url=? WHERE id=?";
    }

    // metodo que elimina un registro
    @Override
    protected String getConsultaEliminar() {
        return "DELETE FROM mascota WHERE id = ?";
    }
    
    // metodo que lista todos los registros
    @Override
    protected String getConsultaListarTodos() {
        return "SELECT * FROM mascota";
    }

    // metodo que establece los parametros para crear un registro
    @Override
    protected void establecerParametrosCrear(PreparedStatement ps, Mascota entidad) throws SQLException {
        ps.setInt(1, entidad.getIdUsuario());
        ps.setString(2, entidad.getNombre());
        ps.setString(3, entidad.getEspecie());
        ps.setString(4, entidad.getRaza());
        ps.setDate(5, entidad.getFechaNacimiento() != null ? new java.sql.Date(entidad.getFechaNacimiento().getTime()) : null);
        ps.setString(6, entidad.getFotoUrl());
    }

    // metodo que establece los parametros para actualizar un registro
    @Override
    protected void establecerParametrosActualizar(PreparedStatement ps, Mascota entidad) throws SQLException {
        ps.setInt(1, entidad.getIdUsuario());
        ps.setString(2, entidad.getNombre());
        ps.setString(3, entidad.getEspecie());
        ps.setString(4, entidad.getRaza());
        ps.setDate(5, entidad.getFechaNacimiento() != null ? new java.sql.Date(entidad.getFechaNacimiento().getTime()) : null);
        ps.setString(6, entidad.getFotoUrl());
        ps.setInt(7, entidad.getId());
    }
    
    // metodo que convierte una fila de la tabla mascota en un objeto Mascota
    @Override
    protected Mascota mapearResultSetAEntidad(ResultSet rs) throws SQLException {
        Mascota m = new Mascota();
        m.setId(rs.getInt("id"));
        m.setIdUsuario(rs.getInt("id_usuario"));
        m.setNombre(rs.getString("nombre"));
        m.setEspecie(rs.getString("especie"));
        m.setRaza(rs.getString("raza"));
        m.setFechaNacimiento(rs.getDate("fecha_nacimiento"));
        m.setFotoUrl(rs.getString("foto_url"));
        m.setFechaRegistro(rs.getTimestamp("fecha_registro"));
        return m;
    }
}
