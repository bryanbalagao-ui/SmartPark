package com.SmartPark.service;

import com.SmartPark.model.ParkingLot;
import com.SmartPark.model.Vehicle;
import com.SmartPark.repository.ParkingLotRepository;
import com.SmartPark.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ParkingService {
    private final ParkingLotRepository lotRepo;
    private final VehicleRepository vehicleRepo;

    public ParkingService(ParkingLotRepository lotRepo, VehicleRepository vehicleRepo) {
        this.lotRepo = lotRepo;
        this.vehicleRepo = vehicleRepo;
    }

    public ParkingLot registerLot(ParkingLot lot) {
        if (lot.getOccupiedSpaces() < 0) lot.setOccupiedSpaces(0);
        return lotRepo.save(lot);
    }

    public Vehicle registerVehicle(Vehicle vehicle) {
        return vehicleRepo.save(vehicle);
    }

    @Transactional
    public String checkIn(String licensePlate, String lotId) {
        Optional<ParkingLot> lotOpt = lotRepo.findById(lotId);
        if (lotOpt.isEmpty()) return "Lot not found";
        ParkingLot lot = lotOpt.get();
        if (lot.getOccupiedSpaces() >= lot.getCapacity()) return "Lot full";
        Optional<Vehicle> vOpt = vehicleRepo.findById(licensePlate);
        if (vOpt.isEmpty()) return "Vehicle not registered";
        Vehicle v = vOpt.get();
        // ensure vehicle not parked already
        if (v.getParkedLotId() != null) return "Vehicle already parked";
        v.setParkedLotId(lotId);
        v.setCheckInTime(LocalDateTime.now());
        lot.setOccupiedSpaces(lot.getOccupiedSpaces() + 1);
        vehicleRepo.save(v);
        lotRepo.save(lot);
        return "Checked in";
    }

    @Transactional
    public double checkOut(String licensePlate) {
        Vehicle v = vehicleRepo.findById(licensePlate).orElseThrow(() -> new RuntimeException("Vehicle not found"));
        if (v.getParkedLotId() == null) throw new RuntimeException("Vehicle not parked");
        ParkingLot lot = lotRepo.findById(v.getParkedLotId()).orElseThrow(() -> new RuntimeException("Lot not found"));
        LocalDateTime in = v.getCheckInTime();
        LocalDateTime out = LocalDateTime.now();
        long minutes = Math.max(1, Duration.between(in, out).toMinutes());
        double cost = minutes * lot.getCostPerMinute();
        // update
        v.setParkedLotId(null);
        v.setCheckInTime(null);
        vehicleRepo.save(v);
        lot.setOccupiedSpaces(Math.max(0, lot.getOccupiedSpaces() - 1));
        lotRepo.save(lot);
        return cost;
    }

    public int getOccupancy(String lotId) {
        return lotRepo.findById(lotId).map(ParkingLot::getOccupiedSpaces).orElse(0);
    }

    public List<Vehicle> getVehiclesInLot(String lotId) {
        return vehicleRepo.findByParkedLotId(lotId);
    }
}
