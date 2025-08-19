package br.com.petz.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CarrinhoPage extends BasePage {

    private By precoSacola = By.cssSelector(".cart-item-price");
    private By totalSacola = By.cssSelector(".cart-summary-total .value");

    public CarrinhoPage(WebDriver driver) {
        super(driver);
    }

    public String capturarPrecoSacola() {
        return obterTexto(precoSacola);
    }

    public String capturarTotalSacola() {
        return obterTexto(totalSacola);
    }
}