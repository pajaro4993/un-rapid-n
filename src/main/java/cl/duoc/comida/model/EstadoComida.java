package cl.duoc.comida.model;

public final class EstadoComida {

    public static final String DISPONIBLE = "Disponible";
    public static final String EN_PREPARACION = "En preparación";
    public static final String AGOTADO = "Agotado";

    public static final String[] VALORES = {
            DISPONIBLE,
            EN_PREPARACION,
            AGOTADO
    };

    public static final String INICIAL = DISPONIBLE;

    private EstadoComida() {
    }

    public static boolean esValido(String estado) {
        if (estado == null) {
            return false;
        }
        for (String valor : VALORES) {
            if (valor.equals(estado)) {
                return true;
            }
        }
        return false;
    }

    public static String validar(String estado) {
        if (!esValido(estado)) {
            throw new IllegalArgumentException(
                    "Estado inválido. Valores permitidos: Disponible, En preparación, Agotado."
            );
        }
        return estado;
    }
}