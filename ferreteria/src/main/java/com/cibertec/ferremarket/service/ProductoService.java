package com.cibertec.ferremarket.service;

import com.cibertec.ferremarket.model.Producto;
import java.util.List;

public interface ProductoService {
    List<Producto> listarTodos();
    Producto guardar(Producto producto);
    Producto obtenerPorId(Long id);
    void eliminar(Long id);
    
}
