package org.example.examenproyectojava.model;

public class PS5 extends Consola{

    private int cantidadControles;
    private boolean incluyeGtaVI;

    public PS5(int id, String codigoId, String condicion, int precioBase, int mesesGarantia, String estado, Cliente cliente, int cantidadControles, boolean incluyeGtaVI) {
        super(id, codigoId, condicion, precioBase, mesesGarantia, estado, cliente); // <-- Asegúrate de que 'cliente' esté aquí
        this.cantidadControles = cantidadControles;
        this.incluyeGtaVI = incluyeGtaVI;
    }

    public int getCantidadControles() {
        return cantidadControles;
    }

    public void setCantidadControles(int cantidadControles) {
        if(cantidadControles != 1 && cantidadControles != 2) {
            throw new IllegalArgumentException("La cantidad de controles puede ser de 1 o 2 unidades.");
        }
        this.cantidadControles = cantidadControles;
    }

    public boolean isIncluyeGtaVI() {
        return incluyeGtaVI;
        //ESGTAVI, NO IV
    }

    public void setIncluyeGtaVI(boolean incluyeGtaVI) {
        this.incluyeGtaVI = incluyeGtaVI;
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
        if (incluyeGtaVI){
            total += 55000;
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
        String juego = incluyeGtaVI ? "incluye GTA VI" : "sin GTA VI";
        return "PS5 (" + getCondicion() + ") - Garantía: " + calcularMesesGarantia()
                + " meses | Accesorios: " + cantidadControles + " control(es), " + juego + ".";
    }


}