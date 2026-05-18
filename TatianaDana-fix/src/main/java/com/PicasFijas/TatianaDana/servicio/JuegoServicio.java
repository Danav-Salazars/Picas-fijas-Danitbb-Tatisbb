package com.PicasFijas.TatianaDana.servicio;

import com.PicasFijas.TatianaDana.modelo.Partida;
import com.PicasFijas.TatianaDana.modelo.Usuario;
import com.PicasFijas.TatianaDana.repositorio.PartidaRepositorio;
import com.PicasFijas.TatianaDana.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JuegoServicio {

    private final PartidaRepositorio partidaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public JuegoServicio(PartidaRepositorio partidaRepositorio,
                         UsuarioRepositorio usuarioRepositorio) {
        this.partidaRepositorio = partidaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    public String generarNumeroSecreto() {
        List<Integer> digitos = new ArrayList<>();
        for (int i = 0; i < 10; i++) digitos.add(i);
        Collections.shuffle(digitos);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) sb.append(digitos.get(i));
        return sb.toString();
    }

    public Map<String, Integer> calcularPicasYFijas(String secreto, String intento) {
        int fijas = 0, picas = 0;
        for (int i = 0; i < 4; i++) {
            if (secreto.charAt(i) == intento.charAt(i)) {
                fijas++;
            } else if (secreto.contains(String.valueOf(intento.charAt(i)))) {
                picas++;
            }
        }
        Map<String, Integer> resultado = new HashMap<>();
        resultado.put("fijas", fijas);
        resultado.put("picas", picas);
        return resultado;
    }

    public boolean esIntentoValido(String intento) {
        if (intento == null || !intento.matches("\\d{4}")) return false;
        Set<Character> vistos = new HashSet<>();
        for (char c : intento.toCharArray()) {
            if (!vistos.add(c)) return false;
        }
        return true;
    }

    public Partida guardarPartida(Usuario usuario, String numeroSecreto,
                                  int intentos, long tiempoSegundos, String resultado) {
        Partida partida = new Partida();
        partida.setUsuario(usuario);
        partida.setNumeroSecreto(numeroSecreto);
        partida.setIntentos(intentos);
        partida.setTiempoSegundos(tiempoSegundos);
        partida.setResultado(resultado);
        return partidaRepositorio.save(partida);
    }



    public List<Map<String, Object>> obtenerRanking() {

        // 1. Todas las partidas ganadas, ya ordenadas por intentos/tiempo
        List<Partida> ganadas = partidaRepositorio.todasGanadas();

        // 2. Quedar solo con la mejor partida por usuario
        Map<Long, Partida> mejorPorUsuario = new LinkedHashMap<>();
        for (Partida p : ganadas) {
            mejorPorUsuario.putIfAbsent(p.getUsuario().getId(), p);
        }

        // 3. Armar filas del ranking
        List<Map<String, Object>> ranking = new ArrayList<>();
        int posicion = 1;
        for (Partida p : mejorPorUsuario.values()) {
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("posicion",      posicion++);
            fila.put("usuario",       p.getUsuario());
            fila.put("intentos",      p.getIntentos());
            fila.put("tiempoSegundos", p.getTiempoSegundos());
            fila.put("ganador",       true);
            ranking.add(fila);
        }

        // 4. Usuarios sin ninguna victoria
        Set<Long> idsConVictoria = mejorPorUsuario.keySet();
        List<Usuario> sinVictoria = usuarioRepositorio.findAll().stream()
                .filter(u -> !idsConVictoria.contains(u.getId()))
                .sorted(Comparator.comparing(Usuario::getNombreUsuario))
                .collect(Collectors.toList());

        for (Usuario u : sinVictoria) {
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("posicion",      "-");
            fila.put("usuario",       u);
            fila.put("intentos",      null);
            fila.put("tiempoSegundos", null);
            fila.put("ganador",       false);
            ranking.add(fila);
        }

        return ranking;
    }

    public List<Partida> obtenerHistorialUsuario(Usuario usuario) {
        return partidaRepositorio.findByUsuarioOrderByFechaPartidaDesc(usuario);
    }
}
