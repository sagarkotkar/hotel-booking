package com.sagar.hotelbooking.service;

import com.sagar.hotelbooking.dto.RoomRequest;
import com.sagar.hotelbooking.dto.RoomResponse;
import com.sagar.hotelbooking.dto.RoomUpdateRequest;
import com.sagar.hotelbooking.entity.Room;
import com.sagar.hotelbooking.exception.NotFoundException;
import com.sagar.hotelbooking.repository.RoomRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RoomService {

    private final RoomRepository rooms;

    public RoomService(RoomRepository rooms) { this.rooms = rooms; }

    @Transactional(readOnly = true)
    public List<RoomResponse> findAll() {
        return rooms.findAll().stream().map(RoomResponse::from).toList();
    }

    @Transactional
    public RoomResponse create(RoomRequest req) {
        return RoomResponse.from(rooms.save(new Room(req.roomNumber(), req.type(), req.pricePerNight())));
    }

    /**
     * OPTIMISTIC LOCKING in action.
     * 1. Compare the version the client read with the current DB version (fail fast).
     * 2. Even if two requests pass step 1 at the same moment, Hibernate's
     *    "UPDATE ... WHERE id=? AND version=?" guarantees only one wins.
     */
    @Transactional
    public RoomResponse update(Long id, RoomUpdateRequest req) {
        Room room = rooms.findById(id).orElseThrow(() -> new NotFoundException("Room not found: " + id));
        if (!room.getVersion().equals(req.version())) {
            throw new ObjectOptimisticLockingFailureException(Room.class, id);
        }
        room.setType(req.type());
        room.setPricePerNight(req.pricePerNight());
        rooms.flush(); // send the UPDATE now so the new version is returned
        return RoomResponse.from(room);
    }
}
