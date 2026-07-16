package dio.budgeting.application.output;

import dio.budgeting.domain.Category;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record CategorySummaryOutput(String category, long transactionCount, double totalAmount) {
    public static CategorySummaryOutput from(Category category, long transactionCount, long totalInCents) {
        return new CategorySummaryOutput(
                category.name(),
                transactionCount,
                BigDecimal.valueOf(totalInCents, 2).setScale(2, RoundingMode.HALF_UP).doubleValue());
    }
}
