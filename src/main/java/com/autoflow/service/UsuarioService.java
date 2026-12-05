package com.autoflow.service;

import com.autoflow.domain.Cliente;
import com.autoflow.domain.Rol;
import com.autoflow.domain.Usuario;
import com.autoflow.repository.RolRepository;
import com.autoflow.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final String ADMINISTRADOR = "ADMINISTRADOR";
    private static final String CLIENTE = "CLIENTE";
    private static final int LARGO_MINIMO = 6;

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final ClienteService clienteService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return usuarioRepository.findAllByOrderByNombreAsc();
        }
        return usuarioRepository.consultaPorTexto(texto.trim());
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    //Mismo nombre que en Tienda: lo usa OrdenServicioController para HU-R17
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAllByOrderByIdRolAsc();
    }

    //Al editar, el personal solo elige entre los roles del personal
    @Transactional(readOnly = true)
    public List<Rol> getRolesDePersonal() {
        return getRoles().stream()
                .filter(rol -> !CLIENTE.equals(rol.getNombre()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Cliente> getClientesSinCuenta() {
        return clienteService.getClientesSinCuenta();
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> getClienteDe(Integer idUsuario) {
        return clienteService.getClienteDe(idUsuario);
    }

    @Transactional
    public void save(Usuario usuario, Integer idRol, Integer idCliente) {
        var rol = rolRepository.findById(idRol == null ? -1 : idRol)
                .orElseThrow(() -> new IllegalArgumentException("usuario.error03"));
        if (usuario.getIdUsuario() == null) {
            registrar(usuario, rol, idCliente);
        } else {
            actualizar(usuario, rol);
        }
        usuarioRepository.flush();
    }

    //Registrar: la contrasena es obligatoria y el nombre de usuario no se puede repetir
    private void registrar(Usuario usuario, Rol rol, Integer idCliente) {
        if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            throw new IllegalArgumentException("usuario.error06");
        }
        revisarLargo(usuario.getPassword());
        if (usuarioRepository.existsByUsername(usuario.getUsername().trim())) {
            throw new IllegalArgumentException("usuario.error02");
        }
        Cliente cliente = null;
        if (CLIENTE.equals(rol.getNombre())) {
            //Un usuario CLIENTE se une a un cliente que todavia no tenga cuenta
            cliente = clienteService.getCliente(idCliente == null ? -1 : idCliente)
                    .orElseThrow(() -> new IllegalArgumentException("usuario.error04"));
            if (cliente.getUsuario() != null) {
                throw new IllegalArgumentException("usuario.error04");
            }
        }
        usuario.setUsername(usuario.getUsername().trim());
        usuario.setNombre(usuario.getNombre().trim());
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword().trim()));
        usuario.setRol(rol);
        usuarioRepository.save(usuario);
        if (cliente != null) {
            cliente.setUsuario(usuario);
        }
    }

    //Actualizar: el nombre de usuario no cambia y la contrasena solo si se escribio una nueva
    private void actualizar(Usuario usuario, Rol rol) {
        var actual = usuarioRepository.findById(usuario.getIdUsuario())
                .orElseThrow(() -> new IllegalArgumentException("usuario.error01"));
        //Un cliente no pasa a ser personal ni el personal a cliente
        if (CLIENTE.equals(actual.getRol().getNombre()) != CLIENTE.equals(rol.getNombre())) {
            throw new IllegalArgumentException("usuario.error03");
        }
        //Siempre debe quedar un administrador activo para poder entrar al sistema
        boolean eraAdministrador = ADMINISTRADOR.equals(actual.getRol().getNombre()) && actual.isActivo();
        boolean seguiraSiendo = ADMINISTRADOR.equals(rol.getNombre()) && usuario.isActivo();
        if (eraAdministrador && !seguiraSiendo
                && usuarioRepository.contarActivosPorRol(ADMINISTRADOR) <= 1) {
            throw new IllegalArgumentException("usuario.error05");
        }
        actual.setNombre(usuario.getNombre().trim());
        actual.setRol(rol);
        actual.setActivo(usuario.isActivo());
        if (usuario.getPassword() != null && !usuario.getPassword().isBlank()) {
            revisarLargo(usuario.getPassword());
            actual.setPassword(passwordEncoder.encode(usuario.getPassword().trim()));
        }
    }

    private void revisarLargo(String password) {
        if (password.trim().length() < LARGO_MINIMO) {
            throw new IllegalArgumentException("usuario.error08");
        }
    }
}
