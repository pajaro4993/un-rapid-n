package cl.duoc.comida.model;

public class Completo extends Comida implements ConExtra {

    public static final String TIPO = "Completo";
    public static final String PATRON_CODIGO = "^COM-\\d{3}$";
    public static final String[] TIPOS_SALCHICHA = {"Vienesa", "Alemana", "Vegetariana"};

    private String tipoSalchicha;
    private boolean conPalta;
    private boolean conTomate;

    public Completo(String codigo, String nombre, double precioBase,
                    Categoria categoria, String tipoSalchicha,
                    boolean conPalta, boolean conTomate) {
        super(codigo, nombre, precioBase, categoria);
        setTipoSalchicha(tipoSalchicha);
        setConExtra(conPalta);
        setConTomate(conTomate);
    }

    public Completo(String codigo, String nombre, double precioBase,
                    Categoria categoria, String tipoSalchicha, boolean conPalta) {
        this(codigo, nombre, precioBase, categoria, tipoSalchicha, conPalta, false);
    }

    public Completo(String codigo, String nombre, double precioBase,
                    Categoria categoria, String tipoSalchicha) {
        this(codigo, nombre, precioBase, categoria, tipoSalchicha, false, false);
    }

    public String getTipoSalchicha() {
        return tipoSalchicha;
    }

    public void setTipoSalchicha(String tipoSalchicha) {
        if (tipoSalchicha == null || tipoSalchicha.isBlank()) {
            throw new IllegalArgumentException("El tipo de salchicha no puede estar vacío.");
        }
        String limpio = tipoSalchicha.trim();
        boolean valido = false;
        for (String opcion : TIPOS_SALCHICHA) {
            if (opcion.equalsIgnoreCase(limpio)) {
                valido = true;
                limpio = opcion;
                break;
            }
        }
        if (!valido) {
            throw new IllegalArgumentException(
                    "Tipo de salchicha inválido. Opciones: Vienesa, Alemana, Vegetariana."
            );
        }
        this.tipoSalchicha = limpio;
    }

    @Override
    public boolean isConExtra() {
        return conPalta;
    }

    @Override
    public void setConExtra(boolean conExtra) {
        this.conPalta = conExtra;
    }

    public boolean isConTomate() {
        return conTomate;
    }

    public void setConTomate(boolean conTomate) {
        this.conTomate = conTomate;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    protected String getPatronCodigo() {
        return PATRON_CODIGO;
    }

    @Override
    protected String getMensajeFormatoCodigo() {
        return "El código de un Completo debe tener el formato COM-000 (tres dígitos).";
    }

    @Override
    public double calcularCostoVenta() {
        double costo = getPrecioBase();
        if (conPalta) {
            costo += 500;
        }
        if (conTomate) {
            costo += 300;
        }
        return costo;
    }
}