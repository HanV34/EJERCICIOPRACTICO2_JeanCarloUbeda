package com.kratos.cine.repository;

import com.kratos.cine.domain.Pelicula;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {

    // Consulta derivada: listado para administración.
    List<Pelicula> findAllByOrderByTituloAsc();

    // Consulta derivada: películas que se pueden programar en funciones nuevas.
    List<Pelicula> findByActivaTrueOrderByTituloAsc();

    // Consulta personalizada: géneros disponibles para el filtro de la cartelera.
    @Query("select distinct p.genero from Pelicula p where p.activa = true order by p.genero")
    List<String> buscarGenerosActivos();

    long countByActivaTrue();
}
