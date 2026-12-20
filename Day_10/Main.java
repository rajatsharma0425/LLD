package Day_10;
import java.time.Instant;
import java.util.Objects;

public class Main {
    public static void main(String[] args) {

        Notification a = Notification.builder("U1","Your ride is here.").build();
        Notification b = Notification.builder("U2","Payment received").channelType( Channel.EMAIL).priorityType(Priority.NORMAL).notificationSentAt(null).maxRetriesNumber(3).setSilent(false).build();
        Notification c = Notification.builder("U3","Flash sale!").channelType( Channel.PUSH).priorityType(Priority.LOW).notificationSentAt(Instant.parse("2026-12-20T10:00:00Z")).maxRetriesNumber(0).setSilent(true).build();
        System.out.println(a);
        System.out.println(b);
        System.out.println(c);

        tryBuild(() ->  Notification.builder("U4", "Failure for Channel PUSH and silent true").channelType(Channel.EMAIL).setSilent(true).build());
        tryBuild(() ->  Notification.builder("U4", "Failure for scheduling high priority for sentAt").priorityType(Priority.HIGH).notificationSentAt(Instant.now()).build());

    }
    static void tryBuild(Runnable r) {
        try { r.run(); } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}

enum Channel { PUSH, SMS, EMAIL }
enum Priority { LOW, NORMAL, HIGH }

final class Notification {
    private final String userId;
    private final String message;
    private final Channel channel;
    private final Priority priority;
    private final Instant sendAt;      // null means "send now"
    private final int maxRetries;
    private final boolean silent;

    private Notification(Builder b){
        this.userId = b.userId;
        this.message = b.message;
        this.channel = b.channel;
        this.priority = b.priority;
        this.sendAt = b.sentAt;
        this.maxRetries = b.maxRetries;
        this.silent = b.silent;
    }



    static Builder builder(String userId, String message){
        return new Builder(userId, message);
    }

    static final class Builder {
        //required
        private final String userId;
        private final String message;
        //optional fields
        private  Channel channel = Channel.PUSH;
        private  Priority priority = Priority.NORMAL;
        private  Instant sentAt;
        private  int maxRetries = 3;
        private  boolean silent = false;

        private Builder(String userId, String message) {
            if (message.isBlank()) throw new IllegalArgumentException("message is required");
            this.userId = Objects.requireNonNull(userId);
            this.message = message;
        }

        Builder channelType(Channel c){
            this.channel = Objects.requireNonNull(c);
            return this;
        }

        Builder priorityType(Priority p){
            this.priority = Objects.requireNonNull(p);
            return this;
        }

        Builder notificationSentAt(Instant t){
            this.sentAt = t;
            return this;
        }

        Builder setSilent(boolean b){
            this.silent = b;
            return this;    
        }
        
        Builder maxRetriesNumber(int i){
            if(i<0 || i>5)throw new IllegalArgumentException("maxRetries must be between 0 and 5.");
            this.maxRetries = i;
            return this;
        }

        Notification build(){
            if(channel != Channel.PUSH && silent)
                throw new IllegalArgumentException("silent can only be true for PUSH channel.");
            if(priority==Priority.HIGH && sentAt!=null)
                throw new IllegalArgumentException("High priority notifications should be sent instantly.");

            return new Notification(this);
        }

    }

    @Override public String toString() {
        return "Notification[" + userId + " via " + channel + " " + priority
                + " at=" + (sendAt == null ? "now" : sendAt) + " retries=" + maxRetries
                + (silent ? " silent" : "") + ": " + message + "]";
    }
}
