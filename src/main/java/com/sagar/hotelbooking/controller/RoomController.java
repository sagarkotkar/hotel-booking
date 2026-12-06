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

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService rooms;

    public RoomController(RoomService rooms) { this.rooms = rooms; }

    @GetMapping
    public List<RoomResponse> list() { return rooms.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')") // method-level check (in addition to SecurityConfig)
    public RoomResponse create(@Valid @RequestBody RoomRequest req) { return rooms.create(req); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RoomResponse update(@PathVariable Long id, @Valid @RequestBody RoomUpdateRequest req) {
        return rooms.update(id, req);
    }
}
