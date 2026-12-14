package org.example.examenproyectojava.model;

//clase hija que hereda de consola e implementa
public class XboxSeriesX extends Consola {

    //atributos especificos de la clase.
    private boolean incluyeGamePass;
    private boolean incluyeCargadorBaterias;

    public XboxSeriesX(int id, String codigoId, String condicion, int precioBase, int mesesGarantia, String estado, Cliente cliente, boolean incluyeGamePass, boolean incluyeCargadorBaterias) {
        super(id, codigoId, condicion, precioBase, mesesGarantia, estado, cliente); // <-- Asegúrate de que 'cliente' esté aquí
        this.incluyeGamePass = incluyeGamePass;
        this.incluyeCargadorBaterias = incluyeCargadorBaterias;
    }

    public boolean isIncluyeGamePass() {
        return incluyeGamePass;
    }

    public void setIncluyeGamePass(boolean incluyeGamePass) {
        this.incluyeGamePass = incluyeGamePass;
    }

    public boolean isIncluyeCargadorBaterias() {
        return incluyeCargadorBaterias;
    }

    public void setIncluyeCargadorBaterias(boolean incluyeCargadorBaterias) {
        this.incluyeCargadorBaterias = incluyeCargadorBaterias;
    }

    @Override
    public int calcularPrecioFinal() {

        double total = getPrecioBase();
        if ("Usada".equalsIgnoreCase(getCondicion()) ) {
            total = total * 0.75;
        }
        if (incluyeGamePass) {
            total += 60000;
        }
        if (incluyeCargadorBaterias){
            total += 20000;
        }
        return (int) Math.round(total);
    }

    @Override
    public String getTipoConsola() {
        return "Xbox Serie X";
    }

    @Override
    public int calcularMesesGarantia() {
        return getMesesGarantia();
    }


    @Override
    public String obtenerDetalleGarantia() {
        String gamePass = incluyeGamePass ? "con Game pass 12 mese" : "sin gamePass";
        String cargador = incluyeCargadorBaterias ? "con Cargador Baterias" : "sin Cargador";
        return "Xbox Serie X - " + gamePass + " - " + cargador + ".";
    }
}
