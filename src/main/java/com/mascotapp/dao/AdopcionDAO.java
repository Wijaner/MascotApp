package com.mascotapp.dao;

import com.mascotapp.config.ConexionBD;
import com.mascotapp.modelo.Adopcion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdopcionDAO extends GenericoDAOImpl<Adopcion> {
 
    // metodo que crea un nuevo registro en la tabla adopcion
    @Override
    protected String getConsultaCrear() {
        return "INSERT INTO adopcion (id_usuario, nombre_mascota, especie, raza, edad_anios, descripcion, contacto, foto_url, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }
    // metodo que obtiene un registro por id
    @Override
    protected String getConsultaLeer() {
        return "SELECT * FROM adopcion WHERE id = ?";
    }
    // metodo que actualiza un registro
    @Override
    protected String getConsultaActualizar() {
        return "UPDATE adopcion SET nombre_mascota=?, especie=?, raza=?, edad_anios=?, descripcion=?, contacto=?, foto_url=?, estado=? WHERE id=?";
    }
    // metodo que elimina un registro
    @Override
    protected String getConsultaEliminar() {
        return "DELETE FROM adopcion WHERE id = ?";
    }
    // metodo que lista todos los registros de la tabla adopcion ordenados por fecha de publicacion de forma descendente
    @Override
    protected String getConsultaListarTodos() {
        return "SELECT a.*, u.primer_nombre AS nombre_pub FROM adopcion a JOIN usuario u ON a.id_usuario = u.id ORDER BY a.fecha_publicacion DESC";
    }
    // metodo que establece los parametros para crear un registro
    @Override
    protected void establecerParametrosCrear(PreparedStatement ps, Adopcion e) throws SQLException {
        ps.setInt(1, e.getIdUsuario());
        ps.setString(2, e.getNombreMascota());
        ps.setString(3, e.getEspecie());
        ps.setString(4, e.getRaza());
        ps.setInt(5, e.getEdadAnios());
        ps.setString(6, e.getDescripcion());
        ps.setString(7, e.getContacto());
        ps.setString(8, e.getFotoUrl());
        ps.setString(9, e.getEstado() != null ? e.getEstado() : "DISPONIBLE");
    }
    // metodo que establece los parametros para actualizar un registro
    @Override
    protected void establecerParametrosActualizar(PreparedStatement ps, Adopcion e) throws SQLException {
        ps.setString(1, e.getNombreMascota());
        ps.setString(2, e.getEspecie());
        ps.setString(3, e.getRaza());
        ps.setInt(4, e.getEdadAnios());
        ps.setString(5, e.getDescripcion());
        ps.setString(6, e.getContacto());
        ps.setString(7, e.getFotoUrl());
        ps.setString(8, e.getEstado());
        ps.setInt(9, e.getId());
    }
    // metodo que convierte una fila de la tabla adopcion en un objeto Adopcion
    @Override
    protected Adopcion mapearResultSetAEntidad(ResultSet rs) throws SQLException {
        Adopcion a = new Adopcion();
        a.setId(rs.getInt("id"));
        a.setIdUsuario(rs.getInt("id_usuario"));
        a.setNombreMascota(rs.getString("nombre_mascota"));
        a.setEspecie(rs.getString("especie"));
        a.setRaza(rs.getString("raza"));
        a.setEdadAnios(rs.getInt("edad_anios"));
        a.setDescripcion(rs.getString("descripcion"));
        a.setContacto(rs.getString("contacto"));
        a.setFotoUrl(rs.getString("foto_url"));
        a.setEstado(rs.getString("estado"));
        a.setFechaPublicacion(rs.getTimestamp("fecha_publicacion"));
        try { a.setNombrePublicador(rs.getString("nombre_pub")); } catch (SQLException ex) { /* no disponible */ }
        return a;
    }
    // metodo que lista todas las adopciones de un usuario especifico
    public List<Adopcion> listarPorUsuario(int idUsuario) {
        List<Adopcion> lista = new ArrayList<>();
        String sql = "SELECT a.*, u.primer_nombre AS nombre_pub FROM adopcion a JOIN usuario u ON a.id_usuario = u.id WHERE a.id_usuario = ? ORDER BY a.fecha_publicacion DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearResultSetAEntidad(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
