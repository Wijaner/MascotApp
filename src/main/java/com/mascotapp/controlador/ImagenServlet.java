package com.mascotapp.controlador;

import com.mascotapp.util.ManejoImagenes;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

//sirve las imagenes que estan en el directorio de subidas
@WebServlet("/imagenes/*")
public class ImagenServlet extends HttpServlet {

    // metodo que maneja las peticiones GET
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String nombreImagen = request.getPathInfo(); // se obtiene el nombre de la imagen
        if (nombreImagen == null || nombreImagen.equals("/")) { // si el nombre de la imagen es nulo o "/"
            response.sendError(HttpServletResponse.SC_NOT_FOUND); // se envia un error 404
            return;
        }

        File archivo = new File(ManejoImagenes.DIRECTORIO_SUBIDAS + nombreImagen.substring(1)); // se crea el archivo
        if (!archivo.exists()) { // si el archivo no existe
            response.sendError(HttpServletResponse.SC_NOT_FOUND); // se envia un error 404
            return;
        }

        String mimeType = getServletContext().getMimeType(archivo.getName()); // se obtiene el tipo mime
        if (mimeType == null) { // si el tipo mime es nulo
            mimeType = "application/octet-stream"; // se establece el tipo mime como octet-stream
        }
        response.setContentType(mimeType); // se establece el tipo mime
        response.setContentLength((int) archivo.length()); // se establece la longitud del archivo
        Files.copy(archivo.toPath(), response.getOutputStream()); // se copia el archivo
    }
}
