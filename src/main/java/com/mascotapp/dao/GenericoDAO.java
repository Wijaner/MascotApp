package com.mascotapp.dao;

import java.util.List;

public interface GenericoDAO<T> {
    boolean crear(T entidad);
    T leer(int id);
    boolean actualizar(T entidad);
    boolean eliminar(int id);
    List<T> listarTodos();
}
