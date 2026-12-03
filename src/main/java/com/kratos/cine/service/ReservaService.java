package com.kratos.cine.service;

import com.kratos.cine.domain.Reserva;
import java.util.List;

public interface ReservaService {

    Reserva reservar(String emailUsuario, Long funcionId, Integer cantidad);

    List<Reserva> listarPropias(String emailUsuario);

    Reserva buscarPropia(Long id, String emailUsuario);

    Reserva cancelarPropia(Long id, String emailUsuario);

    List<Reserva> listarPorFuncion(Long funcionId);

    long contarConfirmadas();
}
