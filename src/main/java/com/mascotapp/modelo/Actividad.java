package com.mascotapp.modelo;

import java.util.Date;

public class Actividad {
    private int id;
    private int idUsuario;
    private String tipoActividad;
    private String descripcion;
    private Date fechaActividad;

    public Actividad() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getTipoActividad() { return tipoActividad; }
    public void setTipoActividad(String tipoActividad) { this.tipoActividad = tipoActividad; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Date getFechaActividad() { return fechaActividad; }
    public void setFechaActividad(Date fechaActividad) { this.fechaActividad = fechaActividad; }
}
