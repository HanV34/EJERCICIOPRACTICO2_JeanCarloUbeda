package com.kratos.cine.repository;

import com.kratos.cine.domain.Funcion;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FuncionRepository extends JpaRepository<Funcion, Long> {

    /*
     * Consulta personalizada de la cartelera.
     * Visibilidad: función activa, película activa y fecha futura.
     * Filtros: rango de fechas, género exacto y coincidencia parcial del título.
     * Un género o título vacío ('') significa "sin filtro".
     */
    @Query("""
            select f from Funcion f join fetch f.pelicula p
            where f.activa = true
              and p.activa = true
              and f.fechaHora > :ahora
              and f.fechaHora >= :desde
              and f.fechaHora < :hasta
              and (:genero = '' or p.genero = :genero)
              and lower(p.titulo) like lower(concat('%', :titulo, '%'))
            order by f.fechaHora asc
            """)
    List<Funcion> buscarCartelera(@Param("ahora") LocalDateTime ahora,
                                  @Param("desde") LocalDateTime desde,
                                  @Param("hasta") LocalDateTime hasta,
                                  @Param("genero") String genero,
                                  @Param("titulo") String titulo);

    /*
     * Bloqueo pesimista (SELECT ... FOR UPDATE) sobre la función.
     * Serializa las reservas y cancelaciones simultáneas de una misma función
     * para que la suma de entradas confirmadas nunca supere la capacidad.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Funcion f where f.id = :id")
    Optional<Funcion> bloquearPorId(@Param("id") Long id);

    // Consulta derivada: listado para administración (más recientes primero).
    List<Funcion> findAllByOrderByFechaHoraDesc();

    boolean existsBySalaIgnoreCaseAndFechaHora(String sala, LocalDateTime fechaHora);

    boolean existsBySalaIgnoreCaseAndFechaHoraAndIdNot(String sala, LocalDateTime fechaHora, Long id);

    long countByActivaTrueAndFechaHoraAfter(LocalDateTime fecha);

    List<Funcion> findByPeliculaIdOrderByFechaHoraDesc(Long peliculaId);
}
