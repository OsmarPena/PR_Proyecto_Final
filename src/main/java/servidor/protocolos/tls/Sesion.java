package servidor.protocolos.tls;

import servidor.modelos.Usuario;

// Estado de un cliente conectado; se crea una por conexión y se comparte con los controladores
public class Sesion {
    private Usuario usuario; // null mientras no haya sesión iniciada
    private int intentosFallidos = 0;

    public boolean iniciada() {
        return usuario != null;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    // Un login correcto abre la sesión y reinicia los intentos fallidos
    public void iniciar(Usuario usuario) {
        this.usuario = usuario;
        intentosFallidos = 0;
    }

    public void registrarFallo() {
        intentosFallidos++;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }
}