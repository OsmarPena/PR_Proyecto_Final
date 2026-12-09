package servidor.modelos;

import java.time.LocalDateTime;

public class Respuesta {

    private int idRespuesta;
    private int idParticipante;
    private int idPregunta;
    private int idOpcion;
    private boolean esCorrecta;
    private int tiempoRespuesta;
    private int puntosObtenidos;
    private LocalDateTime fechaRespuesta;

    public Respuesta() {
    }

    public Respuesta(int idRespuesta, int idParticipante, int idPregunta, int idOpcion, boolean esCorrecta, int tiempoRespuesta, int puntosObtenidos, LocalDateTime fechaRespuesta) {
        this.idRespuesta = idRespuesta;
        this.idParticipante = idParticipante;
        this.idPregunta = idPregunta;
        this.idOpcion = idOpcion;
        this.esCorrecta = esCorrecta;
        this.tiempoRespuesta = tiempoRespuesta;
        this.puntosObtenidos = puntosObtenidos;
        this.fechaRespuesta = fechaRespuesta;
    }

    public int getIdRespuesta() {
        return idRespuesta;
    }

    public void setIdRespuesta(int idRespuesta) {
        this.idRespuesta = idRespuesta;
    }

    public int getIdParticipante() {
        return idParticipante;
    }

    public void setIdParticipante(int idParticipante) {
        this.idParticipante = idParticipante;
    }

    public int getIdPregunta() {
        return idPregunta;
    }

    public void setIdPregunta(int idPregunta) {
        this.idPregunta = idPregunta;
    }

    public int getIdOpcion() {
        return idOpcion;
    }

    public void setIdOpcion(int idOpcion) {
        this.idOpcion = idOpcion;
    }

    public boolean isEsCorrecta() {
        return esCorrecta;
    }

    public void setEsCorrecta(boolean esCorrecta) {
        this.esCorrecta = esCorrecta;
    }

    public int getTiempoRespuesta() {
        return tiempoRespuesta;
    }

    public void setTiempoRespuesta(int tiempoRespuesta) {
        this.tiempoRespuesta = tiempoRespuesta;
    }

    public int getPuntosObtenidos() {
        return puntosObtenidos;
    }

    public void setPuntosObtenidos(int puntosObtenidos) {
        this.puntosObtenidos = puntosObtenidos;
    }

    public LocalDateTime getFechaRespuesta() {
        return fechaRespuesta;
    }

    public void setFechaRespuesta(LocalDateTime fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
    }
}