package servidor.modelos;

public class Opcion {
    private int idOpcion;
    private int idPregunta;
    private String opcion;
    private boolean esCorrecta;

    public Opcion() {
    }

    public Opcion(int idOpcion, int idPregunta, String opcion, boolean esCorrecta) {
        this.idOpcion = idOpcion;
        this.idPregunta = idPregunta;
        this.opcion = opcion;
        this.esCorrecta = esCorrecta;
    }

    public void setIdOpcion(int idOpcion) {
        this.idOpcion = idOpcion;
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

    public String getOpcion() {
        return opcion;
    }

    public void setOpcion(String opcion) {
        this.opcion = opcion;
    }

    public boolean isEsCorrecta() {
        return esCorrecta;
    }

    public void setEsCorrecta(boolean esCorrecta) {
        this.esCorrecta = esCorrecta;
    }
}
