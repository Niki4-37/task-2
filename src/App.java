import java.math.BigDecimal;

public class App {
    public static void main(String[] args) throws Exception {
        var result1 = AnnuityCalculationV1.calculateFirstMonthPayment(BigDecimal.valueOf(1000000L), 12, 12);
        System.out.println(result1);

        var result2 = AnnuityCalculationV1.calculateFirstMonthPayment(BigDecimal.valueOf(1000000L), 0.1d, 1000);
        System.out.println(result2);

        var calculator = new AnnuityCalculationV2(BigDecimal.valueOf(1000000L), 12, 12);
        System.out.println(calculator.getAllMonthlyPayments());
    }
}
