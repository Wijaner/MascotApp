package com.mascotapp.modelo;

import java.util.Date;

public class Adopcion {
    private int id;
    private int idUsuario;
    private String nombreMascota;
    private String especie;
    private String raza;
    private int edadAnios;
    private String descripcion;
    private String contacto;
    private String fotoUrl;
    private String estado; // DISPONIBLE, EN_PROCESO, ADOPTADO
    private Date fechaPublicacion;

    // Dato extra para mostrar nombre del publicador en vistas
    private String nombrePublicador;

    public Adopcion() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreMascota() { return nombreMascota; }
    public void setNombreMascota(String nombreMascota) { this.nombreMascota = nombreMascota; }

    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }

    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }

    public int getEdadAnios() { return edadAnios; }
    public void setEdadAnios(int edadAnios) { this.edadAnios = edadAnios; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }

    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Date getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(Date fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }

    public String getNombrePublicador() { return nombrePublicador; }
    public void setNombrePublicador(String nombrePublicador) { this.nombrePublicador = nombrePublicador; }
}
