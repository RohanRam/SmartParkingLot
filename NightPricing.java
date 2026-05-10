public class NightPricing implements PricingStrategy {
    @Override
    public double calculateFee(long durationMillis, VehicleType type) {
        double hours = Math.ceil(durationMillis / (1000.0 * 60 * 60));
        // Night pricing is 1.5x the normal rate
        double multiplier = 1.5;
        switch (type) {
            case CAR: return hours * 50 * multiplier;
            case BIKE: return hours * 20 * multiplier;
            case TRUCK: return hours * 100 * multiplier;
            default: return hours * 30 * multiplier;
        }
    }
}
