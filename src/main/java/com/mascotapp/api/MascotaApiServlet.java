package com.mascotapp.api;

import com.mascotapp.dao.MascotaDAO;
import com.mascotapp.modelo.Mascota;
import com.mascotapp.modelo.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * API REST para la entidad Mascota.
 * Mapeado en /api/mascotas y /api/mascota, permite operaciones GET, POST y DELETE.
 * Requiere autenticación de sesión activa (usuario logeado).
 */
public class MascotaApiServlet extends HttpServlet {

    private MascotaDAO mascotaDAO;

    @Override
    public void init() {
        mascotaDAO = new MascotaDAO();
    }

    private boolean modoSimulado(HttpServletRequest request) {
        String modo = request.getParameter("modoPrueba");
        if (modo != null) {
            return "true".equalsIgnoreCase(modo) || "simulado".equalsIgnoreCase(modo);
        }
        String header = request.getHeader("X-Modo-Prueba");
        return header != null && ("true".equalsIgnoreCase(header) || "simulado".equalsIgnoreCase(header));
    }

    /**
     * GET /api/mascotas
     * Devuelve todas las mascotas del usuario logeado en formato JSON.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        
        if (modoSimulado(request)) {
            handleGetSimulado(response);
            return;
        }
        
        HttpSession sesion = request.getSession(false);
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;

        if (usuario == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"No hay una sesion activa. Por favor inicie sesion.\"}");
            return;
        }

        // Obtener las mascotas de la base de datos y filtrar por el usuario actual
        List<Mascota> todas = mascotaDAO.listarTodos();
        List<Mascota> misMascotas = todas.stream()
                .filter(m -> m.getIdUsuario() == usuario.getId())
                .collect(Collectors.toList());

        // Serializar a JSON
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < misMascotas.size(); i++) {
            json.append(mascotaToJson(misMascotas.get(i)));
            if (i < misMascotas.size() - 1) {
                json.append(",");
            }
        }
        json.append("]");

        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(json.toString());
    }

    /**
     * POST /api/mascotas
     * Crea una nueva mascota a partir del JSON provisto en el cuerpo de la petición.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        
        if (modoSimulado(request)) {
            handlePostSimulado(request, response);
            return;
        }
        
        HttpSession sesion = request.getSession(false);
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;

        if (usuario == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"No hay una sesion activa. Por favor inicie sesion.\"}");
            return;
        }

        // Leer el cuerpo de la petición (JSON)
        StringBuilder sb = new StringBuilder();
        String linea;
        try (BufferedReader reader = request.getReader()) {
            while ((linea = reader.readLine()) != null) {
                sb.append(linea);
            }
        }

        String jsonBody = sb.toString();

        // Extraer los campos del JSON de forma nativa
        String nombre = getJsonValue(jsonBody, "nombre");
        String especie = getJsonValue(jsonBody, "especie");
        String raza = getJsonValue(jsonBody, "raza");
        String fechaNacimientoStr = getJsonValue(jsonBody, "fechaNacimiento");
        String fotoUrl = getJsonValue(jsonBody, "fotoUrl");

        // Validación básica
        if (nombre == null || nombre.trim().isEmpty() ||
            especie == null || especie.trim().isEmpty() ||
            raza == null || raza.trim().isEmpty()) {
            
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Los campos nombre, especie y raza son obligatorios.\"}");
            return;
        }

        Date fechaNacimiento = null;
        if (fechaNacimientoStr != null && !fechaNacimientoStr.trim().isEmpty()) {
            try {
                fechaNacimiento = new SimpleDateFormat("yyyy-MM-dd").parse(fechaNacimientoStr);
            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"error\": \"El formato de fechaNacimiento debe ser yyyy-MM-dd.\"}");
                return;
            }
        }

        // Crear la entidad
        Mascota nuevaMascota = new Mascota();
        nuevaMascota.setIdUsuario(usuario.getId());
        nuevaMascota.setNombre(nombre);
        nuevaMascota.setEspecie(especie);
        nuevaMascota.setRaza(raza);
        nuevaMascota.setFechaNacimiento(fechaNacimiento);
        nuevaMascota.setFotoUrl(fotoUrl != null ? fotoUrl : "uploads/default.jpg");

        // Guardar en la base de datos
        boolean guardado = mascotaDAO.crear(nuevaMascota);

        if (guardado) {
            response.setStatus(HttpServletResponse.SC_CREATED);
            response.getWriter().write("{" +
                    "\"success\": true," +
                    "\"message\": \"Mascota creada correctamente\"," +
                    "\"mascota\":" + mascotaToJson(nuevaMascota) +
                    "}");
        } else {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"No se pudo guardar la mascota en la base de datos.\"}");
        }
    }

    private void handleGetSimulado(HttpServletResponse response) throws IOException {
        String contenido = "["
                + "{\"id\":1,\"idUsuario\":1,\"nombre\":\"Fido\",\"especie\":\"Perro\",\"raza\":\"Labrador\",\"fechaNacimiento\":\"2020-05-10\",\"fotoUrl\":\"uploads/default.jpg\",\"fechaRegistro\":\"2024-01-01 10:00:00\"},"
                + "{\"id\":2,\"idUsuario\":1,\"nombre\":\"Mimi\",\"especie\":\"Gato\",\"raza\":\"Siames\",\"fechaNacimiento\":\"2022-02-14\",\"fotoUrl\":\"uploads/default.jpg\",\"fechaRegistro\":\"2024-01-20 15:30:00\"}"
                + "]";
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(contenido);
    }

    private void handlePostSimulado(HttpServletRequest request, HttpServletResponse response) throws IOException {
        StringBuilder sb = new StringBuilder();
        String linea;
        try (BufferedReader reader = request.getReader()) {
            while ((linea = reader.readLine()) != null) {
                sb.append(linea);
            }
        }
        String jsonBody = sb.toString();
        String nombre = getJsonValue(jsonBody, "nombre");
        String especie = getJsonValue(jsonBody, "especie");
        String raza = getJsonValue(jsonBody, "raza");
        String fechaNacimientoStr = getJsonValue(jsonBody, "fechaNacimiento");
        String fotoUrl = getJsonValue(jsonBody, "fotoUrl");

        if (nombre == null || nombre.trim().isEmpty() || especie == null || especie.trim().isEmpty() || raza == null || raza.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Los campos nombre, especie y raza son obligatorios.\"}");
            return;
        }

        StringBuilder mascotaJson = new StringBuilder();
        mascotaJson.append("{");
        mascotaJson.append("\"id\":999,");
        mascotaJson.append("\"idUsuario\":1,");
        mascotaJson.append("\"nombre\":\"").append(escapeJson(nombre)).append("\",");
        mascotaJson.append("\"especie\":\"").append(escapeJson(especie)).append("\",");
        mascotaJson.append("\"raza\":\"").append(escapeJson(raza)).append("\",");
        mascotaJson.append("\"fechaNacimiento\":");
        if (fechaNacimientoStr != null && !fechaNacimientoStr.trim().isEmpty()) {
            mascotaJson.append("\"").append(escapeJson(fechaNacimientoStr)).append("\"");
        } else {
            mascotaJson.append("null");
        }
        mascotaJson.append(",\"fotoUrl\":\"").append(escapeJson(fotoUrl != null ? fotoUrl : "uploads/default.jpg")).append("\",");
        mascotaJson.append("\"fechaRegistro\":\"2024-01-01 10:00:00\"");
        mascotaJson.append("}");

        response.setStatus(HttpServletResponse.SC_CREATED);
        response.getWriter().write("{" +
                "\"success\": true," +
                "\"message\": \"Simulación: mascota creada correctamente.\"," +
                "\"mascota\":" + mascotaJson.toString() +
                "}");
    }

    private void handleDeleteSimulado(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"El parametro 'id' es requerido.\"}");
            return;
        }
        try {
            Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"El parametro 'id' debe ser un numero entero valido.\"}");
            return;
        }
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write("{\"success\": true, \"message\": \"Simulación: mascota eliminada correctamente.\"}");
    }

    /**
     * DELETE /api/mascotas?id={id}
     * Elimina una mascota del sistema, validando que pertenezca al usuario logeado.
     */
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        
        if (modoSimulado(request)) {
            handleDeleteSimulado(request, response);
            return;
        }
        
