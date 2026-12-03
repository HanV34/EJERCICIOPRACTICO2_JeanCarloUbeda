package com.kratos.cine.serviceimpl;

import com.kratos.cine.domain.EstadoReserva;
import com.kratos.cine.domain.Funcion;
import com.kratos.cine.domain.Reserva;
import com.kratos.cine.domain.Usuario;
import com.kratos.cine.repository.FuncionRepository;
import com.kratos.cine.repository.ReservaRepository;
import com.kratos.cine.repository.UsuarioRepository;
import com.kratos.cine.service.RecursoNoEncontradoException;
import com.kratos.cine.service.ReglaNegocioException;
import com.kratos.cine.service.ReservaService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final FuncionRepository funcionRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaServiceImpl(ReservaRepository reservaRepository,
                              FuncionRepository funcionRepository,
                              UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.funcionRepository = funcionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /*
     * Reserva con control de cupo a prueba de solicitudes simultáneas:
     * 1. Se bloquea la fila de la función (SELECT ... FOR UPDATE).
     * 2. Con el bloqueo tomado se suman las entradas CONFIRMADAS.
     * 3. Si la suma más la cantidad pedida supera la capacidad, se rechaza.
     * Otra transacción que intente reservar la misma función espera hasta
     * que esta termine, por lo que siempre ve el total actualizado.
     */
    @Override
    @Transactional
    public Reserva reservar(String emailUsuario, Long funcionId, Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad de entradas debe ser un número positivo.");
        }
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new ReglaNegocioException("No se encontró su cuenta."));
        if (!usuario.isActivo()) {
            throw new ReglaNegocioException("Su cuenta está desactivada.");
        }

        Funcion funcion = funcionRepository.bloquearPorId(funcionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La función solicitada no existe."));
        if (!funcion.isActiva() || !funcion.getPelicula().isActiva()) {
            throw new ReglaNegocioException("La función no está disponible.");
        }
        if (funcion.yaInicio()) {
            throw new ReglaNegocioException("La función ya comenzó; no se admiten más reservas.");
        }

        long vendidas = reservaRepository.sumarEntradasPorEstado(funcion.getId(), EstadoReserva.CONFIRMADA);
        long disponibles = funcion.getCapacidad() - vendidas;
        if (cantidad > disponibles) {
            throw new ReglaNegocioException(disponibles <= 0
                    ? "La función está agotada."
                    : "Solo quedan " + disponibles + " entradas disponibles para esta función.");
        }

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setFuncion(funcion);
        reserva.setCantidad(cantidad);
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        return reservaRepository.save(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarPropias(String emailUsuario) {
        return reservaRepository.findByUsuarioEmailIgnoreCaseOrderByFechaCreacionDesc(emailUsuario);
    }

    // Verifica la titularidad: solo devuelve la reserva si pertenece al usuario autenticado.
    @Override
    @Transactional(readOnly = true)
    public Reserva buscarPropia(Long id, String emailUsuario) {
        return reservaRepository.findByIdAndUsuarioEmailIgnoreCase(id, emailUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("La reserva no existe o no le pertenece."));
    }

    /*
     * Cancelación: solo el titular, solo reservas CONFIRMADAS y antes de que
     * empiece la función. La reserva se conserva con estado CANCELADA y su
     * cantidad deja de contar en la suma de confirmadas (se libera el cupo).
     */
    @Override
    @Transactional
    public Reserva cancelarPropia(Long id, String emailUsuario) {
        Reserva reserva = buscarPropia(id, emailUsuario);
        // Se bloquea la función para que la liberación del cupo sea consistente con las reservas en curso.
        Funcion funcion = funcionRepository.bloquearPorId(reserva.getFuncion().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("La función de la reserva no existe."));
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new ReglaNegocioException("La reserva ya estaba cancelada.");
        }
        if (funcion.yaInicio()) {
            throw new ReglaNegocioException("La función ya comenzó; la reserva no se puede cancelar.");
        }
        reserva.setEstado(EstadoReserva.CANCELADA);
        return reservaRepository.save(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarPorFuncion(Long funcionId) {
        return reservaRepository.findByFuncionIdOrderByFechaCreacionDesc(funcionId);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarConfirmadas() {
        return reservaRepository.countByEstado(EstadoReserva.CONFIRMADA);
    }
}
