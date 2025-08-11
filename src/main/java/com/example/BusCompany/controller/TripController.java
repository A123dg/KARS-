package com.example.BusCompany.controller;

import com.example.BusCompany.dto.request.TripSearchRequest;
import com.example.BusCompany.dto.response.TripResponse;
import com.example.BusCompany.repository.TripRepository;
import com.example.BusCompany.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trips")
public class TripController {
    private final TripRepository tripRepository;
    private final TripService tripService;
    @GetMapping("/popular")
    @ResponseBody
    public List<TripResponse> getPopularTrips(){
        return tripService.getPopularTrips();
    }

    @PostMapping("/search")
    public List<TripResponse> searchTrips(@RequestBody TripSearchRequest request)
    {
        return tripService.searchTrips(request);
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<TripResponse> getTripById(@PathVariable String tripId) {
        TripResponse trip = tripService.getTripResponseById(tripId);
        if (trip == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(trip);
    }


}
