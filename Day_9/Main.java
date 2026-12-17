package Day_9;

public class Main {
    public static void main(String[] args){
        PaymentGateway razorpayGateway = new RazopayClient();

        PaymentService payments = new PaymentService(razorpayGateway);
        System.out.println(payments.payForRide("RIDE-1", 25_000));
        System.out.println(payments.payForRide("RIDE-2", 0));


        PaymentGateway testGateway = new TestClient();
        PaymentService testPayment = new PaymentService(testGateway);
        String result = testPayment.payForRide("TestRide-1", 10_000);
        System.out.println("FAILED".equals(result)?"PASS":"FAIL");
    
    }
}


interface PaymentGateway {
    boolean charge(String reference, long amountInPaise);
}

class RazopayClient implements PaymentGateway {

    @Override public boolean charge(String reference, long amountInPaise){
        System.out.println("[Razorpay] charging " + amountInPaise + " for " + reference);
        return true;
    }

}   

class TestClient implements PaymentGateway {
    private int calls=0;
    @Override public boolean charge(String referene, long amountInPaise){
        calls++;
        return false;
    }

    public int getCalls() {return calls;}
}


class PaymentService{
    private PaymentGateway gateway;

    PaymentService(PaymentGateway gateway){
        this.gateway = gateway;
    }

    String payForRide(String rideId, long amountInPaise) {
        if (amountInPaise <= 0) return "INVALID";
        boolean ok = gateway.charge(rideId, amountInPaise);
        return ok ? "PAID" : "FAILED";
    }
}