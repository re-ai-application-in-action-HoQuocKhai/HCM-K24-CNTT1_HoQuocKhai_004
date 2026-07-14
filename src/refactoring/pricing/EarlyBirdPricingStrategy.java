package refactoring.pricing;

public class EarlyBirdPricingStrategy implements PricingStrategy {
    @Override
    public double calculateFee(double basePrice) {
        return basePrice * 0.7; // Giảm 30%
    }
}
