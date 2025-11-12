package com.SmartPark.repository;

import com.SmartPark.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, String> {
    List<Vehicle> findByParkedLotId(String lotId);
}
