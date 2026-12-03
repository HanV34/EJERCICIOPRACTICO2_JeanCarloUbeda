package com.kratos.cine.repository;

import com.kratos.cine.domain.EstadoReserva;
import com.kratos.cine.domain.Reserva;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Consulta personalizada: entradas vendidas (en un estado) de una función.
    @Query("""
            select coalesce(sum(r.cantidad), 0L)
            from Reserva r
            where r.funcion.id = :funcionId and r.estado = :estado
            """)
    Long sumarEntradasPorEstado(@Param("funcionId") Long funcionId,
                                @Param("estado") EstadoReserva estado);

    // Consulta personalizada: entradas confirmadas agrupadas por función (para mostrar cupos).
    @Query("""
            select r.funcion.id, sum(r.cantidad)
            from Reserva r
            where r.estado = :estado
            group by r.funcion.id
            """)
    List<Object[]> sumarEntradasAgrupadasPorFuncion(@Param("estado") EstadoReserva estado);

    // Consulta derivada: "Mis reservas" del usuario autenticado.
    List<Reserva> findByUsuarioEmailIgnoreCaseOrderByFechaCreacionDesc(String email);

    // Consulta derivada: historial de reservas de una función (administración).
    List<Reserva> findByFuncionIdOrderByFechaCreacionDesc(Long funcionId);

    // Consulta derivada con verificación de titularidad.
    Optional<Reserva> findByIdAndUsuarioEmailIgnoreCase(Long id, String email);

    boolean existsByFuncionId(Long funcionId);

    long countByEstado(EstadoReserva estado);
}
