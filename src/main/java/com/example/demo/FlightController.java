package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/flights")
public class FlightController {
    private static final List<Flight> flights = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(3);

    static {
        flights.add(new Flight(1L, "Kyiv", "Warsaw",
                LocalDateTime.of(2026, 12, 20, 10, 30), LocalDateTime.of(2026, 12, 20, 11, 45),
                new BigDecimal("120.50"), "PS101", LocalDate.now()));
        flights.add(new Flight(2L, "Warsaw", "Berlin",
                LocalDateTime.of(2026, 12, 21, 8, 15), LocalDateTime.of(2026, 12, 21, 9, 30),
                new BigDecimal("89.99"), "LO202", LocalDate.now()));
        flights.add(new Flight(3L, "Berlin", "Paris",
                LocalDateTime.of(2026, 12, 22, 14, 0), LocalDateTime.of(2026, 12, 22, 16, 5),
                new BigDecimal("145.00"), "LH303", LocalDate.now()));
    }

    @GetMapping
    public List<Flight> getAll() {
        return flights;
    }

    @GetMapping("/{id}")
    public Flight getById(@PathVariable Long id) {
        return flights.stream()
                .filter(f -> f.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Flight not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Flight create(@RequestBody Flight flight) {
        flight.setId(idGenerator.incrementAndGet());
        flight.setCreationDate(LocalDate.now());
        flights.add(flight);
        return flight;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!flights.removeIf(f -> f.getId().equals(id))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Flight not found");
        }
    }
}