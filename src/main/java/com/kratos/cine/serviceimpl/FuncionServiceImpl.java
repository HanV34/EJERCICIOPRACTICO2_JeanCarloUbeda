package com.kratos.cine.serviceimpl;

import com.kratos.cine.domain.EstadoReserva;
import com.kratos.cine.domain.Funcion;
import com.kratos.cine.domain.Pelicula;
import com.kratos.cine.repository.FuncionRepository;
import com.kratos.cine.repository.PeliculaRepository;
import com.kratos.cine.repository.ReservaRepository;
import com.kratos.cine.service.FuncionService;
import com.kratos.cine.service.RecursoNoEncontradoException;
import com.kratos.cine.service.ReglaNegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FuncionServiceImpl implements FuncionService {

    // Límite superior cuando no se indica la fecha "hasta" en la cartelera.
    private static final LocalDateTime SIN_LIMITE = LocalDateTime.of(9999, 12, 31, 23, 59);

    private final FuncionRepository funcionRepository;
    private final PeliculaRepository peliculaRepository;
    private final ReservaRepository reservaRepository;

    public FuncionServiceImpl(FuncionRepository funcionRepository,
                              PeliculaRepository peliculaRepository,
                              ReservaRepository reservaRepository) {
        this.funcionRepository = funcionRepository;
        this.peliculaRepository = peliculaRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> listar() {
        return funcionRepository.findAllByOrderByFechaHoraDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Funcion buscar(Long id) {
        return funcionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La función solicitada no existe."));
    }

    @Override
    @Transactional
    public Funcion guardar(Funcion datos) {
        if (datos.getPelicula() == null || datos.getPelicula().getId() == null) {
            throw new ReglaNegocioException("Seleccione una película.");
        }
        Pelicula pelicula = peliculaRepository.findById(datos.getPelicula().getId())
                .orElseThrow(() -> new ReglaNegocioException("La película seleccionada no existe."));
        String sala = datos.getSala().trim();
        boolean esNueva = datos.getId() == null;

        Funcion funcion;
        if (esNueva) {
            if (!pelicula.isActiva()) {
                throw new ReglaNegocioException("No se pueden programar funciones de una película inactiva.");
            }
            if (!datos.getFechaHora().isAfter(LocalDateTime.now())) {
                throw new ReglaNegocioException("La fecha y hora de una función nueva debe ser futura.");
            }
            if (funcionRepository.existsBySalaIgnoreCaseAndFechaHora(sala, datos.getFechaHora())) {
                throw new ReglaNegocioException("Ya existe una función en " + sala + " para esa fecha y hora.");
            }
            funcion = new Funcion();
        } else {
            // Se bloquea la función para que nadie reserve mientras se cambia la capacidad.
            funcion = funcionRepository.bloquearPorId(datos.getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("La función solicitada no existe."));
            if (funcionRepository.existsBySalaIgnoreCaseAndFechaHoraAndIdNot(sala, datos.getFechaHora(), funcion.getId())) {
                throw new ReglaNegocioException("Ya existe otra función en " + sala + " para esa fecha y hora.");
            }
            int vendidas = entradasVendidas(funcion.getId());
            if (datos.getCapacidad() < vendidas) {
                throw new ReglaNegocioException("La capacidad no puede ser menor que las "
                        + vendidas + " entradas ya confirmadas.");
            }
            boolean cambiaPelicula = !funcion.getPelicula().getId().equals(pelicula.getId());
            if (cambiaPelicula && reservaRepository.existsByFuncionId(funcion.getId())) {
                throw new ReglaNegocioException("No se puede cambiar la película de una función con reservas: "
                        + "se conserva su historial.");
            }
        }

        funcion.setPelicula(pelicula);
        funcion.setSala(sala);
        funcion.setFechaHora(datos.getFechaHora());
        funcion.setPrecio(datos.getPrecio());
        funcion.setCapacidad(datos.getCapacidad());
        funcion.setActiva(datos.isActiva());
        return funcionRepository.save(funcion);
    }

    /*
     * Desactivar en lugar de borrar: la función deja de verse en la cartelera
     * y no admite reservas nuevas, pero conserva su historial de reservas.
     */
    @Override
    @Transactional
    public void desactivar(Long id) {
        Funcion funcion = funcionRepository.bloquearPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La función solicitada no existe."));
        funcion.setActiva(false);
        funcionRepository.save(funcion);
    }

    @Override
    @Transactional
    public void activar(Long id) {
        Funcion funcion = buscar(id);
        if (!funcion.getPelicula().isActiva()) {
            throw new ReglaNegocioException("Active primero la película \""
                    + funcion.getPelicula().getTitulo() + "\".");
        }
        funcion.setActiva(true);
        funcionRepository.save(funcion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> buscarCartelera(LocalDate desde, LocalDate hasta, String genero, String titulo) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new ReglaNegocioException("La fecha \"hasta\" no puede ser anterior a la fecha \"desde\".");
        }
        LocalDateTime inicio = desde == null ? LocalDateTime.now() : desde.atStartOfDay();
        LocalDateTime fin = hasta == null ? SIN_LIMITE : hasta.plusDays(1).atTime(LocalTime.MIDNIGHT);
        String generoFiltro = genero == null ? "" : genero.trim();
        String tituloFiltro = titulo == null ? "" : titulo.trim();
        return funcionRepository.buscarCartelera(LocalDateTime.now(), inicio, fin, generoFiltro, tituloFiltro);
    }

    @Override
    @Transactional(readOnly = true)
    public Funcion buscarDisponibleParaReserva(Long id) {
        Funcion funcion = buscar(id);
        if (!funcion.isActiva() || !funcion.getPelicula().isActiva() || funcion.yaInicio()) {
            throw new ReglaNegocioException("La función seleccionada ya no está disponible para reservas.");
        }
        return funcion;
    }

    @Override
    @Transactional(readOnly = true)
    public int entradasVendidas(Long funcionId) {
        Long total = reservaRepository.sumarEntradasPorEstado(funcionId, EstadoReserva.CONFIRMADA);
        return total == null ? 0 : total.intValue();
    }

    @Override
    @Transactional(readOnly = true)
    public int entradasDisponibles(Funcion funcion) {
        return Math.max(0, funcion.getCapacidad() - entradasVendidas(funcion.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Integer> entradasDisponiblesPorFuncion(List<Funcion> funciones) {
        Map<Long, Integer> vendidas = new HashMap<>();
        for (Object[] fila : reservaRepository.sumarEntradasAgrupadasPorFuncion(EstadoReserva.CONFIRMADA)) {
            vendidas.put((Long) fila[0], ((Number) fila[1]).intValue());
        }
        Map<Long, Integer> disponibles = new HashMap<>();
        for (Funcion funcion : funciones) {
            int ocupadas = vendidas.getOrDefault(funcion.getId(), 0);
            disponibles.put(funcion.getId(), Math.max(0, funcion.getCapacidad() - ocupadas));
        }
        return disponibles;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean tieneReservas(Long funcionId) {
        return reservaRepository.existsByFuncionId(funcionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> listarPorPelicula(Long peliculaId) {
        return funcionRepository.findByPeliculaIdOrderByFechaHoraDesc(peliculaId);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarProximasActivas() {
        return funcionRepository.countByActivaTrueAndFechaHoraAfter(LocalDateTime.now());
    }
}
