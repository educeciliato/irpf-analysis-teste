package com.irpf;

import java.util.ArrayList;
import java.util.List;

public class IRPFAnalyzer {

    public List<String> analyzeResults(List<SimulationResult> results) {
        List<String> insights = new ArrayList<>();

        if (results.size() < 2) return insights;

        SimulationResult previous = results.get(0);

        for (int i = 1; i < results.size(); i++) {
            SimulationResult current = results.get(i);

            if (previous.effectiveRate() == 0 && current.effectiveRate() > 0) {
                insights.add(String.format(
                        "Fim da isenção entre R$ %.2f e R$ %.2f",
                        previous.income(), current.income()));
            }

            double rateChange = current.effectiveRate() - previous.effectiveRate();
            if (rateChange > 1.0) {
                insights.add(String.format(
                        "Salto de alíquota: +%.2f%% entre R$ %.2f e R$ %.2f",
                        rateChange, previous.income(), current.income()));
            }

            if (current.taxDue() < previous.taxDue()) {
                insights.add(String.format(
                        "ANOMALIA: imposto caiu de R$ %.2f para R$ %.2f com renda crescente",
                        previous.taxDue(), current.taxDue()));
            }

            previous = current;
        }

        if (results.get(0).income() < 2000 && results.get(0).taxDue() == 0) {
            insights.add("Rendas abaixo de R$ 2.000 corretamente isentas.");
        }

        return insights;
    }
}
