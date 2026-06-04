package com.hostelhub.hostelhub.repositories;

import com.hostelhub.hostelhub.entities.Room;
import com.hostelhub.hostelhub.enums.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    boolean existsByRoomNumber(String roomNumber);

    boolean existsByRoomNumberAndIdNot(String roomNumber, Long id); // for edit

    List<Room> findByStatusNot(RoomStatus status);

}
//JpaRepository gives: save() findAll() delete() findById() automatically