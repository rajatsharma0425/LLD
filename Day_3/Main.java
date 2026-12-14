package Day_3;

public class Main {
    public static void main(String[] args) {
        try {
            run();
        } catch (RuntimeException e) {
            System.out.println("main caught: " + e.getMessage());
        }
    }

    static void run() {
        try {
            System.out.println("try");
            throw new IllegalStateException("first");
        } catch (IllegalStateException e) {
            System.out.println("catch");
            throw new RuntimeException("second");
        } finally {
            System.out.println("finally");
        }
    }
}
