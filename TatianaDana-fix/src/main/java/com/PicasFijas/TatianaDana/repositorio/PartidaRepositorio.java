package com.PicasFijas.TatianaDana.repositorio;

import com.PicasFijas.TatianaDana.modelo.Partida;
import com.PicasFijas.TatianaDana.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartidaRepositorio extends JpaRepository<Partida, Long> {

    List<Partida> findByUsuarioOrderByFechaPartidaDesc(Usuario usuario);


    @Query("SELECT p FROM Partida p JOIN FETCH p.usuario WHERE p.resultado = 'Ganada' ORDER BY p.intentos ASC, p.tiempoSegundos ASC")
    List<Partida> todasGanadas();
}
