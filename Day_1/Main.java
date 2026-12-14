package Day_1;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Child c = Child.create();
    }
}
abstract class Base {

    abstract void init();
}
class Child extends Base {
    private final List<String> items = new ArrayList<>();
    private Child() {}
    static Child create() {
        Child c = new Child();
        c.init();
        return c;
    }

    @Override void init() {items.add("ready");}
    
}