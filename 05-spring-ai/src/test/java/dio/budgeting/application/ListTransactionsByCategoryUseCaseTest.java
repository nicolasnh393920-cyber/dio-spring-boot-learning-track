package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListTransactionsByCategoryUseCaseTest {
    private InMemoryTransactionRepository repository;
    private ListTransactionsByCategoryUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
        useCase = new ListTransactionsByCategoryUseCase(repository);
    }

    @Test
    @DisplayName("Lista apenas transações da categoria selecionada")
    void listsOnlyTransactionsFromSelectedCategory() {
        repository.save(new Transaction("Mercado", 10_000, Category.GROCERIES));
        repository.save(new Transaction("Feira", 5_000, Category.GROCERIES));
        repository.save(new Transaction("Remédio", 2_500, Category.PHARMA));

        var result = useCase.execute(Category.GROCERIES);

        assertEquals(2, result.size());

        var first = result.get(0);
        assertEquals("Mercado", first.description());
        assertEquals("GROCERIES", first.category());
        assertEquals(100.00, first.value());

        var second = result.get(1);
        assertEquals("Feira", second.description());
        assertEquals("GROCERIES", second.category());
        assertEquals(50.00, second.value());
    }

    @Test
    @DisplayName("Retorna lista vazia quando a categoria não possui transações")
    void returnsEmptyListWhenCategoryHasNoTransactions() {
        repository.save(new Transaction("Gasolina", 7_500, Category.AUTO));

        var result = useCase.execute(Category.PHARMA);

        assertTrue(result.isEmpty());
    }
}
