package com.mascotapp.controlador;

import com.mascotapp.dao.UsuarioDAO;
import com.mascotapp.modelo.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/panel/AdminServlet")
public class AdminServlet extends HttpServlet {

    private UsuarioDAO usuarioDAO;

    // metodo que inicializa el servlet
    @Override
    public void init() {
        usuarioDAO = new UsuarioDAO();
    }

    // metodo que maneja las peticiones GET
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // se obtiene la sesion
        HttpSession sesion = request.getSession(false);
        // se obtiene el usuario de la sesion
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;
        if (usuario == null || !"ADMINISTRADOR".equals(usuario.getRol())) { // si no es admin, se redirige a inicio
            response.sendRedirect(request.getContextPath() + "/panel/inicio.jsp");
            return;
        }

        String accion = request.getParameter("accion"); // se obtiene la accion
        if ("cambiar_rol".equals(accion)) { // si la accion es cambiar rol
            int idUsuario = Integer.parseInt(request.getParameter("id")); // se obtiene el id del usuario
            String nuevoRol = request.getParameter("rol"); // se obtiene el nuevo rol
            Usuario u = usuarioDAO.leer(idUsuario); // se obtiene el usuario
            if (u != null) { // si el usuario existe
                u.setRol(nuevoRol); // se actualiza el rol
                usuarioDAO.actualizar(u); // se actualiza el registro
            }
            response.sendRedirect("AdminServlet?accion=listar&mensaje=Rol actualizado"); // se redirige a listar
            return;
        }

        if ("eliminar".equals(accion)) { // si la accion es eliminar
            int idEliminar = Integer.parseInt(request.getParameter("id")); // se obtiene el id del usuario
            if (idEliminar != usuario.getId()) { // si el id no es el del usuario logeado
                usuarioDAO.eliminar(idEliminar); // se elimina el usuario
                response.sendRedirect("AdminServlet?accion=listar&mensaje=Usuario eliminado"); // se redirige a listar
            } else { // si el id es el del usuario logeado
                response.sendRedirect("AdminServlet?accion=listar&error=No puedes eliminarte a ti mismo"); // se
                                                                                                           // redirige a
                                                                                                           // listar con
                                                                                                           // un mensaje
                                                                                                           // de error
            }
            return;
        }

        List<Usuario> todos = usuarioDAO.listarTodos(); // se obtienen todos los usuarios
        request.setAttribute("usuarios", todos); // se establecen los usuarios en la peticion
        request.getRequestDispatcher("/panel/admin/usuarios.jsp").forward(request, response); // se redirige a la pagina
                                                                                              // de usuarios
    }
}
