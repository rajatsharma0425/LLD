package Day_8;

public class test {
    public static void main(String[] args) {
        System.out.println("start");
        System.out.println(SlotSize.LARGE.slots());
        System.out.println(SlotSize.valueOf("MEDIUM").ordinal());
    }
}

enum SlotSize {
    SMALL(1), MEDIUM(2), LARGE(4);

    private final int slots;

    SlotSize(int slots) {
        this.slots = slots;
        System.out.println("init " + name());
    }

    int slots() { return slots; }
}

//My Ouput: start
//4
//1
