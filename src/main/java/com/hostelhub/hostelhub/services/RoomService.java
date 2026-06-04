package com.hostelhub.hostelhub.services;

import com.hostelhub.hostelhub.entities.Room;
import com.hostelhub.hostelhub.repositories.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {
    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    //Save Room
    public void saveRoom(Room room) {
        roomRepository.save(room);
    }

    public void updateRoom(Room room) {
        roomRepository.save(room);
    }

    //Get All Rooms
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    //Get Room by ID
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found with id: " + id));
    }

    //Delete Rooms by ID
    public String deleteRoom(Long id) {

        if (!roomRepository.existsById(id)) {
            return "Room not found";
        }

        roomRepository.deleteById(id);
        return "Room deleted successfully";
    }
}