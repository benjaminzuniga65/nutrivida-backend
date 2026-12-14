package cl.duoc.nutrivida.service;

import cl.duoc.nutrivida.dto.UsuarioDTO;
import cl.duoc.nutrivida.exception.RecursoNoEncontradoException;
import cl.duoc.nutrivida.exception.ReglaNegocioException;
import cl.duoc.nutrivida.model.Rol;
import cl.duoc.nutrivida.model.Usuario;
import cl.duoc.nutrivida.repository.ReservaRepository;
import cl.duoc.nutrivida.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Gestión de usuarios desde el panel del administrador. */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ReservaRepository reservaRepository;
    private final RefreshTokenService refreshTokenService;

    public UsuarioService(UsuarioRepository usuarioRepository, ReservaRepository reservaRepository,
                          RefreshTokenService refreshTokenService) {
        this.usuarioRepository = usuarioRepository;
        this.reservaRepository = reservaRepository;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO> listar() {
        return usuarioRepository.findAll(Sort.by("id")).stream().map(UsuarioDTO::desde).toList();
    }

    /**
     * Cambia el rol de un usuario. Un administrador no puede quitarse el rol a sí mismo
     * (así nunca queda el sistema sin administrador por error).
     * Se cierran sus sesiones para que el próximo login refleje el rol nuevo.
     */
    @Transactional
    public UsuarioDTO cambiarRol(Long id, Rol rol, String correoAdmin) {
        Usuario usuario = buscar(id);
        if (usuario.getCorreo().equals(correoAdmin) && rol != Rol.ADMIN) {
            throw new ReglaNegocioException("No puedes quitarte el rol de administrador a ti mismo");
        }
        usuario.setRol(rol);
        refreshTokenService.revocarTodos(usuario);
        return UsuarioDTO.desde(usuarioRepository.save(usuario));
    }

    /** Elimina un usuario junto con sus reservas y sesiones. No se permite borrar la propia cuenta. */
    @Transactional
    public void eliminar(Long id, String correoAdmin) {
        Usuario usuario = buscar(id);
        if (usuario.getCorreo().equals(correoAdmin)) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta");
        }
        refreshTokenService.revocarTodos(usuario);
        reservaRepository.deleteAll(reservaRepository.findByUsuario(usuario));
        usuarioRepository.delete(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
    }
}
