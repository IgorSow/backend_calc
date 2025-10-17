public class CalculatorMain {
    public static void main(String[] args) throws Exception {

        String bind = System.getenv().getOrDefault("CALCULATOR_BIND", "0.0.0.0");
        int port = Integer.parseInt(System.getenv().getOrDefault("CALCULATOR_PORT", "8080"));
        Controller controller = new Controller(port, bind);
        controller.start();

        while (true) {
            System.out.printf(".");
            Thread.sleep(500);
        }
    }
}
