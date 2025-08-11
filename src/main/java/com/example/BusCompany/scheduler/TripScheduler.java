package com.example.BusCompany.scheduler;

import com.example.BusCompany.entity.Trip;
import com.example.BusCompany.service.TripService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TripScheduler {
    private final TripService tripService;

    @Scheduled(cron = "0 0 0 * * *")
    public void autoDuplicateSchedule() {
        log.info("Running scheduler trip creation for {}", LocalDate.now().plusDays(1));
        LocalDate  today= LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        List<Trip> todayTrips = tripService.getTripsByDate(today);
        for(Trip trip : todayTrips)
        {
            if(!tripService.existsTripOnDateWithSameRoute(tomorrow, trip.getDepartureLocation(),trip.getArrivalLocation()))
            {
                Trip newTrip = new Trip();
                newTrip.setDepartureTime(trip.getDepartureTime().plusDays(1));
                newTrip.setDepartureLocation(trip.getDepartureLocation());
                newTrip.setArrivalLocation(trip.getArrivalLocation());
                newTrip.setArrivalTime(trip.getArrivalTime().plusDays(1));
                newTrip.setPrice(trip.getPrice());
                newTrip.setAvailableSeats(trip.getAvailableSeats());
                newTrip.setDate(tomorrow);

                tripService.createTrip(newTrip);
                log.info("Duplicate trip found for {}", trip.getDepartureLocation());
            }
            else {
                log.info("Trip from {} to {} on already exists. Skipping.", trip.getDepartureLocation(), trip.getArrivalLocation(), tomorrow);
            }
        }
    }
}
