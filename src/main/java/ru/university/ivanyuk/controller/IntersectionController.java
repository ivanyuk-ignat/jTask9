package ru.university.ivanyuk.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.ivanyuk.api.AddVehicleRequest;
import ru.university.ivanyuk.api.CreateIntersectionRequest;
import ru.university.ivanyuk.api.SetSignRequest;
import ru.university.ivanyuk.api.SetTrafficLightRequest;
import ru.university.ivanyuk.api.StepResponse;
import ru.university.ivanyuk.exception.BusinessException;
import ru.university.ivanyuk.model.Intersection;
import ru.university.ivanyuk.model.Vehicle;
import ru.university.ivanyuk.service.SimulationService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/intersection")
public class IntersectionController {
    private final SimulationService simulationService;

    public IntersectionController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @GetMapping("/all")
    public List<Intersection> getAll() {
        return simulationService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(simulationService.getById(id));
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/state")
    public ResponseEntity<String> renderState(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(simulationService.renderState(id));
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateIntersectionRequest request) {
        try {
            Intersection created = simulationService.create(
                    request.getName(),
                    request.getType(),
                    request.getRoadCount(),
                    request.getLanes(),
                    request.getLength(),
                    request.isWithLights()
            );
            return ResponseEntity.ok(created);
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/light")
    public ResponseEntity<?> setTrafficLight(@PathVariable UUID id, @RequestBody SetTrafficLightRequest request) {
        try {
            simulationService.setRoadTrafficLight(id, request.getRoadIndex(), request.isGreen());
            return ResponseEntity.ok().build();
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/sign")
    public ResponseEntity<?> setSign(@PathVariable UUID id, @RequestBody SetSignRequest request) {
        try {
            simulationService.setRoadSign(id, request.getRoadIndex(), request.getSignType());
            return ResponseEntity.ok().build();
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/vehicle")
    public ResponseEntity<?> addVehicle(@PathVariable UUID id, @RequestBody AddVehicleRequest request) {
        try {
            Vehicle vehicle = simulationService.addVehicle(
                    id,
                    request.getRoadIndex(),
                    request.getLane(),
                    request.getType(),
                    request.getManeuver()
            );
            return ResponseEntity.ok(vehicle);
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/step")
    public ResponseEntity<?> step(@PathVariable UUID id) {
        try {
            List<String> events = simulationService.step(id);
            String state = simulationService.renderState(id);
            return ResponseEntity.ok(new StepResponse(events, state));
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        try {
            simulationService.delete(id);
            return ResponseEntity.ok().build();
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}