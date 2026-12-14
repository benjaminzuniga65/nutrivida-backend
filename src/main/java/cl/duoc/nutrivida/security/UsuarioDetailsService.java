package cl.duoc.nutrivida.security;

import cl.duoc.nutrivida.model.Usuario;
import cl.duoc.nutrivida.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Le dice a Spring Security cómo buscar un usuario en MySQL.
 * Lo usan el login (para comparar la contraseña con BCrypt) y el filtro JWT
 * (para cargar el rol actualizado del usuario en cada petición).
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByCorreo(correo.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("No existe un usuario con el correo " + correo));

        // roles("ADMIN") se transforma en la autoridad "ROLE_ADMIN", que es la que revisa hasRole("ADMIN")
        return User.withUsername(usuario.getCorreo())
                .password(usuario.getContrasena())
                .roles(usuario.getRol().name())
                .build();
    }
}
