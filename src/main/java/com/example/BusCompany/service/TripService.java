package com.example.BusCompany.service;

import com.example.BusCompany.dto.request.TripSearchRequest;
import com.example.BusCompany.dto.response.TripResponse;
import com.example.BusCompany.entity.Driver;
import com.example.BusCompany.entity.Trip;
import com.example.BusCompany.mapper.TripMapper;
import com.example.BusCompany.repository.DriverRepository;
import com.example.BusCompany.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TripService {
    
    private final TripRepository tripRepository;
    private final DriverRepository driverRepository;
    private final TripMapper tripMapper;
    public Trip createTrip(Trip trip)
    {
        log.info("Create new trip from {} to {}", trip.getDepartureLocation(), trip.getArrivalLocation());
        validateTripData(trip);
        Driver driver = driverRepository.findFirstByDriverStatus(Driver.DriverStatus.READY).orElseThrow(() -> new RuntimeException("No available drivers with READY status"));
        trip.setDriver(driver);
        trip.setDriverStatus(Trip.DriverStatus.READY);
       trip.setDate(trip.getDepartureTime().toLocalDate());
        trip.setTripStatus(Trip.TripStatus.SCHEDULED);
        Trip savedTrip= tripRepository.save(trip);
        log.info("Trip has been created successfully with ID: {}", savedTrip.getTripId());
        return savedTrip;

    }
    @Transactional
    public Trip getTripById(String tripId)
    {
        log.info("Get trip with Id:{}",tripId);
        return tripRepository.findByTripId(tripId).orElseThrow(()-> new RuntimeException("Trip is not found with Id:"+ tripId));
    }
    //Update trip
    @Transactional
    public Trip updateTrip(String tripId, Trip tripDetails)
    {
        log.info("Update trip with ID:{}", tripId);
        Trip existingTrip = getTripById(tripId);
        if(tripDetails.getDepartureLocation() != null)
        {
            existingTrip.setDepartureLocation(tripDetails.getDepartureLocation());
        }
        if(tripDetails.getArrivalLocation() != null)
        {
            existingTrip.setArrivalLocation(tripDetails.getArrivalLocation());
        }
        if(tripDetails.getDepartureTime() != null)
        {
            existingTrip.setDepartureTime(tripDetails.getDepartureTime());
            existingTrip.setDate(tripDetails.getDepartureTime().toLocalDate());
        }
        if(tripDetails.getArrivalTime()!= null)
        {
            existingTrip.setArrivalTime(tripDetails.getArrivalTime());
        }
        if(tripDetails.getDriver() != null || tripDetails.getDriverStatus() == Trip.DriverStatus.READY)
        {
            existingTrip.setDriver(tripDetails.getDriver());

        }
        Trip updatedTrip = tripRepository.save(existingTrip);
        log.info("Trip has been updated successfully with ID: {}", updatedTrip.getTripId());
        return updatedTrip;
    }
    @Transactional
    public List<Trip> getTripsByDate(LocalDate date) {
        log.info("Finding trips on date: {}", date);
        return tripRepository.findByDate(date);
    }

    //Get all trip
    @Transactional
    public List<Trip> getAllTrips()
    {
        log.info("Get all trips");
        return tripRepository.findAll();
    }
    @Transactional
    public List<Trip> getTripByTripStatus(String tripStatus)
    {
        log.info("Get trip with status: {}", tripStatus);
        return tripRepository.findByTripStatus(tripStatus);
    }
    public void deleteTrip(String tripId)
    {
        log.info("Delete trip with ID: {}", tripId);
        Trip trip = getTripById(tripId);
        if(trip.getTripStatus() != Trip.TripStatus.SCHEDULED)
        {
            throw new RuntimeException("Cannot delete trip are driving");
        }
        tripRepository.delete(trip);
        log.info("Trip has been deleted successfully with ID: {}", trip.getTripId());
    }
    @Transactional
    public List<Trip> findTripWithEnoughSeat(Integer seatNumber, LocalDate departureTime)
    {
        log.info("Finding trip with at least {} seats available on {}", seatNumber, departureTime);
        return tripRepository.findByAvailableSeatsGreaterThanAndDepartureTime(seatNumber,departureTime);
    }
    //validate trip data
    private void validateTripData(Trip trip)
    {
        if(trip.getDepartureTime() == null || trip.getArrivalTime() == null)
        {
            throw new RuntimeException("Departure time and arrival time cannot be null");
        }
        if(trip.getDepartureTime().isAfter(trip.getArrivalTime()))
        {
            throw new RuntimeException("Departure time must be before arrival time");
        }
        if(trip.getPrice().compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new RuntimeException("Price must be greater 0");
        }
        if(trip.getDepartureLocation()== null || trip.getDepartureLocation().trim().isEmpty())
        {
            throw new RuntimeException("Department Location cannot be null");
        }
        if(trip.getArrivalLocation() == null || trip.getArrivalLocation().trim().isEmpty())
        {
            throw new RuntimeException("Arrival Location cannot be null");
        }
    }

    public boolean existsTripOnDateWithSameRoute(LocalDate date, String departure, String arrival) {
        return tripRepository.existsByDateAndDepartureLocationAndArrivalLocation(date, departure, arrival);
    }
    public List<TripResponse> getPopularTrips(){
        log.info("Get popular trips");
        Pageable top5 = PageRequest.of(0, 5);
        List<Trip> popularTrips = tripRepository.findTopTripsByBookingCount(top5);
        return popularTrips.stream()
                .map(tripMapper::toTripResponse)
                .toList();
    }
    public List<TripResponse> searchTrips(TripSearchRequest request) {
        LocalDateTime departureDateTime = request.getDepartureDate().atTime(request.getDepartureTime());

        List<Trip> trips = tripRepository.findBySearchConditions(
                request.getPickupLocation(),
                request.getArrivalLocation(),
                request.getSeat(),
                departureDateTime
        );

        return trips.stream().map(trip -> {
            TripResponse res = new TripResponse();
            res.setTripId(trip.getTripId());
            res.setDepartureLocation(trip.getDepartureLocation());
            res.setArrivalLocation(trip.getArrivalLocation());
            res.setDepartureTime(trip.getDepartureTime().toLocalDate());
            res.setArrivalTime(trip.getArrivalTime().toLocalDate());
            res.setPrice(trip.getPrice());
            res.setAvailableSeats(trip.getAvailableSeats());
            res.setSeat(trip.getVehicle().getSeat());
            res.setDriverName(trip.getDriver().getUser().getName());
            res.setDriverStatus(trip.getDriverStatus().name());
            res.setTripStatus(trip.getTripStatus().name());
            return res;
        }).collect(Collectors.toList());
    }

    public TripResponse getTripResponseById(String tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));

        TripResponse res = new TripResponse();
        res.setTripId(trip.getTripId());
        res.setDepartureLocation(trip.getDepartureLocation());
        res.setArrivalLocation(trip.getArrivalLocation());
        res.setDepartureTime(trip.getDepartureTime().toLocalDate());
        res.setArrivalTime(trip.getArrivalTime().toLocalDate());
        res.setPrice(trip.getPrice());
        res.setAvailableSeats(trip.getAvailableSeats());
        res.setSeat(trip.getVehicle().getSeat());
        res.setDriverName(trip.getDriver().getUser().getName());
        res.setDriverStatus(trip.getDriverStatus().name());
        res.setTripStatus(trip.getTripStatus().name());

        return res;
    }

}