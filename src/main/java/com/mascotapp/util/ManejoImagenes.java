package com.mascotapp.util;

import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
    Esta clase es una Utilidad. La cree para no repetir el codigo de guardar fotos en cada Servlet. 
    La usamos en Registro, Mascotas, Productos y Adopcion.
    Reutilizacion para ahorrar lineas de codigo
 */
public class ManejoImagenes {
    public static final String DIRECTORIO_SUBIDAS = "c:/Users/USUARIO/OneDrive/Desktop/AppMascotas/Uploads/";

    static {
        File dir = new File(DIRECTORIO_SUBIDAS);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static String guardarImagen(Part part) throws IOException {
        if (part == null || part.getSize() == 0 || part.getSubmittedFileName() == null || part.getSubmittedFileName().isEmpty()) {
            return null;
        }
        
        String nombreOriginal = Paths.get(part.getSubmittedFileName()).getFileName().toString();
        String extension = "";
        int i = nombreOriginal.lastIndexOf('.');
        if (i > 0) {
            extension = nombreOriginal.substring(i);
        }
        
        String nuevoNombre = UUID.randomUUID().toString() + extension;
        Path rutaDestino = Paths.get(DIRECTORIO_SUBIDAS + nuevoNombre);
        Files.copy(part.getInputStream(), rutaDestino);
        
        return nuevoNombre;
    }

    public static void borrarImagen(String nombreImagen) {
        if (nombreImagen != null && !nombreImagen.trim().isEmpty()) {
            File archivo = new File(DIRECTORIO_SUBIDAS + nombreImagen);
            if (archivo.exists()) {
                archivo.delete();
            }
        }
    }
}
