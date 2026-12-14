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
        String sql = "SELECT c.id, c.codigo_id, c.tipo, c.condicion, c.precio_base, c.meses_garantia, c.estado, " +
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
                    lista.add(new PS5(id, codigoId, condicion, precioBase, mesesGarantia, estado, cliente, controles, gtaVi));
                } else if ("XBOX".equalsIgnoreCase(tipo)) {
                    boolean gamePass = rs.getInt("incluye_gamepass") == 1;
                    boolean cargador = rs.getInt("incluye_cargador") == 1;
                    lista.add(new XboxSeriesX(id, codigoId, condicion, precioBase, mesesGarantia, estado, cliente, gamePass, cargador));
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





