import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Stream;

public class AnnuityCalculationV2 implements Calculation{

    private BigDecimal principal;
    private double annualRatePercent; 
    private int termMonths;
    
    private BigDecimal monthlyRate;
    private BigDecimal annuityFactor;
    private BigDecimal monthlyPayment;
    
    public AnnuityCalculationV2(BigDecimal principal, double annualRatePercent, int termMonths) {
        this.principal = principal;
        this.annualRatePercent = annualRatePercent;
        this.termMonths = termMonths;

        initSupportingData(principal, annualRatePercent, termMonths);
    }

    private void initSupportingData(BigDecimal principal, double annualRatePercent, int termMonths) {
        monthlyRate = calcMonthlyRate(annualRatePercent);
        annuityFactor = calcAnnuityFactor(monthlyRate, termMonths);
        monthlyPayment = principal.multiply(annuityFactor).setScale(2, RoundingMode.HALF_EVEN);
    }

    private BigDecimal calcMonthlyRate(double annualRatePercent2) {
        return BigDecimal.valueOf(annualRatePercent / 12 / 100)
                    .setScale(10, RoundingMode.HALF_EVEN);
    }

    private BigDecimal calcAnnuityFactor(BigDecimal monthlyRate2, int termMonths2) {
        var numerator = monthlyRate.multiply(monthlyRate.add(BigDecimal.ONE).pow(termMonths));
        var denominator = monthlyRate.add(BigDecimal.ONE).pow(termMonths).subtract(BigDecimal.ONE);
        return numerator.divide(denominator, 10, RoundingMode.HALF_EVEN);
    }

    private void checkPaymentCalculation(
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

    private MonthlyPaymentInfo getMonthlyPaymentInfo(BigDecimal principal) {
        var interestPart = principal.multiply(monthlyRate).setScale(2, RoundingMode.HALF_EVEN);
        var principalPart = monthlyPayment.subtract(interestPart);
        var remainingPrincipal = principal.subtract(principalPart);

        try {
            checkPaymentCalculation(monthlyPayment, interestPart, principalPart);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        return new MonthlyPaymentInfo(monthlyPayment, interestPart, principalPart, remainingPrincipal);
    }

    @Override
    public MonthlyPaymentInfo calculateFirstMonthPayment() {
        return getMonthlyPaymentInfo(principal);
    }

    @Override
    public List<MonthlyPaymentInfo> getAllMonthlyPayments() {
        return Stream.iterate(getMonthlyPaymentInfo(principal), info -> getMonthlyPaymentInfo(info.remainingPrincipal()))
                .limit(termMonths)
                .toList();
    }
}