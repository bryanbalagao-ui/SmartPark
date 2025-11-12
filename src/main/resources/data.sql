

INSERT INTO parking_lot (lot_id, location, capacity, occupied_spaces, cost_per_minute) VALUES ('LOT1','Downtown', 2, 0, 0.5);
INSERT INTO parking_lot (lot_id, location, capacity, occupied_spaces, cost_per_minute) VALUES ('LOT2','Mall', 5, 0, 0.75);

INSERT INTO vehicle (license_plate, type, owner_name, check_in_time, parked_lot_id) VALUES ('ABC123','Car','Alice', NULL, NULL);
INSERT INTO vehicle (license_plate, type, owner_name, check_in_time, parked_lot_id) VALUES ('XYZ999','Motorcycle','Bob', NULL, NULL);
