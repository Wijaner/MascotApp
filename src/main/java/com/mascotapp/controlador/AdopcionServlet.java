package com.mascotapp.controlador;

import com.mascotapp.dao.AdopcionDAO;
import com.mascotapp.modelo.Adopcion;
import com.mascotapp.modelo.Usuario;
import com.mascotapp.util.ManejoImagenes;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.util.List;

@WebServlet("/panel/AdopcionServlet")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 1024 * 1024 * 10, maxRequestSize = 1024 * 1024 * 50)
public class AdopcionServlet extends HttpServlet {

    private AdopcionDAO adopcionDAO;

    // metodo que inicializa el servlet
    @Override
    public void init() {
        adopcionDAO = new AdopcionDAO();
    }

    // metodo que maneja las peticiones GET
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false); // se obtiene la sesion
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null; // se obtiene el
                                                                                                     // usuario de la
                                                                                                     // sesion
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        } // si no es usuario, se redirige a login

        String accion = request.getParameter("accion"); // se obtiene la accion

        if ("eliminar".equals(accion)) { // si la accion es eliminar
            int id = Integer.parseInt(request.getParameter("id")); // se obtiene el id de la adopcion
            Adopcion a = adopcionDAO.leer(id); // se obtiene la adopcion
            if (a != null && (a.getIdUsuario() == usuario.getId() || "ADMINISTRADOR".equals(usuario.getRol()))) {
                ManejoImagenes.borrarImagen(a.getFotoUrl()); // se borra la imagen
                adopcionDAO.eliminar(id); // se elimina la adopcion
            }
            response.sendRedirect("AdopcionServlet?accion=listar"); // se redirige a listar
            return;
        }

        List<Adopcion> todas = adopcionDAO.listarTodos(); // se obtienen todas las adopciones
        request.setAttribute("adopciones", todas); // se establecen las adopciones en la peticion
        request.getRequestDispatcher("/panel/adopcion.jsp").forward(request, response); // se redirige a la pagina de
                                                                                        // adopciones
    }

    // metodo que maneja las peticiones POST
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8"); // se establece la codificacion de la peticion
        HttpSession sesion = request.getSession(false); // se obtiene la sesion
        Usuario usuario = (Usuario) sesion.getAttribute("usuarioLogeado"); // se obtiene el usuario de la sesion

        String accion = request.getParameter("accion"); // se obtiene la accion
        String nombreMascota = request.getParameter("nombre_mascota"); // se obtiene el nombre de la mascota
        String especie = request.getParameter("especie"); // se obtiene la especie
        String raza = request.getParameter("raza"); // se obtiene la raza
        String edadStr = request.getParameter("edad_anios"); // se obtiene la edad de la mascota
        int edadAnios = (edadStr != null && !edadStr.isEmpty()) ? Integer.parseInt(edadStr) : 0; // se convierte la edad
                                                                                                 // a entero
        String descripcion = request.getParameter("descripcion"); // se obtiene la descripcion
        String contacto = request.getParameter("contacto"); // se obtiene el contacto
        Part fotoPart = request.getPart("foto"); // se obtiene la foto

        if ("editar".equals(accion)) { // si la accion es editar
            int id = Integer.parseInt(request.getParameter("id")); // se obtiene el id de la adopcion
            Adopcion a = adopcionDAO.leer(id); // se obtiene la adopcion
            if (a != null && (a.getIdUsuario() == usuario.getId() || "ADMINISTRADOR".equals(usuario.getRol()))) { 
                a.setNombreMascota(nombreMascota); // se establece el nombre de la mascota
                a.setEspecie(especie); // se establece la especie
                a.setRaza(raza); // se establece la raza
                a.setEdadAnios(edadAnios); // se establece la edad de la mascota
                a.setDescripcion(descripcion); // se establece la descripcion
                a.setContacto(contacto); // se establece el contacto
                String nuevoEstado = request.getParameter("estado"); // se obtiene el estado de la adopcion
                if (nuevoEstado != null)
                    a.setEstado(nuevoEstado); // si el estado no es nulo, se establece el estado
                if (fotoPart != null && fotoPart.getSize() > 0) { // si la foto no es nula y su tamaño es mayor a 0
                    ManejoImagenes.borrarImagen(a.getFotoUrl()); // se borra la imagen
                    a.setFotoUrl(ManejoImagenes.guardarImagen(fotoPart)); // se establece la nueva foto
                }
                adopcionDAO.actualizar(a); // se actualiza la adopcion
            }
        } else { // si la accion no es editar, se crea una nueva adopcion
            Adopcion nueva = new Adopcion(); // se crea una nueva adopcion
            nueva.setIdUsuario(usuario.getId()); // se establece el id del usuario
            nueva.setNombreMascota(nombreMascota); // se establece el nombre de la mascota
            nueva.setEspecie(especie); // se establece la especie
            nueva.setRaza(raza); // se establece la raza
            nueva.setEdadAnios(edadAnios); // se establece la edad de la mascota
            nueva.setDescripcion(descripcion); // se establece la descripcion
            nueva.setContacto(contacto); // se establece el contacto
            nueva.setEstado("DISPONIBLE"); // se establece el estado
            nueva.setFotoUrl(ManejoImagenes.guardarImagen(fotoPart)); // se establece la foto
            adopcionDAO.crear(nueva); // se crea la adopcion
        }
        response.sendRedirect("AdopcionServlet?accion=listar"); // se redirige a listar
    }
}
