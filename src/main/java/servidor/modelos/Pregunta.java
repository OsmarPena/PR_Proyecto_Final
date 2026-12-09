package servidor.modelos;

public class Pregunta {

    private int idPregunta;
    private int idTrivia;
    private String pregunta;
    private int tiempoLimite;
    private int puntos;

    public Pregunta() {
    }

    public Pregunta(int idPregunta, int idTrivia, String pregunta, int tiempoLimite, int puntos) {
        this.idPregunta = idPregunta;
        this.idTrivia = idTrivia;
        this.pregunta = pregunta;
        this.tiempoLimite = tiempoLimite;
        this.puntos = puntos;
    }

    public int getIdPregunta() {
        return idPregunta;
    }

    public void setIdPregunta(int idPregunta) {
        this.idPregunta = idPregunta;
    }

    public int getIdTrivia() {
        return idTrivia;
    }

    public void setIdTrivia(int idTrivia) {
        this.idTrivia = idTrivia;
    }

    public String getPregunta() {
        return pregunta;
    }

    public void setPregunta(String pregunta) {
        this.pregunta = pregunta;
    }

    public int getTiempoLimite() {
        return tiempoLimite;
    }

    public void setTiempoLimite(int tiempoLimite) {
        this.tiempoLimite = tiempoLimite;
    }

    public int getPuntos() {
        return puntos;
    }

    public void setPuntos(int puntos) {
        this.puntos = puntos;
    }
}