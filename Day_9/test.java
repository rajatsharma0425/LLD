package Day_9;

public class test {
    public static void main(String[] args) {
        System.out.println("main start");
        Registry r1 = Registry.getInstance();
        Registry r2 = Registry.getInstance();
        System.out.println(r1 == r2);
        System.out.println(Registry.count);
    }
}

class Registry {
    static int count;
    private static final Registry INSTANCE = new Registry();
    

    private Registry() {
        count++;
        System.out.println("Registry created, count=" + count);
    }

    static Registry getInstance() {
        System.out.println("getInstance");
        return INSTANCE;
    }
}