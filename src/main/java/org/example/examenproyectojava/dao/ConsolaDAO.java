package org.example.examenproyectojava.dao;

import org.example.examenproyectojava.model.Consola;

import java.util.List;

//}
// 1- MODIFICACION REESCRIBIENDO METODOS CON SUS PARAMETROS CLAROS

public interface ConsolaDAO {
    List<Consola> obtenerTodas() throws PersistenciaException;

    void insertar(Consola consola) throws PersistenciaException;

    void actualizar(Consola consola) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;


}
