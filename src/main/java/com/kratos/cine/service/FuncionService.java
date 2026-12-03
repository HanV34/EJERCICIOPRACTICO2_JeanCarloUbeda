package com.kratos.cine.service;

import com.kratos.cine.domain.Funcion;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface FuncionService {

    List<Funcion> listar();

    Funcion buscar(Long id);

    Funcion guardar(Funcion funcion);

    void desactivar(Long id);

    void activar(Long id);

    List<Funcion> buscarCartelera(LocalDate desde, LocalDate hasta, String genero, String titulo);

    Funcion buscarDisponibleParaReserva(Long id);

    int entradasVendidas(Long funcionId);

    int entradasDisponibles(Funcion funcion);

    Map<Long, Integer> entradasDisponiblesPorFuncion(List<Funcion> funciones);

    boolean tieneReservas(Long funcionId);

    List<Funcion> listarPorPelicula(Long peliculaId);

    long contarProximasActivas();
}
