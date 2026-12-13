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

    public Consola(int id, String codigoId, String condicion, int precioBase, int mesesGarantia, String estado) {
        this.id = id;
        this.codigoId = codigoId;
        this.condicion = condicion;
        this.precioBase = precioBase;
        this.mesesGarantia = mesesGarantia;
        this.estado = estado;
        this.cliente = cliente;
    }
    // cliente? se agrega aqui?

    public abstract int calcularPrecioFinal();
    public abstract String getTipoConsola();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id > 0 ){
            throw  new IllegalArgumentException("Id invalido, mo puede ser igual o menor a 0.");
        }
        this.id = id;
    }

    public String getCodigoId() {
        return codigoId;
    }

    public void setCodigoId(String codigoId) {
        if (codigoId == null || !codigoId.trim().matches("^[A-Za-z]{2}//d{4}$"))
            throw new IllegalArgumentException("El codigo debe contener 2 letras y cuatro digitos.");

        this.codigoId = codigoId;
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) {
        if(!"Nueva".equalsIgnoreCase(condicion) && !"Usada".equalsIgnoreCase(condicion)) {
            throw new IllegalArgumentException("La condicion debe ser nueva o usada.");

        }
        this.condicion = condicion;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        if (precioBase < 100000 || precioBase > 800000){
            throw new IllegalArgumentException("La precio de base debe ser mayor a $100.000 y menor a $800.000.");
        }
        this.precioBase = precioBase;
    }

    public int getMesesGarantia() {
        return mesesGarantia;
    }

    public void setMesesGarantia(int mesesGarantia) {
        if (mesesGarantia < 3 || mesesGarantia > 12){
            // opciones de 3,6,9,12 meses en int?
            throw new IllegalArgumentException("Debe elejir garantia de 3, 6, 9 o 12 meses.");
        }
        this.mesesGarantia = mesesGarantia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if(ESTADO_RESERVADA.equalsIgnoreCase(estado) && ESTADO_PAGADA.equalsIgnoreCase(estado) &&  ESTADO_ENTREGADA.equalsIgnoreCase(estado)){
            throw new IllegalArgumentException("Debe ingresar un estado.");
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
