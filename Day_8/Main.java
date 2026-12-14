package Day_8;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;


public class Main {
    public static void main(String[] args) {
        //full happy path
        Order order = new Order("O1");
        order.accept();
        order.preparing();
        order.readyForPickup();
        order.outForDelivery();
        order.delivered();

        System.out.println(order.status());
        System.out.println(order.history());

        //cancel after preparing
        Order order2 = new Order("O2");
        order2.accept();
        order2.preparing();
        tryIt(()->order2.cancel());

        //reject after accepted
        Order order3 = new Order("O3");
        order3.accept();
        tryIt(() -> order3.reject());

    }

    static void tryIt(Runnable action) {
        try {
            action.run();
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}


enum OrderStatus {
    PLACED, ACCEPTED, PREPARING, READY_FOR_PICKUP,OUT_FOR_DELIVERY,DELIVERED, CANCELLED, REJECTED;

    // A switch EXPRESSION with no default: add a new status and this won't compile
    // until you decide its transitions. The compiler enforces completeness.
    Set<OrderStatus> allowedNext() {
        return switch (this) {
            case PLACED      -> EnumSet.of(ACCEPTED, CANCELLED, REJECTED);
            case ACCEPTED       -> EnumSet.of(PREPARING, CANCELLED);
            case PREPARING -> EnumSet.of(READY_FOR_PICKUP);
            case READY_FOR_PICKUP    -> EnumSet.of(OUT_FOR_DELIVERY);
            case OUT_FOR_DELIVERY -> EnumSet.of(DELIVERED);
            case DELIVERED,REJECTED, CANCELLED -> EnumSet.noneOf(OrderStatus.class);   // terminal
        };
    }

    boolean canMoveTo(OrderStatus target) { return allowedNext().contains(target); }
    boolean isTerminal() { return allowedNext().isEmpty(); }
}

record OrderTransition(OrderStatus from, OrderStatus to){
    @Override public String toString(){return from + "->" + to;}
}

class Order {
    private final String id;
    private OrderStatus status = OrderStatus.PLACED;
    private final List<OrderTransition> history = new ArrayList<>();

    Order(String id){
        this.id = Objects.requireNonNull(id);
    }

    void accept(){
        moveTo(OrderStatus.ACCEPTED);
    }

    void reject(){
        moveTo(OrderStatus.REJECTED);
    }

    void preparing(){
        moveTo(OrderStatus.PREPARING);
    }

    void readyForPickup(){
        moveTo(OrderStatus.READY_FOR_PICKUP);
    }
    void outForDelivery(){
        moveTo(OrderStatus.OUT_FOR_DELIVERY);
    }

    void delivered(){
        moveTo(OrderStatus.DELIVERED);
    }

    void cancel(){
        moveTo(OrderStatus.CANCELLED);
    }

    private void moveTo(OrderStatus target){
        if(!status.canMoveTo(target))
            throw new IllegalStateException("Order " + id + ": cannot move from " + status + " to " + target);
        history.add(new OrderTransition(status, target));
        status=target;


    }

    OrderStatus status(){return status;}
    List<OrderTransition> history() { return List.copyOf(history); }
}
