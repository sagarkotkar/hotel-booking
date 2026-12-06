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

/** Room catalogue business logic: listing, creating and updating rooms. */
@Service
public class RoomService {

    private final RoomRepository rooms;

    /** @param rooms room repository */
    public RoomService(RoomRepository rooms) { this.rooms = rooms; }

    /** @return every room */
    @Transactional(readOnly = true)
    public List<RoomResponse> findAll() {
        return rooms.findAll().stream().map(RoomResponse::from).toList();
    }

    /**
     * Creates a room. A duplicate room number violates the unique constraint on
     * {@code rooms.room_number} and fails at the database level.
     *
     * @param req validated room data
     * @return the saved room, including its generated id and initial version
     */
    @Transactional
    public RoomResponse create(RoomRequest req) {
        return RoomResponse.from(rooms.save(new Room(req.roomNumber(), req.type(), req.pricePerNight())));
    }

    /**
     * OPTIMISTIC LOCKING in action.
     * 1. Compare the version the client read with the current DB version (fail fast).
     * 2. Even if two requests pass step 1 at the same moment, Hibernate's
     *    "UPDATE ... WHERE id=? AND version=?" guarantees only one wins.
     *
     * @param id  room to update
     * @param req new values plus the version the client last read
     * @return the updated room with its incremented version
     * @throws NotFoundException                       if the room does not exist (404)
     * @throws ObjectOptimisticLockingFailureException if the room changed since the client read it (409)
     */
    @Transactional
    public RoomResponse update(Long id, RoomUpdateRequest req) {
        Room room = rooms.findById(id).orElseThrow(() -> new NotFoundException("Room not found: " + id));
        // Step 1: the client's copy is stale -> reject before changing anything.
        if (!room.getVersion().equals(req.version())) {
            throw new ObjectOptimisticLockingFailureException(Room.class, id);
        }
        room.setType(req.type());
        room.setPricePerNight(req.pricePerNight());
        rooms.flush(); // send the UPDATE now so the new version is returned
        return RoomResponse.from(room);
    }
}
