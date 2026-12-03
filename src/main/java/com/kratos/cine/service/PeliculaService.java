package com.kratos.cine.service;

import com.kratos.cine.domain.Pelicula;
import java.util.List;

public interface PeliculaService {

    List<Pelicula> listar();

    List<Pelicula> listarActivas();

    List<String> listarGenerosActivos();

    Pelicula buscar(Long id);

    Pelicula guardar(Pelicula pelicula);

    void desactivar(Long id);

    void activar(Long id);

    long contarActivas();
}
