public class HourlyPricing implements PricingStrategy {
    @Override
    public double calculateFee(long durationMillis, VehicleType type) {
        double hours = Math.ceil(durationMillis / (1000.0 * 60 * 60));
        switch (type) {
            case CAR: return hours * 50;
            case BIKE: return hours * 20;
            case TRUCK: return hours * 100;
            default: return hours * 30;
        }
    }

    public double calculateFee(long durationMillis) {
        return calculateFee(durationMillis, VehicleType.CAR);
    }
}
