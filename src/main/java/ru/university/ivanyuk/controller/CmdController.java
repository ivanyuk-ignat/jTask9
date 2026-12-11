package ru.university.ivanyuk.controller;

import ru.university.ivanyuk.model.Intersection;
import ru.university.ivanyuk.model.IntersectionType;
import ru.university.ivanyuk.model.Maneuver;
import ru.university.ivanyuk.model.SignType;
import ru.university.ivanyuk.model.VehicleType;
import ru.university.ivanyuk.service.SimulationService;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class CmdController {
    private final SimulationService service;
    private final Scanner scanner;

    public CmdController(SimulationService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void run() {
        while (true) {
            System.out.println("Выберите действие:");
            System.out.println("1. Показать все перекрёстки");
            System.out.println("2. Создать перекрёсток");
            System.out.println("3. Настроить знак или светофор");
            System.out.println("4. Добавить автомобиль");
            System.out.println("5. Выполнить шаг моделирования");
            System.out.println("6. Удалить перекрёсток");
            System.out.println("0. Выход");

            String input = scanner.nextLine();
            try {
                switch (input) {
                    case "1":
                        showAll();
                        break;
                    case "2":
                        create();
                        break;
                    case "3":
                        configureRegulation();
                        break;
                    case "4":
                        addVehicle();
                        break;
                    case "5":
                        step();
                        break;
                    case "6":
                        delete();
                        break;
                    case "0":
                        System.out.println("Выход из программы. Пока!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Неверный ввод. Попробуйте еще раз.");
                }
            } catch (Exception e) {
                System.out.println("Возникла непредвиденная ошибка: " + e.getMessage());
            }
        }
    }

    private void showAll() {
        List<Intersection> list = service.getAll();
        if (list.isEmpty()) {
            System.out.println("Список пуст.");
            return;
        }
        for (Intersection item : list) {
            System.out.println(item.getId() + " | " + item.getName() + " | " + item.getType());
        }
    }

    private void create() {
        System.out.println("Введите название:");
        String name = scanner.nextLine();
        System.out.println("Тип (1 - Обычный, 2 - Круговой):");
        IntersectionType type = "2".equals(scanner.nextLine()) ? IntersectionType.ROUNDABOUT : IntersectionType.REGULAR;
        System.out.println("Количество дорог:");
        int roads = Integer.parseInt(scanner.nextLine());
        System.out.println("Количество полос (1-4):");
        int lanes = Integer.parseInt(scanner.nextLine());
        System.out.println("Длина дороги в клетках (от 4):");
        int length = Integer.parseInt(scanner.nextLine());
        System.out.println("Регулирование (1 - Светофор, 2 - Знаки):");
        boolean withLights = !"2".equals(scanner.nextLine());

        Intersection created = service.create(name, type, roads, lanes, length, withLights);
        System.out.println("Создан перекрёсток: " + created.getId());
    }

    private void configureRegulation() {
        UUID id = readId();
        System.out.println("Номер дороги (с 1):");
        int roadIndex = Integer.parseInt(scanner.nextLine()) - 1;
        System.out.println("1 - Светофор, 2 - Знак:");
        if ("1".equals(scanner.nextLine())) {
            System.out.println("1 - Зелёный, 2 - Красный:");
            service.setRoadTrafficLight(id, roadIndex, !"2".equals(scanner.nextLine()));
        } else {
            System.out.println("1 - Главная, 2 - Уступи дорогу, 3 - Стоп:");
            String s = scanner.nextLine();
            SignType sign = "1".equals(s) ? SignType.MAIN_ROAD : ("3".equals(s) ? SignType.STOP : SignType.YIELD);
            service.setRoadSign(id, roadIndex, sign);
        }
        System.out.println("Настройка сохранена.");
    }

    private void addVehicle() {
        UUID id = readId();
        System.out.println("Номер дороги (с 1):");
        int roadIndex = Integer.parseInt(scanner.nextLine()) - 1;
        System.out.println("Номер полосы (с 1):");
        int lane = Integer.parseInt(scanner.nextLine()) - 1;
        System.out.println("Тип (1 - Легковой, 2 - Грузовик, 3 - Автопоезд):");
        String t = scanner.nextLine();
        VehicleType type = "2".equals(t) ? VehicleType.TRUCK : ("3".equals(t) ? VehicleType.ROAD_TRAIN : VehicleType.CAR);
        System.out.println("Манёвр (1 - Прямо, 2 - Перестроение, 3 - Направо, 4 - Налево, 5 - Разворот):");
        Maneuver maneuver = switch (scanner.nextLine()) {
            case "2" -> Maneuver.LANE_CHANGE;
            case "3" -> Maneuver.TURN_RIGHT;
            case "4" -> Maneuver.TURN_LEFT;
            case "5" -> Maneuver.U_TURN;
            default -> Maneuver.STRAIGHT;
        };
        var v = service.addVehicle(id, roadIndex, lane, type, maneuver);
        System.out.println("Добавлен: " + v.getLabel());
    }

    private void step() {
        UUID id = readId();
        List<String> events = service.step(id);
        events.forEach(System.out::println);
        System.out.println(service.renderState(id));
    }

    private void delete() {
        service.delete(readId());
        System.out.println("Удалено.");
    }

    private UUID readId() {
        while (true) {
            System.out.println("Введите ID перекрёстка:");
            try {
                return UUID.fromString(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("Неверно задан идентификатор. Введите заново");
            }
        }
    }
}