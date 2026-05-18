package com.PicasFijas.TatianaDana.controlador;

import com.PicasFijas.TatianaDana.servicio.JuegoServicio;
import com.PicasFijas.TatianaDana.servicio.UsuarioServicio;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class JuegoControlador {

    private final JuegoServicio juegoServicio;
    private final UsuarioServicio usuarioServicio;

    public JuegoControlador(JuegoServicio juegoServicio, UsuarioServicio usuarioServicio) {
        this.juegoServicio = juegoServicio;
        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping("/juego")
    public String mostrarJuego(HttpSession sesion, Model model) {
        if (sesion.getAttribute("usuarioId") == null) return "redirect:/login";

        if (sesion.getAttribute("numeroSecreto") == null) {
            sesion.setAttribute("numeroSecreto", juegoServicio.generarNumeroSecreto());
            sesion.setAttribute("intentos", 0);
            sesion.setAttribute("historialIntentos", new ArrayList<Map<String, Object>>());
            sesion.setAttribute("inicioPartida", System.currentTimeMillis());
            sesion.setAttribute("juegoTerminado", false);
            sesion.removeAttribute("mensajeFinal");
        }

        model.addAttribute("nombreUsuario", sesion.getAttribute("nombreUsuario"));
        model.addAttribute("avatar", sesion.getAttribute("avatar"));
        model.addAttribute("intentos", sesion.getAttribute("intentos"));
        model.addAttribute("historialIntentos", sesion.getAttribute("historialIntentos"));
        model.addAttribute("juegoTerminado", sesion.getAttribute("juegoTerminado"));
        model.addAttribute("mensajeFinal", sesion.getAttribute("mensajeFinal"));

        if (Boolean.TRUE.equals(sesion.getAttribute("juegoTerminado"))) {
            model.addAttribute("numeroSecreto", sesion.getAttribute("numeroSecreto"));
        }
        return "juego";
    }

    @PostMapping("/juego/intentar")
    public String procesarIntento(@RequestParam String intento,
                                  HttpSession sesion,
                                  RedirectAttributes attrs) {
        if (sesion.getAttribute("usuarioId") == null) return "redirect:/login";
        if (Boolean.TRUE.equals(sesion.getAttribute("juegoTerminado"))) return "redirect:/juego";

        if (!juegoServicio.esIntentoValido(intento)) {
            attrs.addFlashAttribute("errorIntento", "Ingresa exactamente 4 dígitos distintos.");
            return "redirect:/juego";
        }

        String secreto = (String) sesion.getAttribute("numeroSecreto");
        Map<String, Integer> resultado = juegoServicio.calcularPicasYFijas(secreto, intento);

        int intentosActuales = (int) sesion.getAttribute("intentos") + 1;
        sesion.setAttribute("intentos", intentosActuales);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> historial = (List<Map<String, Object>>) sesion.getAttribute("historialIntentos");

        Map<String, Object> entrada = new LinkedHashMap<>();
        entrada.put("numero", intento);
        entrada.put("fijas", resultado.get("fijas"));
        entrada.put("picas", resultado.get("picas"));
        historial.add(entrada);

        if (resultado.get("fijas") == 4) {
            long inicio = (long) sesion.getAttribute("inicioPartida");
            long tiempoSegundos = (System.currentTimeMillis() - inicio) / 1000;
            final int ia = intentosActuales;
            final long ts = tiempoSegundos;

            usuarioServicio.buscarPorNombre((String) sesion.getAttribute("nombreUsuario"))
                    .ifPresent(u -> juegoServicio.guardarPartida(u, secreto, ia, ts, "Ganada"));

            sesion.setAttribute("juegoTerminado", true);
            sesion.setAttribute("mensajeFinal",
                    "¡Ganaste en " + intentosActuales + " intento(s) y " + tiempoSegundos + " segundos!");
        }
        return "redirect:/juego";
    }

    @GetMapping("/juego/nuevo")
    public String nuevaPartida(@RequestParam(required = false) String resultado, HttpSession sesion) {
        if (sesion.getAttribute("usuarioId") == null) return "redirect:/login";

        if ("rendirse".equals(resultado)) {
            String secreto = (String) sesion.getAttribute("numeroSecreto");
            int intentosActuales = sesion.getAttribute("intentos") != null ? (int) sesion.getAttribute("intentos") : 0;
            long inicio = sesion.getAttribute("inicioPartida") != null ? (long) sesion.getAttribute("inicioPartida") : System.currentTimeMillis();
            long tiempoSegundos = (System.currentTimeMillis() - inicio) / 1000;
            final int ia = intentosActuales;
            final long ts = tiempoSegundos;
            final String secretoFinal = secreto;

            usuarioServicio.buscarPorNombre((String) sesion.getAttribute("nombreUsuario"))
                    .ifPresent(u -> juegoServicio.guardarPartida(u, secretoFinal, ia, ts, "Perdida"));

            sesion.setAttribute("juegoTerminado", true);
            sesion.setAttribute("mensajeFinal", "Te rendiste");
            return "redirect:/juego";
        }

        sesion.removeAttribute("numeroSecreto");
        sesion.removeAttribute("intentos");
        sesion.removeAttribute("historialIntentos");
        sesion.removeAttribute("inicioPartida");
        sesion.removeAttribute("juegoTerminado");
        sesion.removeAttribute("mensajeFinal");
        return "redirect:/juego";
    }

    @GetMapping("/ranking")
    public String mostrarRanking(HttpSession sesion, Model model) {
        if (sesion.getAttribute("usuarioId") == null) return "redirect:/login";
        model.addAttribute("nombreUsuario", sesion.getAttribute("nombreUsuario"));
        model.addAttribute("avatar", sesion.getAttribute("avatar"));
        model.addAttribute("ranking", juegoServicio.obtenerRanking());
        return "ranking";
    }

    @GetMapping("/perfil")
    public String mostrarPerfil(HttpSession sesion, Model model) {
        if (sesion.getAttribute("usuarioId") == null) return "redirect:/login";
        String nombre = (String) sesion.getAttribute("nombreUsuario");
        model.addAttribute("nombreUsuario", nombre);
        model.addAttribute("avatar", sesion.getAttribute("avatar"));
        usuarioServicio.buscarPorNombre(nombre).ifPresent(u -> {
            var historial = juegoServicio.obtenerHistorialUsuario(u);
            long ganadas = historial.stream().filter(p -> "Ganada".equals(p.getResultado())).count();
            long perdidas = historial.stream().filter(p -> "Perdida".equals(p.getResultado())).count();
            model.addAttribute("historial", historial);
            model.addAttribute("totalPartidas", historial.size());
            model.addAttribute("ganadas", ganadas);
            model.addAttribute("perdidas", perdidas);
        });
        return "perfil";
    }
}
