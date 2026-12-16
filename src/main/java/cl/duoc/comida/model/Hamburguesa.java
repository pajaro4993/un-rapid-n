package cl.duoc.comida.model;

public class Hamburguesa extends Comida implements ConExtra {

    public static final String TIPO = "Hamburguesa";
    public static final String PATRON_CODIGO = "^HAM-\\d{3}$";
    public static final String[] TIPOS_CARNE = {"Vacuno", "Pollo", "Veggie"};

    private String tipoCarne;
    private int cantidadMedallones;
    private boolean conExtra;

    public Hamburguesa(String codigo, String nombre, double precioBase,
                       Categoria categoria, String tipoCarne,
                       int cantidadMedallones, boolean conQueso) {
        super(codigo, nombre, precioBase, categoria);
        setTipoCarne(tipoCarne);
        setCantidadMedallones(cantidadMedallones);
        setConExtra(conQueso);
    }

    public Hamburguesa(String codigo, String nombre, double precioBase,
                       Categoria categoria, String tipoCarne, int cantidadMedallones) {
        this(codigo, nombre, precioBase, categoria, tipoCarne, cantidadMedallones, false);
    }

    public String getTipoCarne() {
        return tipoCarne;
    }

    public void setTipoCarne(String tipoCarne) {
        if (tipoCarne == null || tipoCarne.isBlank()) {
            throw new IllegalArgumentException("El tipo de carne no puede estar vacío.");
        }
        String limpio = tipoCarne.trim();
        boolean valido = false;
        for (String opcion : TIPOS_CARNE) {
            if (opcion.equalsIgnoreCase(limpio)) {
                valido = true;
                limpio = opcion;
                break;
            }
        }
        if (!valido) {
            throw new IllegalArgumentException(
                    "Tipo de carne inválido. Opciones: Vacuno, Pollo, Veggie."
            );
        }
        this.tipoCarne = limpio;
    }

    public int getCantidadMedallones() {
        return cantidadMedallones;
    }

    public void setCantidadMedallones(int cantidadMedallones) {
        if (cantidadMedallones < 1 || cantidadMedallones > 3) {
            throw new IllegalArgumentException(
                    "La cantidad de medallones debe estar entre 1 y 3."
            );
        }
        this.cantidadMedallones = cantidadMedallones;
    }

    @Override
    public boolean isConExtra() {
        return conExtra;
    }

    @Override
    public void setConExtra(boolean conExtra) {
        this.conExtra = conExtra;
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
        return "El código de una Hamburguesa debe tener el formato HAM-000 (tres dígitos).";
    }

    @Override
    public double calcularCostoVenta() {
        double costo = getPrecioBase() + (cantidadMedallones * 1200);
        if (conExtra) {
            costo += 700;
        }
        return costo;
    }
}