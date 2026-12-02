import modelos.Habitacion;
import modelos.HabitacionPopular;
import modelos.Reserva;
import util.ConexionBD;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HotelManager {
    public static List<Integer> processRoomBookings(List<Reserva> reservas) {
        String sqlInsertar = "INSERT INTO reserva(fecha_inicio, fecha_fin, estado, habitacion_id) VALUES (?, ?, ?, ?)";
        String sqlSeleccionar = "SELECT COUNT(*) FROM habitacion WHERE id = ?";

        List<Integer> lista = new ArrayList<>();
        int contador = 0;
        int contadorFallidosId = 0;
        int contadorFallidosFecha = 0;

        try (Connection c = ConexionBD.getConexion()) {
            c.setAutoCommit(false);
            try (PreparedStatement psInsert = c.prepareStatement(sqlInsertar)) {
                for (Reserva r : reservas) {
                    try (PreparedStatement psSelect = c.prepareStatement(sqlSeleccionar)) {
                        psSelect.setInt(1, r.getId());
                        try (ResultSet rs = psSelect.executeQuery()) {
                            while (rs.next()) {
                                if (rs.getInt(1) != 0) {
                                    if (r.getFecha_inicio().after(Date.valueOf(LocalDate.now()))) {
                                        System.out.println("La fecha de la reserva con id: " + r.getId() + " no es válida");
                                        contadorFallidosFecha++;
                                    } else {
                                        psInsert.setDate(1, (Date) r.getFecha_inicio());
                                        psInsert.setDate(2, (Date) r.getFecha_fin());
                                        psInsert.setString(3, r.getEstado());
                                        psInsert.setInt(4, r.getHabitacion_id());
                                        psInsert.addBatch();
                                        System.out.println(r);
                                        System.out.println("Añadido correctamente.");
                                        contador++;
                                    }
                                } else {
                                    System.out.println("No existe la habitación con id: " + r.getHabitacion_id());
                                    contadorFallidosId++;
                                }
                            }
                        }
                    }
                }
                psInsert.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                System.out.println("Error: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }

        lista.add(contador);
        lista.add(contadorFallidosId);
        lista.add(contadorFallidosFecha);

        return lista;
    }

    public static List<HabitacionPopular> getPopularRooms() {
        List<HabitacionPopular> popular = new ArrayList<>();
        String sql = "SELECT ho.nombre as nombre_hotel, ha.numero as numero_habitacion, COUNT(r.habitacion_id) as cantidad_reservas FROM hotel ho JOIN habitacion ha on ho.id = ha.hotel_id JOIN reserva r on ha.id = r.habitacion_id GROUP BY ho.id, ha.id ORDER BY cantidad_reservas DESC LIMIT 3";

        try (Connection c = ConexionBD.getConexion()) {
            try (PreparedStatement psConsulta = c.prepareStatement(sql)) {
                try (ResultSet rs = psConsulta.executeQuery()) {
                    while(rs.next()) {
                        popular.add(new HabitacionPopular(rs.getString(1), rs.getString(2), rs.getInt(3)));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return popular;
    }
}
