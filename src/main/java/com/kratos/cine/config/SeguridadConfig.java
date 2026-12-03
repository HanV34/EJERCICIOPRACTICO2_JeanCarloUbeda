package com.kratos.cine.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    private static final String[] RUTAS_PUBLICAS = {
        "/", "/cartelera", "/contacto", "/registro", "/login",
        "/acceso-denegado", "/error",
        "/css/**", "/js/**", "/img/**", "/media/**", "/favicon.ico"
    };

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Verifica los hashes $2a$, $2b$ y $2y$ (los de cine.sql son $2y$).
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain cadenaSeguridad(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(rutas -> rutas
                .requestMatchers(RUTAS_PUBLICAS).permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/reservas/**").hasRole("USUARIO")
                .anyRequest().authenticated())
            .formLogin(login -> login
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler(redireccionPorRol())
                .failureHandler(manejoFalloLogin())
                .permitAll())
            .logout(salida -> salida
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?salida")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll())
            .exceptionHandling(errores -> errores
                .accessDeniedPage("/acceso-denegado"))
            // El tráiler se carga en un iframe desde el mismo sitio.
            .headers(cabeceras -> cabeceras
                .frameOptions(opciones -> opciones.sameOrigin()));
        return http.build();
    }

    // Después de iniciar sesión: ADMIN va al panel; USUARIO va a la cartelera.
    private AuthenticationSuccessHandler redireccionPorRol() {
        return (request, response, autenticacion) -> {
            boolean esAdmin = AuthorityUtils.authorityListToSet(autenticacion.getAuthorities())
                    .contains("ROLE_ADMIN");
            String destino = esAdmin ? "/admin" : "/cartelera";
            response.sendRedirect(request.getContextPath() + destino);
        };
    }

    // Distingue una cuenta desactivada de credenciales incorrectas.
    private AuthenticationFailureHandler manejoFalloLogin() {
        return (request, response, excepcion) -> {
            String motivo = excepcion instanceof DisabledException ? "inactiva" : "error";
            response.sendRedirect(request.getContextPath() + "/login?" + motivo);
        };
    }
}
