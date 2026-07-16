package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetCategorySummaryUseCaseTest {

    @Test
    void shouldCalculateCountAndTotalInReaisForCategory() {
        TransactionRepository repository = mock(TransactionRepository.class);
        when(repository.findAllByCategory(Category.GROCERIES)).thenReturn(List.of(
                new Transaction("Mercado", 1_250, Category.GROCERIES),
                new Transaction("Padaria", 575, Category.GROCERIES)));

        var summary = new GetCategorySummaryUseCase(repository).execute(Category.GROCERIES);

        assertThat(summary.category()).isEqualTo("GROCERIES");
        assertThat(summary.transactionCount()).isEqualTo(2);
        assertThat(summary.totalAmount()).isEqualTo(18.25);
    }
}
