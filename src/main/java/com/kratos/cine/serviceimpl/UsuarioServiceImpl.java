package com.kratos.cine.serviceimpl;

import com.kratos.cine.domain.Rol;
import com.kratos.cine.domain.Usuario;
import com.kratos.cine.forms.RegistroForm;
import com.kratos.cine.forms.UsuarioForm;
import com.kratos.cine.repository.RolRepository;
import com.kratos.cine.repository.UsuarioRepository;
import com.kratos.cine.service.RecursoNoEncontradoException;
import com.kratos.cine.service.ReglaNegocioException;
import com.kratos.cine.service.UsuarioService;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder codificador;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              RolRepository rolRepository,
                              PasswordEncoder codificador) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.codificador = codificador;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El usuario solicitado no existe."));
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la cuenta."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional
    public Usuario registrar(RegistroForm form) {
        if (!form.getPassword().equals(form.getConfirmarPassword())) {
            throw new ReglaNegocioException("Las contraseñas no coinciden.");
        }
        String email = normalizarEmail(form.getEmail());
        validarEmailLibre(email, null);

        // El registro público siempre asigna el rol USUARIO.
        Rol rolUsuario = rolRepository.findByNombre(Rol.USUARIO)
                .orElseThrow(() -> new IllegalStateException("No existe el rol USUARIO en la base de datos."));

        Usuario nuevo = new Usuario();
        nuevo.setNombre(form.getNombre().trim());
        nuevo.setEmail(email);
        nuevo.setPassword(codificador.encode(form.getPassword()));
        nuevo.setActivo(true);
        nuevo.setRol(rolUsuario);
        return usuarioRepository.save(nuevo);
    }

    @Override
    @Transactional
    public Usuario crear(UsuarioForm form) {
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria para una cuenta nueva.");
        }
        validarLargoPassword(form.getPassword());
        String email = normalizarEmail(form.getEmail());
        validarEmailLibre(email, null);

        Usuario nuevo = new Usuario();
        nuevo.setNombre(form.getNombre().trim());
        nuevo.setEmail(email);
        nuevo.setPassword(codificador.encode(form.getPassword()));
        nuevo.setActivo(form.isActivo());
        nuevo.setRol(buscarRol(form.getRolId()));
        return usuarioRepository.save(nuevo);
    }

    @Override
    @Transactional
    public Usuario actualizar(Long id, UsuarioForm form, String emailAdminActual) {
        Usuario existente = buscar(id);
        String email = normalizarEmail(form.getEmail());
        validarEmailLibre(email, id);
        Rol rol = buscarRol(form.getRolId());

        boolean esMiCuenta = existente.getEmail().equalsIgnoreCase(emailAdminActual);
        if (esMiCuenta && !form.isActivo()) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta.");
        }
        if (esMiCuenta && !Rol.ADMIN.equals(rol.getNombre())) {
            throw new ReglaNegocioException("No puede quitarse a sí mismo el rol ADMIN.");
        }

        existente.setNombre(form.getNombre().trim());
        existente.setEmail(email);
        existente.setRol(rol);
        existente.setActivo(form.isActivo());
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            validarLargoPassword(form.getPassword());
            existente.setPassword(codificador.encode(form.getPassword()));
        }
        return usuarioRepository.save(existente);
    }

    @Override
    @Transactional
    public void desactivar(Long id, String emailAdminActual) {
        Usuario usuario = buscar(id);
        if (usuario.getEmail().equalsIgnoreCase(emailAdminActual)) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta.");
        }
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void activar(Long id) {
        Usuario usuario = buscar(id);
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
    }

    @Override
    public UsuarioForm aFormulario(Usuario usuario) {
        UsuarioForm form = new UsuarioForm();
        form.setId(usuario.getId());
        form.setNombre(usuario.getNombre());
        form.setEmail(usuario.getEmail());
        form.setRolId(usuario.getRol().getId());
        form.setActivo(usuario.isActivo());
        return form;
    }

    private Rol buscarRol(Long rolId) {
        if (rolId == null) {
            throw new ReglaNegocioException("Seleccione un rol.");
        }
        return rolRepository.findById(rolId)
                .orElseThrow(() -> new ReglaNegocioException("El rol seleccionado no existe."));
    }

    private void validarEmailLibre(String email, Long idActual) {
        boolean repetido = idActual == null
                ? usuarioRepository.existsByEmailIgnoreCase(email)
                : usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, idActual);
        if (repetido) {
            throw new ReglaNegocioException("Ya existe una cuenta con el correo " + email + ".");
        }
    }

    private void validarLargoPassword(String password) {
        if (password.length() < 8) {
            throw new ReglaNegocioException("La contraseña debe tener al menos 8 caracteres.");
        }
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarActivos() {
        return usuarioRepository.countByActivoTrue();
    }
}
