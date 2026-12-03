package com.kratos.cine.serviceimpl;

import com.kratos.cine.domain.Pelicula;
import com.kratos.cine.repository.PeliculaRepository;
import com.kratos.cine.service.PeliculaService;
import com.kratos.cine.service.RecursoNoEncontradoException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PeliculaServiceImpl implements PeliculaService {

    private final PeliculaRepository peliculaRepository;

    public PeliculaServiceImpl(PeliculaRepository peliculaRepository) {
        this.peliculaRepository = peliculaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listar() {
        return peliculaRepository.findAllByOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listarActivas() {
        return peliculaRepository.findByActivaTrueOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listarGenerosActivos() {
        return peliculaRepository.buscarGenerosActivos();
    }

    @Override
    @Transactional(readOnly = true)
    public Pelicula buscar(Long id) {
        return peliculaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La película solicitada no existe."));
    }

    @Override
    @Transactional
    public Pelicula guardar(Pelicula datos) {
        Pelicula pelicula = datos.getId() == null ? new Pelicula() : buscar(datos.getId());
        pelicula.setTitulo(datos.getTitulo().trim());
        pelicula.setGenero(datos.getGenero().trim());
        pelicula.setDuracionMin(datos.getDuracionMin());
        pelicula.setSinopsis(datos.getSinopsis().trim());
        pelicula.setActiva(datos.isActiva());
        return peliculaRepository.save(pelicula);
    }

    /*
     * Desactivar en lugar de borrar: la película sale de la cartelera,
     * pero se conservan sus funciones y el historial de reservas.
     */
    @Override
    @Transactional
    public void desactivar(Long id) {
        Pelicula pelicula = buscar(id);
        pelicula.setActiva(false);
        peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional
    public void activar(Long id) {
        Pelicula pelicula = buscar(id);
        pelicula.setActiva(true);
        peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarActivas() {
        return peliculaRepository.countByActivaTrue();
    }
}
