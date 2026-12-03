package com.kratos.cine.controllers;

import com.kratos.cine.service.FuncionService;
import com.kratos.cine.service.PeliculaService;
import com.kratos.cine.service.ReservaService;
import com.kratos.cine.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final PeliculaService peliculaService;
    private final FuncionService funcionService;
    private final UsuarioService usuarioService;
    private final ReservaService reservaService;

    public AdminController(PeliculaService peliculaService, FuncionService funcionService,
                           UsuarioService usuarioService, ReservaService reservaService) {
        this.peliculaService = peliculaService;
        this.funcionService = funcionService;
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
    }

    @GetMapping("/admin")
    public String panel(Model model) {
        model.addAttribute("peliculasActivas", peliculaService.contarActivas());
        model.addAttribute("funcionesProximas", funcionService.contarProximasActivas());
        model.addAttribute("usuariosActivos", usuarioService.contarActivos());
        model.addAttribute("reservasConfirmadas", reservaService.contarConfirmadas());
        return "admin/panel";
    }
}
