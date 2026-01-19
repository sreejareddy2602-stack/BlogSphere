package services;

public class PaymentService {

    /**
     * Simulate payment processing. Always succeeds in this demo.
     * @param amount Amount to be paid
     * @return true if payment successful
     */
    public boolean processPayment(double amount) {
        // Here, you can add real payment gateway integration.
        // For this demo, we simulate success.
        System.out.println("Processing payment of ₹" + amount + "...");
        System.out.println("Payment successful!");
        return true;
    }
}