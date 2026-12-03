package com.kratos.cine.controllers;

import com.kratos.cine.domain.Funcion;
import com.kratos.cine.service.FuncionService;
import com.kratos.cine.service.PeliculaService;
import com.kratos.cine.service.ReglaNegocioException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CarteleraController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;

    public CarteleraController(FuncionService funcionService, PeliculaService peliculaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
    }

    @GetMapping("/cartelera")
    public String cartelera(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false, defaultValue = "") String genero,
            @RequestParam(required = false, defaultValue = "") String titulo,
            Model model) {

        List<Funcion> funciones;
        try {
            funciones = funcionService.buscarCartelera(desde, hasta, genero, titulo);
        } catch (ReglaNegocioException ex) {
            model.addAttribute("error", ex.getMessage());
            funciones = List.of();
        }
        Map<Long, Integer> disponibles = funcionService.entradasDisponiblesPorFuncion(funciones);

        model.addAttribute("funciones", funciones);
        model.addAttribute("disponibles", disponibles);
        model.addAttribute("generos", peliculaService.listarGenerosActivos());
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("generoSeleccionado", genero);
        model.addAttribute("titulo", titulo);
        model.addAttribute("hayFiltros", desde != null || hasta != null || !genero.isBlank() || !titulo.isBlank());
        return "cartelera";
    }
}
