package refactoring.payment;

public class StripePaymentStrategy implements PaymentStrategy {
    @Override
    public void processPayment(double amount) {
        System.out.println("Processing international card via Stripe for amount: " + amount);
    }
}
