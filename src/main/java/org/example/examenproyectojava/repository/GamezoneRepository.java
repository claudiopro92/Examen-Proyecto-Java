package org.example.examenproyectojava.repository;

import org.example.examenproyectojava.dao.ConsolaDaoClass;
import org.example.examenproyectojava.dao.ConsolaDaoClass;
import org.example.examenproyectojava.dao.PersistenciaException;
import org.example.examenproyectojava.model.Consola;

import java.util.List;

public class GamezoneRepository {

    public static final int MAX_CONSOLAS_POR_CLIENTE = 5;
    private final ConsolaDaoClass consolaDao;

    public GamezoneRepository() {
        this.consolaDao = new ConsolaDaoClass();
    }

    public List<Consola> listarConsolas() throws PersistenciaException {
        return consolaDao.obtenerTodas();
    }

    public void registrarConsola(Consola nuevaConsola) throws PersistenciaException {
        String rutCliente = nuevaConsola.getCliente().getRut();

        // R2: Validar en el Repository que el mismo RUT no supere las 5 consolas registradas
        long cantidadActual = contarConsolasPorRut(rutCliente);
        if (cantidadActual >= MAX_CONSOLAS_POR_CLIENTE) {
            throw new PersistenciaException(
                    "Límite alcanzado (R2): El cliente con RUT " + rutCliente +
                            " ya tiene " + MAX_CONSOLAS_POR_CLIENTE + " consolas registradas. No puede registrar una sexta."
            );
        }

        // Si tiene menos de 5, procede a guardar (el DAO se encarga de no duplicar el RUT en CLIENTE)
        consolaDao.insertar(nuevaConsola);
    }

    public void actualizarConsola(Consola consola) throws PersistenciaException {
        consolaDao.actualizar(consola);
    }

    public void eliminarConsola(int id) throws PersistenciaException {
        consolaDao.eliminar(id);
    }

    public long contarConsolasPorRut(String rut) throws PersistenciaException {
        List<Consola> todas = consolaDao.obtenerTodas();
        return todas.stream()
                .filter(c -> c.getCliente() != null && c.getCliente().getRut().equalsIgnoreCase(rut.trim()))
                .count();
    }
    //
}