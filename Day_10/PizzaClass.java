package Day_10;

import java.util.ArrayList;
import java.util.List;

public class PizzaClass {
    public static void main(String[] args) {
        Pizza.Builder builder = new Pizza.Builder("MEDIUM").addTopping("corn");
        Pizza first = builder.build();
        builder.addTopping("olive");
        Pizza second = builder.build();

        System.out.println(first.toppings());
        System.out.println(second.toppings());
        System.out.println(first == second);
    }
}

final class Pizza {
    private final String size;
    private final List<String> toppings;

    private Pizza(Builder b) {
        this.size = b.size;
        this.toppings = b.toppings;
    }

    List<String> toppings() { return toppings; }

    static final class Builder {
        private final String size;
        private final List<String> toppings = new ArrayList<>();

        Builder(String size) { this.size = size; }

        Builder addTopping(String topping) {
            toppings.add(topping);
            return this;
        }

        Pizza build() { return new Pizza(this); }
    }
}
