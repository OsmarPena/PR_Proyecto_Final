package servidor.modelos;

import java.time.LocalDateTime;

public class Participante {

    private int idParticipante;
    private int idPartida;
    private int idUsuario;
    private int puntaje;
    private LocalDateTime fechaUnion;

    public Participante() {
    }

    public Participante(int idParticipante, int idPartida, int idUsuario, int puntaje, LocalDateTime fechaUnion) {
        this.idParticipante = idParticipante;
        this.idPartida = idPartida;
        this.idUsuario = idUsuario;
        this.puntaje = puntaje;
        this.fechaUnion = fechaUnion;
    }

    public int getIdParticipante() {
        return idParticipante;
    }

    public void setIdParticipante(int idParticipante) {
        this.idParticipante = idParticipante;
    }

    public int getIdPartida() {
        return idPartida;
    }

    public void setIdPartida(int idPartida) {
        this.idPartida = idPartida;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(int puntaje) {
        this.puntaje = puntaje;
    }

    public LocalDateTime getFechaUnion() {
        return fechaUnion;
    }

    public void setFechaUnion(LocalDateTime fechaUnion) {
        this.fechaUnion = fechaUnion;
    }
}