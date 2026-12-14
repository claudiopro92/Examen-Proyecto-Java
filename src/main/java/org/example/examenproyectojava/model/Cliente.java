package org.example.examenproyectojava.model;

public class Cliente {

    //atributos del cliente.
    private String rut;
    private String nombre;

    public Cliente(String rut, String nombre) {
        setRut(rut);
        setNombre(nombre);
    }

    public String getRut() {
        return rut;
    }


    //validacion de rut, sin puntos y con guion.
    public void setRut(String rut) {
        //duda con el ingreso de rut
        if(rut == null || !rut.trim().matches("^\\d{7,8}-[0-9K]$")){
        throw new IllegalArgumentException("ingrese un rut valido.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El espacio no puede quedar en blanco, ingrese un nombre.");
        }
        this.nombre = nombre.trim();
    }
    //define la representacion del texto del cliente.
    @Override
    public String toString() {
        return nombre + " ( " + rut + " ) ";
    }
}
