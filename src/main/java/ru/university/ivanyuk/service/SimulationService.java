package ru.university.ivanyuk.service;

import org.springframework.stereotype.Service;
import ru.university.ivanyuk.exception.IntersectionNotFoundException;
import ru.university.ivanyuk.exception.InvalidDataException;
import ru.university.ivanyuk.model.Intersection;
import ru.university.ivanyuk.model.IntersectionType;
import ru.university.ivanyuk.model.Maneuver;
import ru.university.ivanyuk.model.Road;
import ru.university.ivanyuk.model.SignType;
import ru.university.ivanyuk.model.TrafficLight;
import ru.university.ivanyuk.model.Vehicle;
import ru.university.ivanyuk.model.VehicleType;
import ru.university.ivanyuk.repository.IntersectionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SimulationService {
    private final IntersectionRepository repository;

    public SimulationService(IntersectionRepository repository) {
        this.repository = repository;
    }

    public Intersection create(String name, IntersectionType type, int roadCount, int lanes, int length, boolean withLights) {
        if (name == null || name.isBlank()) {
            throw new InvalidDataException("Название не может быть пустым");
        }
        if (roadCount < type.getMinRoads() || roadCount > type.getMaxRoads()) {
            throw new InvalidDataException("Недопустимое количество дорог: " + roadCount);
        }
        if (lanes < 1 || lanes > 4 || length < 4) {
            throw new InvalidDataException("Полос должно быть 1-4, длина дороги от 4 клеток");
        }

        List<Road> roads = new ArrayList<>();
        for (int i = 0; i < roadCount; i++) {
            TrafficLight light = withLights ? new TrafficLight(i % 2 == 0, 3) : null;
            SignType sign = withLights ? null : (i % 2 == 0 ? SignType.MAIN_ROAD : SignType.YIELD);
            roads.add(new Road(UUID.randomUUID(), "Дорога " + (i + 1), lanes, length, light, sign));
        }

        Intersection intersection = new Intersection(UUID.randomUUID(), name.trim(), type, roads, lanes);
        return repository.create(intersection);
    }

    public List<Intersection> getAll() {
        return repository.getAll();
    }

    public Intersection getById(UUID id) {
        return repository.getById(id)
                .orElseThrow(() -> new IntersectionNotFoundException("Перекрёсток не найден: " + id));
    }

    public void delete(UUID id) {
        if (!repository.delete(id)) {
            throw new IntersectionNotFoundException("Перекрёсток не найден: " + id);
        }
    }

    public void setRoadTrafficLight(UUID id, int roadIndex, boolean green) {
        Intersection intersection = getById(id);
        Road road = getRoad(intersection, roadIndex);
        road.setTrafficLight(new TrafficLight(green, 3));
        road.setSignType(null);
        repository.update(intersection);
    }

    public void setRoadSign(UUID id, int roadIndex, SignType signType) {
        Intersection intersection = getById(id);
        Road road = getRoad(intersection, roadIndex);
        road.setSignType(signType);
        road.setTrafficLight(null);
        repository.update(intersection);
    }

    public Vehicle addVehicle(UUID id, int roadIndex, int lane, VehicleType type, Maneuver maneuver) {
        Intersection intersection = getById(id);
        Road road = getRoad(intersection, roadIndex);
        int headPos = type.getLength() - 1;

        if (!road.isRangeFree(lane, headPos, type.getLength(), null)) {
            throw new InvalidDataException("Невозможно разместить автомобиль на выбранной полосе");
        }

        Vehicle v = new Vehicle(UUID.randomUUID(), type.getCode() + intersection.nextVehicleSeq(), type, maneuver, lane, headPos);
        road.getVehicles().add(v);
        road.place(v);
        repository.update(intersection);
        return v;
    }

    public List<String> step(UUID id) {
        Intersection intersection = getById(id);
        intersection.nextStep();
        List<String> log = new ArrayList<>();

        for (Road road : intersection.getRoads()) {
            if (road.getTrafficLight() != null) {
                road.getTrafficLight().tick();
            }
        }

        if (intersection.getType() == IntersectionType.ROUNDABOUT) {
            moveRing(intersection, log);
        }

        for (int i = 0; i < intersection.getRoads().size(); i++) {
            moveRoad(intersection, i, log);
        }

        repository.update(intersection);
        return log;
    }

    private void moveRing(Intersection intersection, List<String> log) {
        for (Vehicle v : new ArrayList<>(intersection.getRingVehicles())) {
            int exitPos = v.getTargetRoadIndex() * 4;
            if (v.getHeadPos() == exitPos) {
                intersection.clearRing(v);
                intersection.getRingVehicles().remove(v);
                log.add(v.getLabel() + " съехал с кольца на Дорогу " + (v.getTargetRoadIndex() + 1));
                continue;
            }
            int nextPos = Math.floorMod(v.getHeadPos() + 1, intersection.getRingLength());
            if (intersection.isRingFree(v.getLane(), nextPos, v.getType().getLength(), v)) {
                intersection.clearRing(v);
                v.setHeadPos(nextPos);
                intersection.placeOnRing(v);
                log.add(v.getLabel() + " едет по кольцу (клетка " + (nextPos + 1) + ")");
            }
        }
    }

    private void moveRoad(Intersection intersection, int roadIndex, List<String> log) {
        Road road = intersection.getRoads().get(roadIndex);
        List<Vehicle> list = new ArrayList<>(road.getVehicles());
        list.sort((a, b) -> Integer.compare(b.getHeadPos(), a.getHeadPos()));

        for (Vehicle v : list) {
            if (v.getManeuver() == Maneuver.LANE_CHANGE && tryChangeLane(road, v)) {
                v.setManeuver(Maneuver.STRAIGHT);
                log.add(v.getLabel() + " перестроился на полосу " + (v.getLane() + 1));
                continue;
            }
            if (v.getHeadPos() < road.getLength() - 1) {
                int nextPos = v.getHeadPos() + 1;
                if (road.isRangeFree(v.getLane(), nextPos, v.getType().getLength(), v)) {
                    road.clear(v);
                    v.setHeadPos(nextPos);
                    road.place(v);
                    log.add(v.getLabel() + " -> " + road.getName() + ", кл. " + (nextPos + 1));
                } else if (tryChangeLane(road, v)) {
                    log.add(v.getLabel() + " перестроился на полосу " + (v.getLane() + 1));
                }
            } else {
                crossIntersection(intersection, road, roadIndex, v, log);
            }
        }
    }

    private void crossIntersection(Intersection intersection, Road road, int roadIndex, Vehicle v, List<String> log) {
        if (!canCross(intersection, road, roadIndex)) {
            log.add(v.getLabel() + " ждёт перед перекрёстком (" + road.getName() + ")");
            return;
        }
        int total = intersection.getRoads().size();
        int target = switch (v.getManeuver()) {
            case U_TURN -> roadIndex;
            case TURN_RIGHT -> (roadIndex + 1) % total;
            case TURN_LEFT -> (roadIndex + total - 1) % total;
            case STRAIGHT, LANE_CHANGE -> (roadIndex + total / 2) % total;
        };

        if (intersection.getType() == IntersectionType.ROUNDABOUT) {
            int entryPos = roadIndex * 4;
            int lane = Math.min(v.getLane(), intersection.getRingLanes() - 1);
            if (intersection.isRingFree(lane, entryPos, v.getType().getLength(), null)) {
                road.clear(v);
                road.getVehicles().remove(v);
                v.setLane(lane);
                v.setHeadPos(entryPos);
                v.setTargetRoadIndex(target);
                intersection.getRingVehicles().add(v);
                intersection.placeOnRing(v);
                log.add(v.getLabel() + " въехал на кольцо с " + road.getName());
            }
        } else {
            road.clear(v);
            road.getVehicles().remove(v);
            log.add(v.getLabel() + " проехал перекрёсток (" + v.getManeuver() + ") на Дорогу " + (target + 1));
        }
    }

    private boolean canCross(Intersection intersection, Road road, int roadIndex) {
        if (road.getTrafficLight() != null) {
            return road.getTrafficLight().isGreen();
        }
        if (road.getSignType() == SignType.MAIN_ROAD) {
            return true;
        }
        if (intersection.getType() == IntersectionType.ROUNDABOUT) {
            int entryPos = roadIndex * 4;
            for (int l = 0; l < intersection.getRingLanes(); l++) {
                if (intersection.getRingCells()[l][entryPos] != null) return false;
            }
            return true;
        }
        for (int i = 0; i < intersection.getRoads().size(); i++) {
            Road other = intersection.getRoads().get(i);
            if (i != roadIndex && other.getSignType() == SignType.MAIN_ROAD) {
                for (int l = 0; l < other.getLanes(); l++) {
                    if (other.getCells()[l][other.getLength() - 1] != null) return false;
                }
            }
        }
        return true;
    }

    private boolean tryChangeLane(Road road, Vehicle v) {
        int[] targets = {v.getLane() - 1, v.getLane() + 1};
        for (int lane : targets) {
            if (road.isRangeFree(lane, v.getHeadPos(), v.getType().getLength(), v)) {
                road.clear(v);
                v.setLane(lane);
                road.place(v);
                return true;
            }
        }
        return false;
    }

    private Road getRoad(Intersection intersection, int roadIndex) {
        if (roadIndex < 0 || roadIndex >= intersection.getRoads().size()) {
            throw new InvalidDataException("Некорректный номер дороги");
        }
        return intersection.getRoads().get(roadIndex);
    }

    public String renderState(UUID id) {
        Intersection intersection = getById(id);
        StringBuilder sb = new StringBuilder();
        sb.append(intersection.getName()).append(" (шаг ").append(intersection.getStepCount()).append(")\n");
        for (Road road : intersection.getRoads()) {
            String reg = road.getTrafficLight() != null
                    ? (road.getTrafficLight().isGreen() ? "Светофор: ЗЕЛ" : "Светофор: КРАСН")
                    : "Знак: " + road.getSignType();
            sb.append(road.getName()).append(" [").append(reg).append("]\n");
            for (int l = 0; l < road.getLanes(); l++) {
                sb.append("  П").append(l + 1).append(": ");
                for (int p = 0; p < road.getLength(); p++) {
                    Vehicle v = road.getCells()[l][p];
                    sb.append(v == null ? "[ . ]" : String.format("[%3s]", v.getLabel()));
                }
                sb.append("\n");
            }
        }
        if (intersection.getType() == IntersectionType.ROUNDABOUT) {
            sb.append("Кольцо:\n");
            for (int l = 0; l < intersection.getRingLanes(); l++) {
                sb.append("  П").append(l + 1).append(": ");
                for (int p = 0; p < intersection.getRingLength(); p++) {
                    Vehicle v = intersection.getRingCells()[l][p];
                    sb.append(v == null ? "[ . ]" : String.format("[%3s]", v.getLabel()));
                }
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}