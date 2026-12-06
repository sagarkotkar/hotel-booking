package com.sagar.hotelbooking.controller;

import com.sagar.hotelbooking.dto.RoomRequest;
import com.sagar.hotelbooking.dto.RoomResponse;
import com.sagar.hotelbooking.dto.RoomUpdateRequest;
import com.sagar.hotelbooking.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Room catalogue endpoints under {@code /api/rooms}.
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><th>Method</th><th>Path</th><th>Access</th></tr>
 *   <tr><td>GET</td><td>/api/rooms</td><td>public</td></tr>
 *   <tr><td>POST</td><td>/api/rooms</td><td>ADMIN</td></tr>
 *   <tr><td>PUT</td><td>/api/rooms/{id}</td><td>ADMIN (optimistic locking)</td></tr>
 * </table>
 */
@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService rooms;

    /** @param rooms service holding the room business rules */
    public RoomController(RoomService rooms) { this.rooms = rooms; }

    /**
     * Lists all rooms. Public, so visitors can browse before logging in.
     *
     * @return every room, including its current {@code version} (needed for updates)
     */
    @GetMapping
    public List<RoomResponse> list() { return rooms.findAll(); }

    /**
     * Creates a new room.
     *
     * @param req room number, type and nightly price (validated)
     * @return the created room, with {@code 201 Created}
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')") // method-level check (in addition to SecurityConfig)
    public RoomResponse create(@Valid @RequestBody RoomRequest req) { return rooms.create(req); }

    /**
     * Updates a room's type and price using optimistic locking: the client must send the
     * {@code version} it last read. If someone else updated the room in the meantime the
     * versions differ and the request fails with {@code 409 Conflict}.
     *
     * @param id  id of the room to update
     * @param req new type/price plus the version the client last saw
     * @return the updated room carrying its new version
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RoomResponse update(@PathVariable Long id, @Valid @RequestBody RoomUpdateRequest req) {
        return rooms.update(id, req);
    }
}
