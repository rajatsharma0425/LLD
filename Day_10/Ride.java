package Day_10;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Ride {
    public static void main(String[] args) {
        // Only the required fields: every optional field gets a sensible default
        RideRequest simple = RideRequest.builder("U1", "Koramangala", "Airport").build();
        System.out.println(simple);

        // Optional fields read like named arguments
        RideRequest detailed = RideRequest.builder("U2", "Indiranagar", "Whitefield")
                .rideType(RideType.XL)
                .addStop("MG Road")
                .couponCode("FIRST50")
                .wheelchairAccessible(true)
                .build();
        System.out.println(detailed);

        // The built object is immutable: its stops can't be changed afterwards
        try {
            detailed.stops().add("Hebbal");
        } catch (UnsupportedOperationException e) {
            System.out.println("Rejected: stops can't be changed after build()");
        }

        // Cross-field rules are checked ONCE, in build()
        tryBuild(() -> RideRequest.builder("U3", "HSR", "HSR").build());
        tryBuild(() -> RideRequest.builder("U4", "HSR", "BTM").wheelchairAccessible(true).build());
        tryBuild(() -> RideRequest.builder("U5", "HSR", "BTM")
                .addStop("A").addStop("B").addStop("C").addStop("D").build());
    }

    static void tryBuild(Runnable r) {
        try { r.run(); } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}

enum RideType { AUTO, MINI, SEDAN, XL }

final class RideRequest {
    private static final int MAX_STOPS = 3;

    private final String riderId;           // required
    private final String pickup;            // required
    private final String drop;              // required
    private final RideType rideType;        // optional, default MINI
    private final List<String> stops;       // optional, default empty
    private final String couponCode;        // optional, may be absent
    private final boolean wheelchairAccessible;

    // Private: the ONLY way in is through the builder
    private RideRequest(Builder b) {
        this.riderId = b.riderId;
        this.pickup = b.pickup;
        this.drop = b.drop;
        this.rideType = b.rideType;
        this.stops = List.copyOf(b.stops);  // copy: later builder changes can't leak in
        this.couponCode = b.couponCode;
        this.wheelchairAccessible = b.wheelchairAccessible;
    }

    // Required fields go here, so they can't be forgotten
    static Builder builder(String riderId, String pickup, String drop) {
        return new Builder(riderId, pickup, drop);
    }

    Optional<String> couponCode() { return Optional.ofNullable(couponCode); }
    List<String> stops() { return stops; }

    @Override public String toString() {
        return "RideRequest[" + riderId + " " + pickup + "->" + drop + " " + rideType
                + " stops=" + stops + " coupon=" + couponCode().orElse("-")
                + (wheelchairAccessible ? " wheelchair" : "") + "]";
    }

    static final class Builder {
        private final String riderId, pickup, drop;
        private RideType rideType = RideType.MINI;          // defaults live in ONE place
        private final List<String> stops = new ArrayList<>();
        private String couponCode;
        private boolean wheelchairAccessible;

        private Builder(String riderId, String pickup, String drop) {
            this.riderId = requireText(riderId, "riderId");
            this.pickup = requireText(pickup, "pickup");
            this.drop = requireText(drop, "drop");
        }

        Builder rideType(RideType type) { this.rideType = Objects.requireNonNull(type); return this; }
        Builder addStop(String stop)    { this.stops.add(requireText(stop, "stop")); return this; }
        Builder couponCode(String code) { this.couponCode = requireText(code, "couponCode"); return this; }
        Builder wheelchairAccessible(boolean value) { this.wheelchairAccessible = value; return this; }

        RideRequest build() {
            // Rules that involve MORE THAN ONE field
            if (pickup.equalsIgnoreCase(drop)) throw new IllegalArgumentException("pickup and drop must differ");
            if (stops.size() > MAX_STOPS) throw new IllegalArgumentException("at most " + MAX_STOPS + " stops");
            if (wheelchairAccessible && rideType != RideType.XL)
                throw new IllegalStateException("wheelchair-accessible rides need an XL vehicle");
            return new RideRequest(this);
        }

        private static String requireText(String value, String name) {
            if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required");
            return value;
        }
    }
}
