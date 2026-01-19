package models;

public class Movie {
    private int id;
    private String name;
    private String genre;
    private int availableSeats;
    private double price;

    public Movie(int id, String name, String genre, int availableSeats, double price) {
        this.id = id;
        this.name = name;
        this.genre = genre;
        this.availableSeats = availableSeats;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getGenre() {
        return genre;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public double getPrice() {
        return price;
    }

    public void bookSeats(int seats) {
        this.availableSeats -= seats;
    }

    public void cancelSeats(int seats) {
        this.availableSeats += seats;
    }

    public void displayMovieDetails() {
        System.out.println("ID: " + id + " | Name: " + name + " | Genre: " + genre +
                " | Available Seats: " + availableSeats + " | Price: ₹" + price);
    }
}