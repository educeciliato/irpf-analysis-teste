package com.irpf;

public record SimulationResult(double income, double taxDue, double effectiveRate) {
    @Override
    public String toString() {
        return String.format("Renda: R$ %.2f | Imposto: R$ %.2f | Alíquota Efetiva: %.2f%%",
                income, taxDue, effectiveRate);
    }
}
