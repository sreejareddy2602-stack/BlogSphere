package models;

public class Booking {
    private User user;
    private Movie movie;
    private int seatsBooked;
    private double totalCost;

    public Booking(User user, Movie movie, int seatsBooked) {
        this.user = user;
        this.movie = movie;
        this.seatsBooked = seatsBooked;
        this.totalCost = movie.getPrice() * seatsBooked;
    }

    public User getUser() {
        return user;
    }

    public Movie getMovie() {
        return movie;
    }

    public int getSeatsBooked() {
        return seatsBooked;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void displayConfirmation() {
        System.out.println("\nBooking successful! 🎟️");
        System.out.println("User: " + user.getName());
        System.out.println("Movie: " + movie.getName());
        System.out.println("Seats Booked: " + seatsBooked);
        System.out.println("Total Cost: ₹" + totalCost);
        System.out.println("Seat Confirmed. Enjoy the show!");
        System.out.println("Remaining Seats for " + movie.getName() + ": " + movie.getAvailableSeats());
        System.out.println("\n[Email Confirmation sent to " + user.getEmail() + "]");
        System.out.println("Subject: Booking Confirmation");
        System.out.println("Dear " + user.getName() + ", your booking for \"" + movie.getName() + "\" is confirmed.\n");
    }
}