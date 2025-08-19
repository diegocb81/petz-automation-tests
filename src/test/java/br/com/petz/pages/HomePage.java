package br.com.petz.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private By campoBusca = By.id("search-input");
    private By botaoBuscar = By.id("search-button");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void pesquisarProduto(String produto) {
        escrever(campoBusca, produto);
        clicar(botaoBuscar);
    }

}