package br.com.petz.steps;

import br.com.petz.core.DriverFactory;
import io.cucumber.java.Before;
import io.cucumber.java.After;
import org.openqa.selenium.*;
import java.util.Set;

public class Hooks {

    private WebDriver driver;

    public Hooks() {
        this.driver = DriverFactory.getDriver();
    }

    @Before
    public void limparAmbiente() {
        // Fecha pop-up de notificação, se existir
        try {
            WebElement popupFechar = driver.findElement(By.cssSelector(".popup-close, .notification-close"));
            if (popupFechar.isDisplayed()) {
                popupFechar.click();
            }
        } catch (NoSuchElementException | ElementNotInteractableException ignored) {}

        // Aceita cookies, se botão estiver visível
        try {
            WebElement aceitarCookies = driver.findElement(By.cssSelector("button[data-testid='cookie-accept'], .btn-accept-cookies"));
            if (aceitarCookies.isDisplayed()) {
                aceitarCookies.click();
            }
        } catch (NoSuchElementException | ElementNotInteractableException ignored) {}

        // Fecha abas extras, se houver
        String abaPrincipal = driver.getWindowHandle();
        Set<String> todasAsAbas = driver.getWindowHandles();

        for (String aba : todasAsAbas) {
            if (!aba.equals(abaPrincipal)) {
                driver.switchTo().window(aba);
                driver.close();
            }
        }

        // Volta para a aba principal
        driver.switchTo().window(abaPrincipal);
    }

    @After
    public void fecharDriver() {
        DriverFactory.quitDriver();
    }
}