package com.PicasFijas.TatianaDana.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "partidas")
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_secreto", nullable = false, length = 4)
    private String numeroSecreto;

    @Column(nullable = false)
    private int intentos;

    @Column(name = "tiempo_segundos")
    private long tiempoSegundos;

    @Column(name = "fecha_partida")
    private LocalDateTime fechaPartida;

    @Column(nullable = false, length = 10)
    private String resultado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @PrePersist
    public void antesDeGuardar() {
        this.fechaPartida = LocalDateTime.now();
    }

    // ── Getters y Setters ───────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroSecreto() { return numeroSecreto; }
    public void setNumeroSecreto(String numeroSecreto) { this.numeroSecreto = numeroSecreto; }

    public int getIntentos() { return intentos; }
    public void setIntentos(int intentos) { this.intentos = intentos; }

    public long getTiempoSegundos() { return tiempoSegundos; }
    public void setTiempoSegundos(long tiempoSegundos) { this.tiempoSegundos = tiempoSegundos; }

    public LocalDateTime getFechaPartida() { return fechaPartida; }
    public void setFechaPartida(LocalDateTime fechaPartida) { this.fechaPartida = fechaPartida; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
