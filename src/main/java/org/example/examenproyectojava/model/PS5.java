package org.example.examenproyectojava.model;

public class PS5 extends Consola {

    private int cantidadControles;
    private boolean incluyeGtaIV;

    public PS5(int id, String codigoId, String condicion, int precioBase, int mesesGarantia, String estado, Cliente cliente, int cantidadControles, boolean incluyeGtaIV) {
        super(id, codigoId, condicion, precioBase, mesesGarantia, estado);
        setCantidadControles(cantidadControles);
        this.incluyeGtaIV = incluyeGtaIV;
    }

    public int getCantidadControles() {
        return cantidadControles;
    }

    public void setCantidadControles(int cantidadControles) {
        if(cantidadControles != 1 && cantidadControles != 2) {
            throw new IllegalArgumentException("El cantidad de controles puede ser de 1 o 2 unidades.");
        }
        this.cantidadControles = cantidadControles;
    }

    public boolean isIncluyeGtaIV() {
        return incluyeGtaIV;
    }

    public void setIncluyeGtaIV(boolean incluyeGtaIV) {
        this.incluyeGtaIV = incluyeGtaIV;
    }

    @Override
    public int calcularPrecioFinal() {
        double total = getPrecioBase();
        if ("Usada".equalsIgnoreCase(getCondicion()) ) {
            total = total * 0.75;
        }
        if (cantidadControles == 2) {
            total += 45000;
        }
        if (incluyeGtaIV){
            total += 45000;
        }

        return (int) Math.round(total);
    }

    @Override
    public String getTipoConsola() {
        return "PS5";
    }

    @Override
    public int calcularMesesGarantia() {
        return getMesesGarantia();
    }

    @Override
    public String obtenerDetalleGarantia() {
        return "";
    }
}