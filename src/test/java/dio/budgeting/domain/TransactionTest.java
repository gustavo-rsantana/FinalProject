package dio.budgeting.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class TransactionTest {

    @Test
    void shouldRejectTransactionWithNonPositiveAmount() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Transaction("Mercado", 0, Category.GROCERIES))
                .withMessage("O valor da transacao deve ser maior que zero.");
    }

    @Test
    void shouldRejectTransactionWithoutDescription() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Transaction(" ", 100, Category.GROCERIES))
                .withMessage("A descricao da transacao e obrigatoria.");
    }
}
