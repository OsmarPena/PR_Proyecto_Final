package servidor.protocolos.tls;

import servidor.modelos.Partida;
import servidor.modelos.Usuario;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// Estado de un cliente conectado; se crea una por conexión y se comparte con los controladores
public class Sesion {
    // NUEVO: ids de los usuarios con sesión abierta en este momento, compartido por todas las conexiones.
    // Se usa un Set concurrente porque lo tocan varios hilos (uno por cliente) a la vez
    private static final Set<Integer> CONECTADOS = ConcurrentHashMap.newKeySet();

    private Usuario usuario; // null mientras no haya sesión iniciada
    private Partida partida; // partida en la que está el usuario; null si ninguna
    private int intentosFallidos = 0;

    public boolean iniciada() {
        return usuario != null;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    /*  Un login correcto abre la sesión y reinicia los intentos fallidos.
        Ahora puede devolver false si el usuario ya tiene una sesión conectada,
        no se puede tener dos logins simultáneos a la vez.
     */
    public boolean iniciar(Usuario usuario) {
        liberarUsuario(); // si esta conexión ya tenía a alguien, deja de ocuparlo
        if (!CONECTADOS.add(usuario.getIdUsuario())) {
            return false;
        }
        this.usuario = usuario;
        intentosFallidos = 0;
        return true;
    }

    // Se llama al terminar la conexión para que el usuario pueda volver a entrar
    public void cerrar() {
        liberarUsuario();
    }

    private void liberarUsuario() {
        if (usuario != null) {
            CONECTADOS.remove(usuario.getIdUsuario());
            usuario = null;
        }
    }

    public Partida getPartida() {
        return partida;
    }

    public void setPartida(Partida partida) {
        this.partida = partida;
    }

    public void registrarFallo() {
        intentosFallidos++;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }
}
