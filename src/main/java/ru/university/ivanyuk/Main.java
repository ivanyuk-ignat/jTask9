package ru.university.ivanyuk;

import org.postgresql.ds.PGSimpleDataSource;
import ru.university.ivanyuk.controller.CmdController;
import ru.university.ivanyuk.repository.IntersectionRepository;
import ru.university.ivanyuk.repository.IntersectionRepositoryDatabaseImpl;
import ru.university.ivanyuk.service.SimulationService;

import javax.sql.DataSource;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setServerNames(new String[]{"localhost"});
        dataSource.setPortNumbers(new int[]{5432});
        dataSource.setDatabaseName("intersection");
        dataSource.setUser("intersection");
        dataSource.setPassword("intersection");

        initializeDatabase(dataSource);

        IntersectionRepository repository = new IntersectionRepositoryDatabaseImpl(dataSource);
        SimulationService service = new SimulationService(repository);
        CmdController controller = new CmdController(service, new Scanner(System.in, StandardCharsets.UTF_8));
        controller.run();
    }

    private static void initializeDatabase(DataSource dataSource) {
        String sql = """
                CREATE TABLE IF NOT EXISTS intersections (
                    id UUID PRIMARY KEY,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL,
                    ring_lanes INT NOT NULL,
                    step_count INT NOT NULL,
                    seq INT NOT NULL
                );
                CREATE TABLE IF NOT EXISTS roads (
                    id UUID PRIMARY KEY,
                    intersection_id UUID REFERENCES intersections(id) ON DELETE CASCADE,
                    road_index INT NOT NULL,
                    name TEXT NOT NULL,
                    lanes INT NOT NULL,
                    length INT NOT NULL,
                    light_green BOOLEAN,
                    sign_type TEXT
                );
                CREATE TABLE IF NOT EXISTS vehicles (
                    id UUID PRIMARY KEY,
                    intersection_id UUID REFERENCES intersections(id) ON DELETE CASCADE,
                    road_index INT NOT NULL,
                    label TEXT NOT NULL,
                    type TEXT NOT NULL,
                    maneuver TEXT NOT NULL,
                    lane INT NOT NULL,
                    head_pos INT NOT NULL,
                    target_road_index INT NOT NULL
                );
                """;
        try (Connection conn = dataSource.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось инициализировать БД", e);
        }
    }
}