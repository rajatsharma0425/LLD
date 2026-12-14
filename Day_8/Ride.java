package Day_8;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Ride {
    public static void main(String[] args) {
        Clock clock = Clock.fixed(Instant.parse("2026-12-09T09:00:00Z"), ZoneOffset.UTC);

        // ---------- Happy path ----------
        Ride ride = new Ride("R1", RideType.MINI, "4821", clock);
        ride.accept("D7");
        ride.markDriverArrived();
        ride.start("4821");                                  // correct OTP
        ride.complete(8);                                    // 8 km
        System.out.println(ride.status() + " fare=" + ride.fareInPaise());
        System.out.println(ride.history());

        // ---------- Illegal transitions are rejected ----------
        Ride r2 = new Ride("R2", RideType.AUTO, "1111", clock);
        r2.accept("D9");
        r2.markDriverArrived();
        tryIt(() -> r2.start("0000"));                       // guard: wrong OTP
        r2.start("1111");
        tryIt(() -> r2.cancel());                            // can't cancel a ride in progress
        tryIt(() -> r2.accept("D3"));                        // can't accept twice
        System.out.println(r2.status());                     // still IN_PROGRESS
    }

    static void tryIt(Runnable action) {
        try {
            action.run();
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}

// ---------- The state machine, in one place ----------
enum RideStatus {
    REQUESTED, ACCEPTED, DRIVER_ARRIVED, IN_PROGRESS, COMPLETED, CANCELLED;

    // A switch EXPRESSION with no default: add a new status and this won't compile
    // until you decide its transitions. The compiler enforces completeness.
    Set<RideStatus> allowedNext() {
        return switch (this) {
            case REQUESTED      -> EnumSet.of(ACCEPTED, CANCELLED);
            case ACCEPTED       -> EnumSet.of(DRIVER_ARRIVED, CANCELLED);
            case DRIVER_ARRIVED -> EnumSet.of(IN_PROGRESS, CANCELLED);
            case IN_PROGRESS    -> EnumSet.of(COMPLETED);
            case COMPLETED, CANCELLED -> EnumSet.noneOf(RideStatus.class);   // terminal
        };
    }

    boolean canMoveTo(RideStatus target) { return allowedNext().contains(target); }
    boolean isTerminal() { return allowedNext().isEmpty(); }
}

// ---------- An enum with fields and behavior (a closed set of ride types) ----------
enum RideType {
    AUTO(3_000, 1_200), MINI(5_000, 1_500), SEDAN(8_000, 2_000);

    private final long baseFareInPaise;
    private final long perKmInPaise;

    RideType(long baseFareInPaise, long perKmInPaise) {
        this.baseFareInPaise = baseFareInPaise;
        this.perKmInPaise = perKmInPaise;
    }
    long fareFor(int km) { return baseFareInPaise + km * perKmInPaise; }
}

record Transition(RideStatus from, RideStatus to, Instant at) {
    @Override public String toString() { return from + "->" + to; }
}

final class Ride {
    private final String id;
    private final RideType type;
    private final String otp;
    private final Clock clock;
    private final List<Transition> history = new ArrayList<>();
    private RideStatus status = RideStatus.REQUESTED;
    private String driverId;
    private long fareInPaise;

    Ride(String id, RideType type, String otp, Clock clock) {
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
        this.otp = Objects.requireNonNull(otp);
        this.clock = Objects.requireNonNull(clock);
    }

    // One public method per EVENT. No setStatus() anywhere.
    void accept(String driverId) {
        Objects.requireNonNull(driverId, "driverId");   // validate BEFORE changing state
        moveTo(RideStatus.ACCEPTED);
        this.driverId = driverId;
    }
    void markDriverArrived() { moveTo(RideStatus.DRIVER_ARRIVED); }

    void start(String enteredOtp) {
        requireStatus(RideStatus.DRIVER_ARRIVED);                       // check state first...
        if (!otp.equals(enteredOtp)) throw new IllegalArgumentException("wrong OTP for ride " + id); // ...then the guard
        moveTo(RideStatus.IN_PROGRESS);
    }

    void complete(int distanceKm) {
        if (distanceKm < 0) throw new IllegalArgumentException("distance cannot be negative");
        moveTo(RideStatus.COMPLETED);
        this.fareInPaise = type.fareFor(distanceKm);
    }

    void cancel() { moveTo(RideStatus.CANCELLED); }

    // The ONLY place status changes: validate, then record
    private void moveTo(RideStatus target) {
        if (!status.canMoveTo(target))
            throw new IllegalStateException("ride " + id + ": cannot move from " + status + " to " + target);
        history.add(new Transition(status, target, Instant.now(clock)));
        status = target;
    }

    private void requireStatus(RideStatus expected) {
        if (status != expected)
            throw new IllegalStateException("ride " + id + ": expected " + expected + " but was " + status);
    }

    RideStatus status() { return status; }
    long fareInPaise() { return fareInPaise; }
    List<Transition> history() { return List.copyOf(history); }
}