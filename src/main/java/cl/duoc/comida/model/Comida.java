package cl.duoc.comida.model;

public abstract class Comida {

    public static final double PRECIO_BASE_MINIMO = 1.0;

    private int id;
    private String codigo;
    private String nombre;
    private double precioBase;
    private String estado;
    private Categoria categoria;

    protected Comida(String codigo, String nombre, double precioBase, Categoria categoria) {
        setCodigo(codigo);
        setNombre(nombre);
        setPrecioBase(precioBase);
        setCategoria(categoria);
        this.estado = EstadoComida.INICIAL;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        String codigoLimpio = codigo.trim().toUpperCase();
        if (!codigoLimpio.matches(getPatronCodigo())) {
            throw new IllegalArgumentException(getMensajeFormatoCodigo());
        }
        this.codigo = codigoLimpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase < PRECIO_BASE_MINIMO) {
            throw new IllegalArgumentException("El precio base debe ser mayor que cero.");
        }
        this.precioBase = precioBase;
    }

    public void setPrecioBase(String textoPrecio) {
        if (textoPrecio == null || textoPrecio.isBlank()) {
            throw new IllegalArgumentException("El precio base no puede estar vacío.");
        }
        try {
            double valor = Double.parseDouble(textoPrecio.trim().replace(',', '.'));
            setPrecioBase(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El precio base debe ser un número válido.");
        }
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = EstadoComida.validar(estado);
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("Debe seleccionar una categoría.");
        }
        this.categoria = categoria;
    }

    public abstract String getTipo();

    public abstract double calcularCostoVenta();

    protected abstract String getPatronCodigo();

    protected abstract String getMensajeFormatoCodigo();
}