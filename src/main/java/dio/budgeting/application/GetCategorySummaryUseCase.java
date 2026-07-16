package dio.budgeting.application;

import dio.budgeting.application.output.CategorySummaryOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class GetCategorySummaryUseCase {
    private final TransactionRepository transactionRepository;

    public GetCategorySummaryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "get-category-summary", description = "Informa a quantidade e o valor total gasto em uma categoria financeira")
    public CategorySummaryOutput execute(@ToolParam(description = "Categoria a ser resumida") Category category) {
        var transactions = transactionRepository.findAllByCategory(category);
        var totalInCents = transactions.stream().mapToLong(transaction -> transaction.getAmount()).sum();
        return CategorySummaryOutput.from(category, transactions.size(), totalInCents);
    }
}
