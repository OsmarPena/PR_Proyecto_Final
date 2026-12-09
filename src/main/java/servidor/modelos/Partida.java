package servidor.modelos;

import java.time.LocalDateTime;

public class Partida {

    private int idPartida;
    private int idTrivia;
    private int idAnfitrion;
    private String codigo;
    private String estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;

    public Partida() {
    }

    public Partida(int idPartida, int idTrivia, int idAnfitrion, String codigo, String estado, LocalDateTime fechaCreacion, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        this.idPartida = idPartida;
        this.idTrivia = idTrivia;
        this.idAnfitrion = idAnfitrion;
        this.codigo = codigo;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public int getIdPartida() {
        return idPartida;
    }

    public void setIdPartida(int idPartida) {
        this.idPartida = idPartida;
    }

    public int getIdTrivia() {
        return idTrivia;
    }

    public void setIdTrivia(int idTrivia) {
        this.idTrivia = idTrivia;
    }

    public int getIdAnfitrion() {
        return idAnfitrion;
    }

    public void setIdAnfitrion(int idAnfitrion) {
        this.idAnfitrion = idAnfitrion;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDateTime fechaFin) {
        this.fechaFin = fechaFin;
    }
}