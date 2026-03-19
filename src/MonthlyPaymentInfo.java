import java.math.BigDecimal;
import java.text.DecimalFormat;

public record MonthlyPaymentInfo(
    BigDecimal monthlyPayment,
    BigDecimal interestPart,
    BigDecimal principalPart,
    BigDecimal remainingPrincipal
) {
     private static final DecimalFormat DF = new DecimalFormat("#,##0.00");

    @Override
    public String toString() {
        return "Ежемесячный платеж: " + DF.format(monthlyPayment)
        + "\n Сумма процентов за месяц в составе платежа: " + DF.format(interestPart)
        + "\n Сумма в погашение долга: " + DF.format(principalPart)
        + "\n Остаток долга: " + DF.format(remainingPrincipal); 
    }

}
