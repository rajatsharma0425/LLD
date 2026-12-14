record BookingRequest(UserId user, ShowId show, List<SeatId> seats,
                      Optional<String> couponCode, NotificationChannel notify) {
    BookingRequest {
        Objects.requireNonNull(user); Objects.requireNonNull(show);
        seats = List.copyOf(seats);
        if (seats.isEmpty()) throw new IllegalArgumentException("pick at least one seat");
    }
}

enum NotificationChannel { NONE, SMS, EMAIL }

interface BookingApi {
    BookingId book(BookingRequest request);               // command, returns only the new ID
    Optional<Booking> findBooking(BookingId id);          // query, no side effects
    void cancelBooking(BookingId id);                     // command
    void changeSeats(BookingId id, List<SeatId> seats);   // command, checks availability
}