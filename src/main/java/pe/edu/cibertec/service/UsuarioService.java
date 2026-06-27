package pe.edu.cibertec.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pe.edu.cibertec.dto.RegisterRequestDTO;
import pe.edu.cibertec.model.Rol;
import pe.edu.cibertec.model.Usuario;
import pe.edu.cibertec.repository.RolRepository;
import pe.edu.cibertec.repository.UsuarioRepository;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario obtenerPorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
    }

    public Usuario obtenerPorUsername(String username) {
        return usuarioRepository.findByNomusuario(username);
    }

    public Usuario crear(Usuario usuario) {
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return usuarioRepository.save(usuario);
    }

    public Usuario actualizar(Integer id, Usuario usuario) {
        Usuario existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        existente.setNomusuario(usuario.getNomusuario());
        existente.setNombres(usuario.getNombres());
        existente.setApellidos(usuario.getApellidos());
        existente.setEmail(usuario.getEmail());
        existente.setActivo(usuario.getActivo());

        if (usuario.getPassword() != null && !usuario.getPassword().isEmpty()) {
            existente.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }

        return usuarioRepository.save(existente);
    }

    public void eliminar(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    public boolean validarCredenciales(String username, String password) {
        Usuario usuario = usuarioRepository.findByNomusuario(username);
        if (usuario == null) {
            return false;
        }

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            return false;
        }

        return passwordEncoder.matches(password, usuario.getPassword());
    }

    public Usuario registrar(RegisterRequestDTO dto) {
        if (usuarioRepository.existsByNomusuario(dto.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya está en uso");
        }

        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        Rol rolUsuario = rolRepository.findByNomrol("ROLE_USER");
        if (rolUsuario == null) {
            throw new RuntimeException("No se encontró el rol ROLE_USER en la base de datos");
        }

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNomusuario(dto.getUsername());
        nuevoUsuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        nuevoUsuario.setNombres(dto.getNombres());
        nuevoUsuario.setApellidos(dto.getApellidos());
        nuevoUsuario.setEmail(dto.getEmail());
        nuevoUsuario.setActivo(true);
        nuevoUsuario.setRoles(Set.of(rolUsuario));

        return usuarioRepository.save(nuevoUsuario);
    }
}