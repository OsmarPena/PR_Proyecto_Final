package servidor.modelos;

import java.time.LocalDateTime;

public class Trivia {

    private int idTrivia;
    private int idUsuario;
    private String titulo;
    private String tema;
    private String descripcion;
    private LocalDateTime fechaCreacion;

    public Trivia() {
    }

    public Trivia(int idTrivia, int idUsuario, String titulo, String tema, String descripcion, LocalDateTime fechaCreacion) {
        this.idTrivia = idTrivia;
        this.idUsuario = idUsuario;
        this.titulo = titulo;
        this.tema = tema;
        this.descripcion = descripcion;
        this.fechaCreacion = fechaCreacion;
    }

    public int getIdTrivia() {
        return idTrivia;
    }

    public void setIdTrivia(int idTrivia) {
        this.idTrivia = idTrivia;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = tema;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}