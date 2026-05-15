package com.mascotapp.modelo;

import java.util.ArrayList;
import java.util.List;

public class CarritoCompra {
    private List<ItemCarrito> items;

    public CarritoCompra() {
        this.items = new ArrayList<>();
    }

    public void agregarProducto(ItemCarrito item) {
        // Verificar si el producto ya existe en el carrito
        for (ItemCarrito i : items) {
            if (i.getIdProducto() == item.getIdProducto()) {
                i.setCantidad(i.getCantidad() + item.getCantidad());
                return;
            }
        }
        items.add(item);
    }

    public void eliminarProducto(int idProducto) {
        items.removeIf(item -> item.getIdProducto() == idProducto);
    }

    public void actualizarCantidad(int idProducto, int cantidad) {
        for (ItemCarrito item : items) {
            if (item.getIdProducto() == idProducto) {
                if (cantidad > 0) {
                    item.setCantidad(cantidad);
                } else {
                    items.remove(item);
                }
                break;
            }
        }
    }

    public void limpiar() {
        items.clear();
    }

    public List<ItemCarrito> getItems() { return items; }
    public void setItems(List<ItemCarrito> items) { this.items = items; }

    public double getTotal() {
        double total = 0;
        for (ItemCarrito item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public int getTotalProductos() {
        int total = 0;
        for (ItemCarrito item : items) {
            total += item.getCantidad();
        }
        return total;
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    // Clase interna para items del carrito
    public static class ItemCarrito {
        private int idProducto;
        private int idVendedor;
        private String nombreProducto;
        private String nombreVendedor;
        private double precioUnitario;
        private int cantidad;
        private String fotoUrl;

        public ItemCarrito() {}

        public ItemCarrito(int idProducto, int idVendedor, String nombreProducto, 
                          String nombreVendedor, double precioUnitario, int cantidad, String fotoUrl) {
            this.idProducto = idProducto;
            this.idVendedor = idVendedor;
            this.nombreProducto = nombreProducto;
            this.nombreVendedor = nombreVendedor;
            this.precioUnitario = precioUnitario;
            this.cantidad = cantidad;
            this.fotoUrl = fotoUrl;
        }

        public int getIdProducto() { return idProducto; }
        public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

        public int getIdVendedor() { return idVendedor; }
        public void setIdVendedor(int idVendedor) { this.idVendedor = idVendedor; }

        public String getNombreProducto() { return nombreProducto; }
        public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

        public String getNombreVendedor() { return nombreVendedor; }
        public void setNombreVendedor(String nombreVendedor) { this.nombreVendedor = nombreVendedor; }

        public double getPrecioUnitario() { return precioUnitario; }
        public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }

        public String getFotoUrl() { return fotoUrl; }
        public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

        public double getSubtotal() {
            return precioUnitario * cantidad;
        }
    }
}
