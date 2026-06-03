package com.irpf;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Locale;

public class IRPFAutomationService implements AutoCloseable {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public IRPFAutomationService() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless", "--no-sandbox", "--disable-dev-shm-usage");
        this.driver = new ChromeDriver(options);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public SimulationResult simulate(double income) {
        driver.get("https://www27.receita.fazenda.gov.br/simulador-irpf/");

        try {
            WebElement incomeInput = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("mat-input-0")));

            incomeInput.sendKeys(Keys.CONTROL + "a", Keys.BACK_SPACE);
            incomeInput.sendKeys(String.format(Locale.GERMANY, "%.2f", income));
            incomeInput.sendKeys(Keys.TAB);

            Thread.sleep(1000);

            JavascriptExecutor js = (JavascriptExecutor) driver;

            String taxDueText = (String) js.executeScript(
                    "let el = Array.from(document.querySelectorAll('mat-expansion-panel-header'))" +
                    ".find(el => el.textContent.includes('4. Imposto'));" +
                    "if (!el) return '0,00';" +
                    "let desc = el.querySelector('.mat-expansion-panel-header-description');" +
                    "return desc ? desc.textContent.trim() : '0,00';"
            );

            String effectiveRateText = (String) js.executeScript(
                    "let el = Array.from(document.querySelectorAll('div'))" +
                    ".find(el => el.textContent.trim().startsWith('5. Alíquota efetiva'));" +
                    "if (!el) return '0,00';" +
                    "let match = el.textContent.replace('5. Alíquota efetiva - %', '').trim().match(/\\d+,\\d+/);" +
                    "return match ? match[0] : '0,00';"
            );

            return new SimulationResult(income, parseCurrency(taxDueText), parsePercentage(effectiveRateText));

        } catch (Exception e) {
            throw new RuntimeException("Erro ao simular renda R$ " + income, e);
        }
    }

    private double parseCurrency(String text) {
        if (text == null || text.isBlank()) return 0.0;
        return Double.parseDouble(text.replace(".", "").replace(",", ".").trim());
    }

    private double parsePercentage(String text) {
        if (text == null || text.isBlank()) return 0.0;
        return Double.parseDouble(text.replace(",", ".").replace("%", "").trim());
    }

    @Override
    public void close() {
        if (driver != null) driver.quit();
    }
}