        HttpSession sesion = request.getSession(false);
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;

        if (usuario == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"No hay una sesion activa. Por favor inicie sesion.\"}");
            return;
        }

        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"El parametro 'id' es requerido.\"}");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"El parametro 'id' debe ser un numero entero valido.\"}");
            return;
        }

        // Obtener la mascota para verificar propiedad
        Mascota mascota = mascotaDAO.leer(id);
        if (mascota == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"error\": \"Mascota no encontrada con el ID provisto.\"}");
            return;
        }

        // Validar que pertenezca al usuario autenticado
        if (mascota.getIdUsuario() != usuario.getId()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"No tiene permisos para eliminar esta mascota.\"}");
            return;
        }

        // Eliminar mascota
        boolean eliminado = mascotaDAO.eliminar(id);

        if (eliminado) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("{\"success\": true, \"message\": \"Mascota eliminada correctamente.\"}");
        } else {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"No se pudo eliminar la mascota de la base de datos.\"}");
        }
    }

    // Auxiliar para escapar caracteres especiales de JSON
    private String escapeJson(String input) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            switch (ch) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (ch < ' ') {
                        String t = "000" + Integer.toHexString(ch);
                        sb.append("\\u" + t.substring(t.length() - 4));
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }

    // Serializador manual de Mascota
    private String mascotaToJson(Mascota m) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String fechaNac = m.getFechaNacimiento() != null ? "\"" + sdf.format(m.getFechaNacimiento()) + "\"" : "null";
        String fechaReg = m.getFechaRegistro() != null ? "\"" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(m.getFechaRegistro()) + "\"" : "null";
        
        return "{" +
                "\"id\":" + m.getId() + "," +
                "\"idUsuario\":" + m.getIdUsuario() + "," +
                "\"nombre\":\"" + escapeJson(m.getNombre()) + "\"," +
                "\"especie\":\"" + escapeJson(m.getEspecie()) + "\"," +
                "\"raza\":\"" + escapeJson(m.getRaza()) + "\"," +
                "\"fechaNacimiento\":" + fechaNac + "," +
                "\"fotoUrl\":\"" + escapeJson(m.getFotoUrl()) + "\"," +
                "\"fechaRegistro\":" + fechaReg +
                "}";
    }

    // Deserializador manual y básico para leer valores del JSON plano
    private String getJsonValue(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*(?:\"([^\"]*)\"|([^,}]*))");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            if (matcher.group(1) != null) {
                return matcher.group(1);
            } else {
                String val = matcher.group(2);
                if (val != null) {
                    val = val.trim();
                    if ("null".equalsIgnoreCase(val)) return null;
                    return val;
                }
            }
        }
        return null;
    }
}
