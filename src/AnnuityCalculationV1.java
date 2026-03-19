import java.math.BigDecimal;
import java.math.RoundingMode;

public class AnnuityCalculationV1 {

    public static MonthlyPaymentInfo calculateFirstMonthPayment(
        BigDecimal principal, 
        double annualRatePercent, 
        int termMonths
    ) {
        // Ежемесячная доля процента
        var monthlyRate = calcMonthlyRate(annualRatePercent);

        // Коэффициент аннуитета
        var annuityFactor = calcAnnuityFactor(monthlyRate, termMonths);

        // Ежемесячный платеж
        var monthlyPayment = principal.multiply(annuityFactor).setScale(2, RoundingMode.HALF_EVEN);

        // Тело процентов
        var interestPart = principal.multiply(monthlyRate).setScale(2, RoundingMode.HALF_EVEN);

        // Тело долга
        var principalPart = monthlyPayment.subtract(interestPart);

        // Остаток долга
        var remainingPrincipal = principal.subtract(principalPart);

        try {
            checkPaymentCalculation(monthlyPayment, interestPart, principalPart);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        return new MonthlyPaymentInfo(monthlyPayment, interestPart, principalPart, remainingPrincipal);
    }

    private static BigDecimal calcMonthlyRate(double annualRatePercent) {
        return BigDecimal.valueOf(annualRatePercent / 12 / 100)
                         .setScale(10, RoundingMode.HALF_EVEN);
    }

    private static BigDecimal calcAnnuityFactor(BigDecimal monthlyRate, int termMonths) {
        var numerator = monthlyRate.multiply(monthlyRate.add(BigDecimal.ONE).pow(termMonths));
        var denominator = monthlyRate.add(BigDecimal.ONE).pow(termMonths).subtract(BigDecimal.ONE);
        return numerator.divide(denominator, 10, RoundingMode.HALF_EVEN);
    }

    private static void checkPaymentCalculation(
        BigDecimal monthlyPayment,
        BigDecimal interestPart,
        BigDecimal principalPart
    ) throws IllegalArgumentException {
        if (monthlyPayment.compareTo(interestPart) < 0) { 
            throw new IllegalArgumentException("Процетны по кредиту больше ежемесячного платежа"); 
        }
        if (monthlyPayment.compareTo(interestPart.add(principalPart)) != 0) { 
            throw new IllegalArgumentException("Ошибка в расчетах ежемесячного платежа/процентов/погашения долга"); 
        }
    }
}
