package com.mascotapp.dao;

import com.mascotapp.config.ConexionBD;
import com.mascotapp.modelo.Noticia;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class NoticiaDAO extends GenericoDAOImpl<Noticia> { // hereda los metodos de GenericoDAOImpl

    // Metodo que crea un nuevo registro en la tabla noticia
    @Override
    protected String getConsultaCrear() {
        return "INSERT INTO noticia (id_usuario, titulo, contenido, foto_url) VALUES (?, ?, ?, ?)";
    }

    // Metodo que obtiene un registro por id
    @Override
    protected String getConsultaLeer() {
        return "SELECT n.*, u.primer_nombre AS nombre_autor FROM noticia n JOIN usuario u ON n.id_usuario = u.id WHERE n.id = ?";
    }

    // Metodo que actualiza un registro
    @Override
    protected String getConsultaActualizar() {
        return "UPDATE noticia SET titulo=?, contenido=?, foto_url=? WHERE id=?";
    }

    // Metodo que elimina un registro
    @Override
    protected String getConsultaEliminar() {
        return "DELETE FROM noticia WHERE id = ?";
    }

    // Metodo que lista todos los registros
    @Override
    protected String getConsultaListarTodos() {
        return "SELECT n.*, u.primer_nombre AS nombre_autor FROM noticia n JOIN usuario u ON n.id_usuario = u.id ORDER BY n.fecha_publicacion DESC";
    }

    // Metodo que establece los parametros para crear un registro
    @Override
    protected void establecerParametrosCrear(PreparedStatement ps, Noticia e) throws SQLException {
        ps.setInt(1, e.getIdUsuario());
        ps.setString(2, e.getTitulo());
        ps.setString(3, e.getContenido());
        ps.setString(4, e.getFotoUrl());
    }

    // Metodo que establece los parametros para actualizar un registro
    @Override
    protected void establecerParametrosActualizar(PreparedStatement ps, Noticia e) throws SQLException {
        ps.setString(1, e.getTitulo());
        ps.setString(2, e.getContenido());
        ps.setString(3, e.getFotoUrl());
        ps.setInt(4, e.getId());
    }

    // Metodo que convierte una fila de la tabla noticia en un objeto Noticia
    @Override
    protected Noticia mapearResultSetAEntidad(ResultSet rs) throws SQLException {
        Noticia n = new Noticia();
        n.setId(rs.getInt("id"));
        n.setIdUsuario(rs.getInt("id_usuario"));
        n.setTitulo(rs.getString("titulo"));
        n.setContenido(rs.getString("contenido"));
        n.setFotoUrl(rs.getString("foto_url"));
        n.setFechaPublicacion(rs.getTimestamp("fecha_publicacion"));
        try {
            n.setNombreAutor(rs.getString("nombre_autor"));
        } catch (SQLException ex) {
            /* no disponible */ }
        return n;
    }
}
