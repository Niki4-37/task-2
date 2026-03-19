import java.util.List;

public interface Calculation {

    MonthlyPaymentInfo calculateFirstMonthPayment();
    List<MonthlyPaymentInfo> getAllMonthlyPayments();
}
