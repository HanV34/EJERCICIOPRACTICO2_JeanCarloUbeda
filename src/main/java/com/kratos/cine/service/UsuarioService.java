package com.kratos.cine.service;

import com.kratos.cine.domain.Rol;
import com.kratos.cine.domain.Usuario;
import com.kratos.cine.forms.RegistroForm;
import com.kratos.cine.forms.UsuarioForm;
import java.util.List;

public interface UsuarioService {

    List<Usuario> listar();

    Usuario buscar(Long id);

    Usuario buscarPorEmail(String email);

    List<Rol> listarRoles();

    Usuario registrar(RegistroForm form);

    Usuario crear(UsuarioForm form);

    Usuario actualizar(Long id, UsuarioForm form, String emailAdminActual);

    void desactivar(Long id, String emailAdminActual);

    void activar(Long id);

    UsuarioForm aFormulario(Usuario usuario);

    long contarActivos();
}
