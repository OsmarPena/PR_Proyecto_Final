package servidor.protocolos.tls;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

// Utilidades para leer las peticiones y armar las respuestas JSON del protocolo
public final class Respuestas {
    private Respuestas() {
    }

    // Lee un campo de texto del JSON; null en caso de no existir
    public static String texto(JsonObject json, String clave) {
        JsonElement valor = json.get(clave);

        if (valor == null || !valor.isJsonPrimitive())
            return null;

        return valor.getAsString();
    }

    // Respuesta exitosa: {"estado":"OK","idUsuario": ,"nombre":" "}
    public static String ok(int idUsuario, String nombre) {
        JsonObject respuesta = new JsonObject();
        respuesta.addProperty("estado", "OK");
        respuesta.addProperty("idUsuario", idUsuario);
        respuesta.addProperty("nombre", nombre);
        return respuesta.toString();
    }

    public static String ok() {
        JsonObject respuesta = new JsonObject();
        respuesta.addProperty("estado", "OK");
        return respuesta.toString();
    }

    // Lee un campo entero del JSON; null si no existe o no es un número
    public static Integer entero(JsonObject json, String clave) {
        JsonElement valor = json.get(clave);
        if (valor == null || !valor.isJsonPrimitive() || !valor.getAsJsonPrimitive().isNumber())
            return null;
        return valor.getAsInt();
    }

    // Respuesta con error: {"estado":"ERROR","codigo":"NOMBRE_EXISTENTE"}
    public static String error(String codigo) {
        JsonObject respuesta = new JsonObject();
        respuesta.addProperty("estado", "ERROR");
        respuesta.addProperty("codigo", codigo);
        return respuesta.toString();
    }
}
