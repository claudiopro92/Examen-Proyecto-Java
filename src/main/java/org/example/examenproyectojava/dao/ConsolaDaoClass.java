package org.example.examenproyectojava.dao;

import org.example.examenproyectojava.conexionBD.ConexionBD;
import org.example.examenproyectojava.model.Cliente;
import org.example.examenproyectojava.model.Consola;
import org.example.examenproyectojava.model.PS5;
import org.example.examenproyectojava.model.XboxSeriesX;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsolaDaoClass implements ConsolaDAO {

    @Override
    public List<Consola> obtenerTodas() throws PersistenciaException {
        List<Consola> lista = new ArrayList<>();
        String sql = "SELECT DISTINCT c.id, c.codigo_id, c.tipo, c.condicion, c.precio_base, c.meses_garantia, c.estado, " +
                "cl.rut, cl.nombre, " +
                "p.cantidad_controles, p.incluye_gta_vi, " +
                "x.incluye_gamepass, x.incluye_cargador " +
                "FROM consola c " +
                "INNER JOIN cliente cl ON c.rut_cliente = cl.rut " +
                "LEFT JOIN ps5 p ON c.id = p.id_consola " +
                "LEFT JOIN xbox_series_x x ON c.id = x.id_consola " +
                "ORDER BY c.id";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String codigoId = rs.getString("codigo_id");
                String tipo = rs.getString("tipo");
                String condicion = rs.getString("condicion");
                int precioBase = rs.getInt("precio_base");
                int mesesGarantia = rs.getInt("meses_garantia");
                String estado = rs.getString("estado");
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"));

                if ("PS5".equalsIgnoreCase(tipo)) {
                    int controles = rs.getInt("cantidad_controles");
                    boolean gtaVi = rs.getInt("incluye_gta_vi") == 1;
                    PS5 ps5 = new PS5(id, codigoId, condicion, precioBase, mesesGarantia, estado, cliente, controles, gtaVi);
                    ps5.setCliente(cliente);
                    lista.add(ps5);
                } else if (tipo != null && tipo.toUpperCase().startsWith("XBOX")) {
                    boolean gamePass = rs.getInt("incluye_gamepass") == 1;
                    boolean cargador = rs.getInt("incluye_cargador") == 1;
                    XboxSeriesX xbox = new XboxSeriesX(id, codigoId, condicion, precioBase, mesesGarantia, estado, cliente, gamePass, cargador);
                    xbox.setCliente(cliente);
                    lista.add(xbox);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse o leer los registros de Oracle Cloud: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override

    public void insertar(Consola consola) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);



            // 1 paso = Verificar que el código único no exista
            String sqlCheckCodigo = "SELECT COUNT(*) FROM consola WHERE UPPER(codigo_id) = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCheckCodigo)) {
                ps.setString(1, consola.getCodigoId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new PersistenciaException("El código " + consola.getCodigoId() + " ya existe en el sistema.");
                    }
                }
            }

            // 2 Paso Verificar límite de máximo 5 consolas por cliente (R2)
            String sqlCheckCliente = "SELECT COUNT(*) FROM consola WHERE rut_cliente = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCheckCliente)) {
                ps.setString(1, consola.getCliente().getRut());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= 5) {
                        throw new PersistenciaException("El cliente ya alcanzó el límite máximo de 5 consolas registradas.");
                    }
                }
            }

            // 3 Paso Verificar capacidad máxima de 10 PS5 y 10 XBOX no entregadas (R3)
            String tipoDb = (consola instanceof PS5) ? "PS5" : "XBOX";
            if (!Consola.ESTADO_ENTREGADA.equalsIgnoreCase(consola.getEstado())) {
                String sqlCheckCapacidad = "SELECT COUNT(*) FROM consola WHERE tipo = ? AND estado <> ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlCheckCapacidad)) {
                    ps.setString(1, tipoDb);
                    ps.setString(2, Consola.ESTADO_ENTREGADA);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) >= 10) {
                            throw new PersistenciaException("Capacidad máxima alcanzada: ya existen 10 consolas " + consola.getTipoConsola() + " sin entregar.");
                        }
                    }
                }
            }

            // 4 Paso
            String sqlMergeCliente = "MERGE INTO cliente c USING (SELECT ? AS rut, ? AS nombre FROM dual) src " +
                    "ON (c.rut = src.rut) " +
                    "WHEN MATCHED THEN UPDATE SET c.nombre = src.nombre " +
                    "WHEN NOT MATCHED THEN INSERT (rut, nombre) VALUES (src.rut, src.nombre)";
            try (PreparedStatement ps = conn.prepareStatement(sqlMergeCliente)) {
                ps.setString(1, consola.getCliente().getRut());
                ps.setString(2, consola.getCliente().getNombre());
                ps.executeUpdate();
            }

            // 5 Paso Insertar  en tabla padre Consola recuperando ID autogenerado de Oracle
            String sqlInsertConsola = "INSERT INTO consola (codigo_id, tipo, condicion, precio_base, meses_garantia, estado, rut_cliente) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
            int idGenerado = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlInsertConsola, new String[]{"ID"})) {
                ps.setString(1, consola.getCodigoId());
                ps.setString(2, tipoDb);
                ps.setString(3, consola.getCondicion());
                ps.setInt(4, consola.getPrecioBase());
                ps.setInt(5, consola.getMesesGarantia());
                ps.setString(6, consola.getEstado());
                ps.setString(7, consola.getCliente().getRut());
                ps.executeUpdate();

                try (ResultSet rsKeys = ps.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        idGenerado = rsKeys.getInt(1);
                        consola.setId(idGenerado);
                    }
                }
            }

            // 6 Paso Insertar en tabla hija correspondiente
            if (consola instanceof PS5 p) {
                String sqlPs5 = "INSERT INTO ps5 (id_consola, cantidad_controles, incluye_gta_vi) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlPs5)) {
                    ps.setInt(1, idGenerado);
                    ps.setInt(2, p.getCantidadControles());
                    ps.setInt(3, p.isIncluyeGtaVI() ? 1 : 0);
                    ps.executeUpdate();
                }
            } else if (consola instanceof XboxSeriesX x) {
                String sqlXbox = "INSERT INTO xbox_series_x (id_consola, incluye_gamepass, incluye_cargador) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlXbox)) {
                    ps.setInt(1, idGenerado);
                    ps.setInt(2, x.isIncluyeGamePass() ? 1 : 0);
                    ps.setInt(3, x.isIncluyeCargadorBaterias() ? 1 : 0);
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch (PersistenciaException e) {
            hacerRollback(conn);
            throw e;
        } catch (SQLException e) {
            hacerRollback(conn);
            throw new PersistenciaException("Error al registrar la consola en la base de datos: " + e.getMessage(), e);
        } finally {
            cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(Consola consola) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);


            String estadoActual = null;
            String sqlEstado = "SELECT estado FROM consola WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlEstado)) {
                ps.setInt(1, consola.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        estadoActual = rs.getString("estado");
                    } else {
                        throw new PersistenciaException("No se encontró la consola seleccionada en la base de datos.");
                    }
                }
            }

            validarOrdenEstado(estadoActual, consola.getEstado());


            String sqlUpdCliente = "UPDATE cliente SET nombre = ? WHERE rut = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdCliente)) {
                ps.setString(1, consola.getCliente().getNombre());
                ps.setString(2, consola.getCliente().getRut());
                ps.executeUpdate();
            }


            String sqlUpdConsola = "UPDATE consola SET condicion = ?, precio_base = ?, meses_garantia = ?, estado = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdConsola)) {
                ps.setString(1, consola.getCondicion());
                ps.setInt(2, consola.getPrecioBase());
                ps.setInt(3, consola.getMesesGarantia());
                ps.setString(4, consola.getEstado());
                ps.setInt(5, consola.getId());
                ps.executeUpdate();
            }


            if (consola instanceof PS5 p) {
                String sqlUpdPs5 = "UPDATE ps5 SET cantidad_controles = ?, incluye_gta_vi = ? WHERE id_consola = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdPs5)) {
                    ps.setInt(1, p.getCantidadControles());
                    ps.setInt(2, p.isIncluyeGtaVI() ? 1 : 0);
                    ps.setInt(3, p.getId());
                    ps.executeUpdate();
                }
            } else if (consola instanceof XboxSeriesX x) {
                String sqlUpdXbox = "UPDATE xbox_series_x SET incluye_gamepass = ?, incluye_cargador = ? WHERE id_consola = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdXbox)) {
                    ps.setInt(1, x.isIncluyeGamePass() ? 1 : 0);
                    ps.setInt(2, x.isIncluyeCargadorBaterias() ? 1 : 0);
                    ps.setInt(3, x.getId());
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch (PersistenciaException e) {
            hacerRollback(conn);
            throw e;
        } catch (SQLException e) {
            hacerRollback(conn);
            throw new PersistenciaException("Error al actualizar la consola: " + e.getMessage(), e);
        } finally {
            cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sqlDelPs5 = "DELETE FROM ps5 WHERE id_consola = ?";
        String sqlDelXbox = "DELETE FROM xbox_series_x WHERE id_consola = ?";
        String sqlDelConsola = "DELETE FROM consola WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlDelPs5);
                 PreparedStatement ps2 = conn.prepareStatement(sqlDelXbox);
                 PreparedStatement ps3 = conn.prepareStatement(sqlDelConsola)) {

                ps1.setInt(1, id);
                ps1.executeUpdate();

                ps2.setInt(1, id);
                ps2.executeUpdate();

                ps3.setInt(1, id);
                int filas = ps3.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    throw new PersistenciaException("No se encontró la consola en la base de datos para eliminar.");
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la consola en Oracle Cloud: " + e.getMessage(), e);
        }
    }

    private void validarOrdenEstado(String actual, String nuevo) throws PersistenciaException {
        int nivelActual = obtenerNivelEstado(actual);
        int nivelNuevo = obtenerNivelEstado(nuevo);
        if (nivelNuevo < nivelActual) {
            throw new PersistenciaException("No se puede retroceder el estado de '" + actual + "' a '" + nuevo + "'.");
        }
    }

    private int obtenerNivelEstado(String estado) {
        if (Consola.ESTADO_RESERVADA.equalsIgnoreCase(estado)) return 1;
        if (Consola.ESTADO_PAGADA.equalsIgnoreCase(estado)) return 2;
        if (Consola.ESTADO_ENTREGADA.equalsIgnoreCase(estado)) return 3;
        return 0;
    }

    private void hacerRollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }


}














