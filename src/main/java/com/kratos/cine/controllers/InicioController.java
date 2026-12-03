package com.kratos.cine.controllers;

import com.kratos.cine.domain.Funcion;
import com.kratos.cine.service.FuncionService;
import java.util.List;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private static final int FUNCIONES_DESTACADAS = 3;

    private final FuncionService funcionService;

    public InicioController(FuncionService funcionService) {
        this.funcionService = funcionService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        List<Funcion> proximas = funcionService.buscarCartelera(null, null, null, null);
        model.addAttribute("destacadas", proximas.stream().limit(FUNCIONES_DESTACADAS).toList());
        return "inicio";
    }

    @GetMapping("/login")
    public String login(Authentication autenticacion) {
        if (estaAutenticado(autenticacion)) {
            boolean esAdmin = AuthorityUtils.authorityListToSet(autenticacion.getAuthorities())
                    .contains("ROLE_ADMIN");
            return esAdmin ? "redirect:/admin" : "redirect:/cartelera";
        }
        return "login";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }

    static boolean estaAutenticado(Authentication autenticacion) {
        return autenticacion != null
                && autenticacion.isAuthenticated()
                && !(autenticacion instanceof AnonymousAuthenticationToken);
    }
}
