package com.mascotapp.controlador;

import com.mascotapp.dao.MascotaDAO;
import com.mascotapp.modelo.Mascota;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/*
    Aqui se maneja basicamente los mismo que ya hicimos anteriormente, de forma que el codigo se hace manera limpia y sin hacer el 
    programa tan complejo, sino que se maneja la misma logica siempre.
*/
@WebServlet("/panel/MascotaServlet")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 1024 * 1024 * 10, maxRequestSize = 1024 * 1024 * 50)
public class MascotaServlet extends HttpServlet {

    private MascotaDAO mascotaDAO;

    @Override
    public void init() {
        mascotaDAO = new MascotaDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String accion = request.getParameter("accion");
        if ("eliminar".equals(accion)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Mascota mascota = mascotaDAO.leer(id);
            if (mascota != null && mascota.getIdUsuario() == usuario.getId()) {
                ManejoImagenes.borrarImagen(mascota.getFotoUrl());
                mascotaDAO.eliminar(id);
            }
            response.sendRedirect("MascotaServlet?accion=listar");
            return;
        }

        List<Mascota> todasLasMascotas = mascotaDAO.listarTodos();
        List<Mascota> misMascotas = todasLasMascotas.stream()
                .filter(m -> m.getIdUsuario() == usuario.getId())
                .collect(Collectors.toList());

        request.setAttribute("mascotas", misMascotas);
        request.getRequestDispatcher("/panel/mascotas.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession sesion = request.getSession(false);
        Usuario usuario = (Usuario) sesion.getAttribute("usuarioLogeado");

        String accion = request.getParameter("accion");
        String nombre = request.getParameter("nombre");
        String especie = request.getParameter("especie");
        String raza = request.getParameter("raza");
        String fechaNacimientoStr = request.getParameter("fecha_nacimiento");

        Date fechaNacimiento = null;
        try {
            if (fechaNacimientoStr != null && !fechaNacimientoStr.isEmpty()) {
                fechaNacimiento = new SimpleDateFormat("yyyy-MM-dd").parse(fechaNacimientoStr);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        Part fotoPart = request.getPart("foto");

        if ("editar".equals(accion)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Mascota mascota = mascotaDAO.leer(id);
            if (mascota != null && mascota.getIdUsuario() == usuario.getId()) {
                mascota.setNombre(nombre);
                mascota.setEspecie(especie);
                mascota.setRaza(raza);
                mascota.setFechaNacimiento(fechaNacimiento);

                if (fotoPart != null && fotoPart.getSize() > 0) {
                    ManejoImagenes.borrarImagen(mascota.getFotoUrl());
                    String nuevaImagen = ManejoImagenes.guardarImagen(fotoPart);
                    mascota.setFotoUrl(nuevaImagen);
                }
                mascotaDAO.actualizar(mascota);
            }
        } else {
            Mascota nuevaMascota = new Mascota();
            nuevaMascota.setIdUsuario(usuario.getId());
            nuevaMascota.setNombre(nombre);
            nuevaMascota.setEspecie(especie);
            nuevaMascota.setRaza(raza);
            nuevaMascota.setFechaNacimiento(fechaNacimiento);

            String nombreImagen = ManejoImagenes.guardarImagen(fotoPart);
            nuevaMascota.setFotoUrl(nombreImagen);

            mascotaDAO.crear(nuevaMascota);
        }

        response.sendRedirect("MascotaServlet?accion=listar");
    }
}
