package com.mascotapp.modelo;

import java.util.Date;

public class CompraDetalle {
    private int id;
    private int idPago;
    private int idProducto;
    private int idVendedor;
    private int cantidad;
    private double precioUnitario;
    private double subtotal;
    private Date fechaCompra;

    // Datos extra para mostrar en vistas
    private String nombreProducto;
    private String nombreVendedor;
    private String fotoUrlProducto;

    public CompraDetalle() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdPago() { return idPago; }
    public void setIdPago(int idPago) { this.idPago = idPago; }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

    public int getIdVendedor() { return idVendedor; }
    public void setIdVendedor(int idVendedor) { this.idVendedor = idVendedor; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public Date getFechaCompra() { return fechaCompra; }
    public void setFechaCompra(Date fechaCompra) { this.fechaCompra = fechaCompra; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public String getNombreVendedor() { return nombreVendedor; }
    public void setNombreVendedor(String nombreVendedor) { this.nombreVendedor = nombreVendedor; }

    public String getFotoUrlProducto() { return fotoUrlProducto; }
    public void setFotoUrlProducto(String fotoUrlProducto) { this.fotoUrlProducto = fotoUrlProducto; }
}
