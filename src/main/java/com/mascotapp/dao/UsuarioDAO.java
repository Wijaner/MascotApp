package com.mascotapp.dao;

import com.mascotapp.modelo.Usuario;
import com.mascotapp.config.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Esta clase hereda de GenericoDAOImpl mediante una extension.
 * Heredamos los metodos crear, leer, actualizar, etc. ¡Que facil!
 */
public class UsuarioDAO extends GenericoDAOImpl<Usuario> {

    // metodo que crea un nuevo registro en la tabla usuario
    @Override
    protected String getConsultaCrear() {
        // Aqui el SQL para meter un usuario a la tabla
        return "INSERT INTO usuario (primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, fecha_nacimiento, tipo_documento, numero_documento, genero, correo, usuario, contrasena, rol, foto_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    // metodo que obtiene un registro por id
    @Override
    protected String getConsultaLeer() {
        return "SELECT * FROM usuario WHERE id = ?";
    }

    // metodo que actualiza un registro
    @Override
    protected String getConsultaActualizar() {
        return "UPDATE usuario SET primer_nombre=?, segundo_nombre=?, primer_apellido=?, segundo_apellido=?, fecha_nacimiento=?, tipo_documento=?, numero_documento=?, genero=?, correo=?, usuario=?, contrasena=?, rol=?, foto_url=? WHERE id=?";
    }

    // metodo que elimina un registro por id
    @Override
    protected String getConsultaEliminar() {
        return "DELETE FROM usuario WHERE id = ?";
    }

    // metodo que lista todos los registros
    @Override
    protected String getConsultaListarTodos() {
        return "SELECT * FROM usuario";
    }

    // metodo que establece los parametros para crear un registro
    @Override
    protected void establecerParametrosCrear(PreparedStatement ps, Usuario entidad) throws SQLException {
        ps.setString(1, entidad.getPrimerNombre());
        ps.setString(2, entidad.getSegundoNombre());
        ps.setString(3, entidad.getPrimerApellido());
        ps.setString(4, entidad.getSegundoApellido());
        ps.setDate(5, entidad.getFechaNacimiento() != null ? new java.sql.Date(entidad.getFechaNacimiento().getTime())
                : null);
        ps.setString(6, entidad.getTipoDocumento());
        ps.setString(7, entidad.getNumeroDocumento());
        ps.setString(8, entidad.getGenero());
        ps.setString(9, entidad.getCorreo());
        ps.setString(10, entidad.getUsuario());
        ps.setString(11, entidad.getContrasena());
        ps.setString(12, entidad.getRol() != null ? entidad.getRol() : "CLIENTE");
        ps.setString(13, entidad.getFotoUrl());
    }

    // metodo que establece los parametros para actualizar un registro
    @Override
    protected void establecerParametrosActualizar(PreparedStatement ps, Usuario entidad) throws SQLException {
        ps.setString(1, entidad.getPrimerNombre());
        ps.setString(2, entidad.getSegundoNombre());
        ps.setString(3, entidad.getPrimerApellido());
        ps.setString(4, entidad.getSegundoApellido());
        ps.setDate(5, entidad.getFechaNacimiento() != null ? new java.sql.Date(entidad.getFechaNacimiento().getTime())
                : null);
        ps.setString(6, entidad.getTipoDocumento());
        ps.setString(7, entidad.getNumeroDocumento());
        ps.setString(8, entidad.getGenero());
        ps.setString(9, entidad.getCorreo());
        ps.setString(10, entidad.getUsuario());
        ps.setString(11, entidad.getContrasena());
        ps.setString(12, entidad.getRol() != null ? entidad.getRol() : "CLIENTE");
        ps.setString(13, entidad.getFotoUrl());
        ps.setInt(14, entidad.getId());
    }

    // metodo que convierte una fila de la tabla usuario en un objeto Usuario
    @Override
    protected Usuario mapearResultSetAEntidad(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setPrimerNombre(rs.getString("primer_nombre"));
        u.setSegundoNombre(rs.getString("segundo_nombre"));
        u.setPrimerApellido(rs.getString("primer_apellido"));
        u.setSegundoApellido(rs.getString("segundo_apellido"));
        u.setFechaNacimiento(rs.getDate("fecha_nacimiento"));
        u.setTipoDocumento(rs.getString("tipo_documento"));
        u.setNumeroDocumento(rs.getString("numero_documento"));
        u.setGenero(rs.getString("genero"));
        u.setCorreo(rs.getString("correo"));
        u.setUsuario(rs.getString("usuario"));
        u.setContrasena(rs.getString("contrasena"));
        u.setRol(rs.getString("rol"));
        u.setFotoUrl(rs.getString("foto_url"));
        u.setFechaRegistro(rs.getTimestamp("fecha_registro"));
        return u;
    }

    // metodo para buscar un usuario por nombre de usuario
    public Usuario buscarPorUsuario(String usuario) {
        Usuario entidad = null; // se inicia como null
        String sql = "SELECT * FROM usuario WHERE usuario = ?";
        try (Connection con = ConexionBD.obtenerConexion(); // se obtiene la conexion
                PreparedStatement ps = con.prepareStatement(sql)) { // se crea el prepared statement
            ps.setString(1, usuario); // se establece el parametro
            try (ResultSet rs = ps.executeQuery()) { // se ejecuta la consulta
                if (rs.next()) {
                    entidad = mapearResultSetAEntidad(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entidad;
    }
}
