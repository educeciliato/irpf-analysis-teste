package com.irpf;

import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class IRPFSimulationTest {

    private static IRPFAutomationService automation;
    private static IRPFAnalyzer analyzer;

    @BeforeAll
    static void setup() {
        automation = new IRPFAutomationService();
        analyzer = new IRPFAnalyzer();
    }

    @AfterAll
    static void tearDown() {
        automation.close();
    }

    @Test
    @DisplayName("Limite de isenção e faixas de tributação")
    void testTaxBracketsAndLimits() {
        double[] testIncomes = {1000.0, 2000.0, 2259.20, 2500.0, 3000.0, 4000.0, 5000.0, 10000.0};
        List<SimulationResult> results = new ArrayList<>();

        for (double income : testIncomes) {
            SimulationResult result = automation.simulate(income);
            results.add(result);
            System.out.println(result);
        }

        analyzer.analyzeResults(results).forEach(System.out::println);

        assertFalse(results.isEmpty());
        assertEquals(0, results.get(0).taxDue(), "Renda de R$ 1.000 deve ser isenta");
        assertTrue(results.get(results.size() - 1).effectiveRate() > 0, "Renda de R$ 10.000 deve ter alíquota positiva");
    }
}
