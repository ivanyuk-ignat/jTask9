package ru.university.ivanyuk;

import ru.university.ivanyuk.controller.CmdController;
import ru.university.ivanyuk.repository.IntersectionRepository;
import ru.university.ivanyuk.repository.IntersectionRepositoryInMemoryImpl;
import ru.university.ivanyuk.service.SimulationService;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        IntersectionRepository repository = new IntersectionRepositoryInMemoryImpl();
        SimulationService service = new SimulationService(repository);
        CmdController controller = new CmdController(service, new Scanner(System.in, StandardCharsets.UTF_8));
        controller.run();
    }
}