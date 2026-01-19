package main;

import exceptions.InvalidMovieIDException;
import exceptions.SeatAlreadyBookedException;
import models.Booking;
import models.Movie;
import models.User;
import services.BookingService;
import services.MovieService;

import java.util.Scanner;

public class MovieBookingApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MovieService movieService = new MovieService();
        BookingService bookingService = new BookingService();

        System.out.println("===== Welcome to CineBook =====\n");
        System.out.println("1. Login\n2. Exit");
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();

        if (choice != 1) {
            System.out.println("Thank you for using CineBook!");
            return;
        }

        scanner.nextLine(); // consume newline
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        User user = new User(name, email);

        System.out.println("\nLogin successful! Welcome, " + user.getName() + ".\n");

        int mainChoice;
        do {
            System.out.println("------ MAIN MENU ------");
            System.out.println("1. View Available Movies");
            System.out.println("2. Book a Ticket");
            System.out.println("3. Cancel Booking");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            mainChoice = scanner.nextInt();

            switch (mainChoice) {
                case 1 -> movieService.displayMovies();

                case 2 -> {
                    movieService.displayMovies();
                    System.out.print("\nEnter Movie ID to book: ");
                    int movieId = scanner.nextInt();
                    Movie movie = movieService.getMovieById(movieId);

                    if (movie == null) {
                        System.out.println("Error: Invalid Movie ID. (InvalidMovieIDException)");
                    } else {
                        System.out.print("Enter number of seats: ");
                        int seats = scanner.nextInt();

                        if (movie.getAvailableSeats() < seats) {
                            System.out.println("Error: Booking Failed - Not enough seats available. (SeatAlreadyBookedException)");
                        } else {
                            double totalCost = movie.getPrice() * seats;
                            System.out.println("Processing payment of ₹" + totalCost + "...");
                            System.out.println("Payment successful!");

                            try {
                                Booking booking = bookingService.bookTicket(user, movie, seats);
                                booking.displayConfirmation();
                            } catch (SeatAlreadyBookedException e) {
                                System.out.println("Error: " + e.getMessage() + " (SeatAlreadyBookedException)");
                            }
                        }
                    }
                }

                case 3 -> {
                    boolean cancelled = bookingService.cancelBooking(user);
                    if (cancelled) {
                        System.out.println("Booking canceled. Refund will be processed shortly.");
                    } else {
                        System.out.println("No booking found to cancel.");
                    }
                }

                case 4 -> System.out.println("Thank you for using CineBook!");

                default -> System.out.println("Invalid choice. Please try again.");
            }

        } while (mainChoice != 4);

        scanner.close();
    }
}