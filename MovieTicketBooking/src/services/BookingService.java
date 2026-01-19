package services;

import exceptions.SeatAlreadyBookedException;
import models.Booking;
import models.Movie;
import models.User;

import java.util.HashMap;
import java.util.Map;

public class BookingService {
    private Map<String, Booking> bookings = new HashMap<>(); // userEmail -> Booking

    public Booking bookTicket(User user, Movie movie, int seats) throws SeatAlreadyBookedException {
        if (movie.getAvailableSeats() < seats) {
            throw new SeatAlreadyBookedException("Not enough seats available.");
        }
        movie.bookSeats(seats);
        Booking booking = new Booking(user, movie, seats);
        bookings.put(user.getEmail(), booking);
        return booking;
    }

    public boolean cancelBooking(User user) {
        Booking booking = bookings.get(user.getEmail());
        if (booking != null) {
            booking.getMovie().cancelSeats(booking.getSeatsBooked());
            bookings.remove(user.getEmail());
            return true;
        }
        return false;
    }

    public Booking getBooking(User user) {
        return bookings.get(user.getEmail());
    }
}