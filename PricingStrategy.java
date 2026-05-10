public interface PricingStrategy {
    double calculateFee(long durationMillis, VehicleType type);
}
