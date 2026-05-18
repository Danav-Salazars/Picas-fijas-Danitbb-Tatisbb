package com.PicasFijas.TatianaDana.controlador;

import com.PicasFijas.TatianaDana.modelo.Usuario;
import com.PicasFijas.TatianaDana.servicio.UsuarioServicio;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class LoginControlador {

    private final UsuarioServicio usuarioServicio;

    public LoginControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String mostrarLogin(HttpSession sesion) {
        if (sesion.getAttribute("usuarioId") != null) return "redirect:/juego";
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String nombreUsuario,
                                HttpSession sesion,
                                RedirectAttributes attrs) {
        Optional<Usuario> opt = usuarioServicio.buscarPorNombre(nombreUsuario.trim());
        if (opt.isEmpty()) {
            attrs.addFlashAttribute("error", "Usuario no encontrado. ¿Quieres registrarte?");
            return "redirect:/login";
        }
        Usuario usuario = opt.get();
        sesion.setAttribute("usuarioId", usuario.getId());
        sesion.setAttribute("nombreUsuario", usuario.getNombreUsuario());
        sesion.setAttribute("avatar", usuario.getAvatar());
        return "redirect:/juego";
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(@RequestParam String nombreUsuario,
                                   @RequestParam String avatar,
                                   HttpSession sesion,
                                   RedirectAttributes attrs) {
        try {
            Usuario usuario = usuarioServicio.registrar(nombreUsuario.trim(), avatar);
            sesion.setAttribute("usuarioId", usuario.getId());
            sesion.setAttribute("nombreUsuario", usuario.getNombreUsuario());
            sesion.setAttribute("avatar", usuario.getAvatar());
            return "redirect:/juego";
        } catch (RuntimeException e) {
            attrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/registro";
        }
    }

    @GetMapping("/salir")
    public String cerrarSesion(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }
}
