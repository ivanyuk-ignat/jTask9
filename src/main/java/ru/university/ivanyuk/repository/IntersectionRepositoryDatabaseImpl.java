package ru.university.ivanyuk.repository;

import org.springframework.stereotype.Repository;
import ru.university.ivanyuk.model.Intersection;
import ru.university.ivanyuk.model.IntersectionType;
import ru.university.ivanyuk.model.Maneuver;
import ru.university.ivanyuk.model.Road;
import ru.university.ivanyuk.model.SignType;
import ru.university.ivanyuk.model.TrafficLight;
import ru.university.ivanyuk.model.Vehicle;
import ru.university.ivanyuk.model.VehicleType;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class IntersectionRepositoryDatabaseImpl implements IntersectionRepository {
    private final DataSource dataSource;

    public IntersectionRepositoryDatabaseImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Intersection> getAll() {
        List<Intersection> result = new ArrayList<>();
        String sql = "SELECT id FROM intersections";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                getById(rs.getObject("id", UUID.class)).ifPresent(result::add);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении списка перекрёстков", e);
        }
        return result;
    }

    public Optional<Intersection> getById(UUID id) {
        String sql = "SELECT id, name, type, ring_lanes, step_count, seq FROM intersections WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                List<Road> roads = loadRoads(conn, id);
                Intersection intersection = new Intersection(
                        rs.getObject("id", UUID.class),
                        rs.getString("name"),
                        IntersectionType.valueOf(rs.getString("type")),
                        roads,
                        rs.getInt("ring_lanes")
                );
                intersection.setStepCount(rs.getInt("step_count"));
                intersection.setSeq(rs.getInt("seq"));
                loadVehicles(conn, intersection);
                return Optional.of(intersection);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске перекрёстка", e);
        }
    }

    public Intersection create(Intersection intersection) {
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "INSERT INTO intersections (id, name, type, ring_lanes, step_count, seq) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setObject(1, intersection.getId());
                    ps.setString(2, intersection.getName());
                    ps.setString(3, intersection.getType().name());
                    ps.setInt(4, intersection.getRingLanes());
                    ps.setInt(5, intersection.getStepCount());
                    ps.setInt(6, intersection.getSeq());
                    ps.executeUpdate();
                }
                saveRoadsAndVehicles(conn, intersection);
                conn.commit();
                return intersection;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при сохранении перекрёстка", e);
        }
    }

    public Intersection update(Intersection intersection) {
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE intersections SET name = ?, step_count = ?, seq = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, intersection.getName());
                    ps.setInt(2, intersection.getStepCount());
                    ps.setInt(3, intersection.getSeq());
                    ps.setObject(4, intersection.getId());
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return null;
                    }
                }
                deleteChildren(conn, intersection.getId());
                saveRoadsAndVehicles(conn, intersection);
                conn.commit();
                return intersection;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при обновлении перекрёстка", e);
        }
    }

    public boolean delete(UUID id) {
        String sql = "DELETE FROM intersections WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при удалении перекрёстка", e);
        }
    }

    private List<Road> loadRoads(Connection conn, UUID intersectionId) throws SQLException {
        List<Road> roads = new ArrayList<>();
        String sql = "SELECT id, name, lanes, length, light_green, sign_type FROM roads WHERE intersection_id = ? ORDER BY road_index";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, intersectionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Boolean green = rs.getObject("light_green", Boolean.class);
                    String signStr = rs.getString("sign_type");
                    TrafficLight light = green != null ? new TrafficLight(green, 3) : null;
                    SignType sign = signStr != null ? SignType.valueOf(signStr) : null;
                    roads.add(new Road(
                            rs.getObject("id", UUID.class),
                            rs.getString("name"),
                            rs.getInt("lanes"),
                            rs.getInt("length"),
                            light,
                            sign
                    ));
                }
            }
        }
        return roads;
    }

    private void loadVehicles(Connection conn, Intersection intersection) throws SQLException {
        String sql = "SELECT id, road_index, label, type, maneuver, lane, head_pos, target_road_index FROM vehicles WHERE intersection_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, intersection.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vehicle v = new Vehicle(
                            rs.getObject("id", UUID.class),
                            rs.getString("label"),
                            VehicleType.valueOf(rs.getString("type")),
                            Maneuver.valueOf(rs.getString("maneuver")),
                            rs.getInt("lane"),
                            rs.getInt("head_pos")
                    );
                    v.setTargetRoadIndex(rs.getInt("target_road_index"));
                    int roadIndex = rs.getInt("road_index");
                    if (roadIndex < 0) {
                        intersection.getRingVehicles().add(v);
                        intersection.placeOnRing(v);
                    } else {
                        Road road = intersection.getRoads().get(roadIndex);
                        road.getVehicles().add(v);
                        road.place(v);
                    }
                }
            }
        }
    }

    private void saveRoadsAndVehicles(Connection conn, Intersection intersection) throws SQLException {
        String roadSql = "INSERT INTO roads (id, intersection_id, road_index, name, lanes, length, light_green, sign_type) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(roadSql)) {
            for (int i = 0; i < intersection.getRoads().size(); i++) {
                Road road = intersection.getRoads().get(i);
                ps.setObject(1, road.getId());
                ps.setObject(2, intersection.getId());
                ps.setInt(3, i);
                ps.setString(4, road.getName());
                ps.setInt(5, road.getLanes());
                ps.setInt(6, road.getLength());
                if (road.getTrafficLight() != null) {
                    ps.setBoolean(7, road.getTrafficLight().isGreen());
                } else {
                    ps.setNull(7, Types.BOOLEAN);
                }
                ps.setString(8, road.getSignType() != null ? road.getSignType().name() : null);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        String vehicleSql = "INSERT INTO vehicles (id, intersection_id, road_index, label, type, maneuver, lane, head_pos, target_road_index) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(vehicleSql)) {
            for (int i = 0; i < intersection.getRoads().size(); i++) {
                for (Vehicle v : intersection.getRoads().get(i).getVehicles()) {
                    fillVehicleBatch(ps, intersection.getId(), i, v);
                }
            }
            for (Vehicle v : intersection.getRingVehicles()) {
                fillVehicleBatch(ps, intersection.getId(), -1, v);
            }
            ps.executeBatch();
        }
    }

    private void fillVehicleBatch(PreparedStatement ps, UUID intersectionId, int roadIndex, Vehicle v) throws SQLException {
        ps.setObject(1, v.getId());
        ps.setObject(2, intersectionId);
        ps.setInt(3, roadIndex);
        ps.setString(4, v.getLabel());
        ps.setString(5, v.getType().name());
        ps.setString(6, v.getManeuver().name());
        ps.setInt(7, v.getLane());
        ps.setInt(8, v.getHeadPos());
        ps.setInt(9, v.getTargetRoadIndex());
        ps.addBatch();
    }

    private void deleteChildren(Connection conn, UUID intersectionId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM vehicles WHERE intersection_id = ?")) {
            ps.setObject(1, intersectionId);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM roads WHERE intersection_id = ?")) {
            ps.setObject(1, intersectionId);
            ps.executeUpdate();
        }
    }
}