package br.com.petz.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProdutoPage extends BasePage {

    private By precoProduto = By.cssSelector(".price-box .current-price"); // ajuste conforme o site
    private By botaoAdicionarSacola = By.xpath("//button[contains(text(),'Adicionar à sacola')]");

    public ProdutoPage(WebDriver driver) {
        super(driver);
    }

    public String capturarPrecoProduto() {
        return obterTexto(precoProduto);
    }

    public void adicionarProdutoNaSacola() {
        clicar(botaoAdicionarSacola);
    }
}