package com.PicasFijas.TatianaDana.servicio;

import com.PicasFijas.TatianaDana.modelo.Usuario;
import com.PicasFijas.TatianaDana.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    public Usuario registrar(String nombreUsuario, String avatar) {
        if (usuarioRepositorio.existsByNombreUsuario(nombreUsuario)) {
            throw new RuntimeException("El nombre de usuario '" + nombreUsuario + "' ya está en uso. Elige otro.");
        }
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setAvatar(avatar);
        return usuarioRepositorio.save(usuario);
    }

    public Optional<Usuario> buscarPorNombre(String nombreUsuario) {
        return usuarioRepositorio.findByNombreUsuario(nombreUsuario);
    }
}
