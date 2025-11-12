package com.SmartPark.controller;

import com.SmartPark.dto.CheckInRequest;
import com.SmartPark.dto.CheckOutRequest;
import com.SmartPark.model.ParkingLot;
import com.SmartPark.model.Vehicle;
import com.SmartPark.service.ParkingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ParkingController {
    private final ParkingService service;

    public ParkingController(ParkingService service) {
        this.service = service;
    }

    @PostMapping("/lots")
    public ResponseEntity<?> registerLot(@RequestBody ParkingLot lot) {
        ParkingLot saved = service.registerLot(lot);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/vehicles")
    public ResponseEntity<?> registerVehicle(@RequestBody Vehicle vehicle) {
        Vehicle saved = service.registerVehicle(vehicle);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/parking/checkin")
    public ResponseEntity<?> checkIn(@RequestBody CheckInRequest req) {
        String res = service.checkIn(req.getLicensePlate(), req.getLotId());
        if ("Checked in".equals(res)) return ResponseEntity.ok(res);
        return ResponseEntity.badRequest().body(res);
    }

    @PostMapping("/parking/checkout")
    public ResponseEntity<?> checkOut(@RequestBody CheckOutRequest req) {
        try {
            double cost = service.checkOut(req.getLicensePlate());
            Map<String, Object> response = new HashMap<>();
            response.put("cost", cost);
            return ResponseEntity.ok(response);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @GetMapping("/lots/{lotId}/occupancy")
    public ResponseEntity<?> occupancy(@PathVariable String lotId) {
        int occ = service.getOccupancy(lotId);
        Map<String, Object> response = new HashMap<>();
        response.put("occupied", occ);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/lots/{lotId}/vehicles")
    public ResponseEntity<List<Vehicle>> vehicles(@PathVariable String lotId) {
        return ResponseEntity.ok(service.getVehiclesInLot(lotId));
    }
}
