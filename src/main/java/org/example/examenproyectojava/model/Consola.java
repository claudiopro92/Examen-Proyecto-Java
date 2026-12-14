package org.example.examenproyectojava.model;

public abstract class Consola implements Garantisable {

    public static final String ESTADO_RESERVADA = "Reservada";
    public static final String ESTADO_PAGADA = "Pagada";
    public static final String ESTADO_ENTREGADA = "Entregada";

    private int id;
    private String codigoId;
    private String condicion;
    private int precioBase;
    private int mesesGarantia;
    private String estado;
    private Cliente cliente;

    public Consola(int id, String codigoId, String condicion, int precioBase, int mesesGarantia, String estado, Cliente cliente) {
        // ... tus validaciones actuales ...
        this.id = id;
        this.codigoId = codigoId;
        this.condicion = condicion;
        this.precioBase = precioBase;
        this.mesesGarantia = mesesGarantia;
        this.estado = estado;
        this.cliente = cliente; // <-- AGREGA ESTA LÍNEA AQUÍ
    }


    public abstract int calcularPrecioFinal();

    public abstract String getTipoConsola();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id invalido, no puede ser igual o menor a 0.");
        }
        this.id = id;
    }

    public String getCodigoId() {
        return codigoId;
    }

    private void setCodigoId(String codigoId) {
        if (codigoId == null || !codigoId.trim().matches("^[A-Za-z]{2}\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener 2 letras y 4 dígitos (ej. GZ0013).");
        }
        if (this.codigoId == null) {
            this.codigoId = codigoId.trim().toUpperCase();
        }
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) {
        if (!"Nueva".equalsIgnoreCase(condicion) && !"Usada".equalsIgnoreCase(condicion)) {
            throw new IllegalArgumentException("La condición debe ser 'Nueva' o 'Usada'.");
        }
        this.condicion = condicion.substring(0, 1).toUpperCase() + condicion.substring(1).toLowerCase();
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        if (precioBase < 100000 || precioBase > 800000) {
            throw new IllegalArgumentException("La precio de base debe estar entre $100.000 a $800.000.");
        }
        this.precioBase = precioBase;
    }

    public int getMesesGarantia() {
        return mesesGarantia;
    }

    public void setMesesGarantia(int mesesGarantia) {
        if (mesesGarantia != 3 && mesesGarantia != 6 && mesesGarantia != 9 && mesesGarantia != 12) {
            throw new IllegalArgumentException("La garantía debe ser de 3, 6, 9 o 12 meses.");
        }
        this.mesesGarantia = mesesGarantia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!ESTADO_RESERVADA.equalsIgnoreCase(estado) && !ESTADO_PAGADA.equalsIgnoreCase(estado) && !ESTADO_ENTREGADA.equalsIgnoreCase(estado)) {
            throw new IllegalArgumentException("El estado debe ser Reservada, Pagada o Entregada.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}
