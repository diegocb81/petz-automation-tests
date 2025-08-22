package br.com.petz.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ProdutoPage extends BasePage {

    private WebDriverWait wait;

    private By precoProduto = By.cssSelector(".price-box .current-price");
    private By botaoAdicionarSacola = By.xpath("//strong[text()='Adicionar à sacola']/ancestor::button");

    private By popupFechar = By.cssSelector(".classe-do-botao-fechar"); // ajuste conforme necessário
    private By janelaCep = By.cssSelector(".classe-da-modal-cep"); // ajuste conforme necessário
    private By linkNaoSeiCep = By.linkText("Não sei meu CEP");
    private By linkUsarLocalizacao = By.linkText("Usar minha localização");

    public ProdutoPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String capturarPrecoProduto() {
        return obterTexto(precoProduto);
    }

    public void adicionarProdutoNaSacola() {
        fecharPopupSeExistir();

        WebElement botao = wait.until(ExpectedConditions.elementToBeClickable(botaoAdicionarSacola));
        botao.click();

        tratarJanelaCep();
    }

    private void fecharPopupSeExistir() {
        try {
            WebElement fechar = wait.until(ExpectedConditions.elementToBeClickable(popupFechar));
            fechar.click();
        } catch (TimeoutException e) {
            System.out.println("Pop-up não apareceu, seguindo com o teste.");
        }
    }

    private void tratarJanelaCep() {
        try {
            WebElement modalCep = wait.until(ExpectedConditions.visibilityOfElementLocated(janelaCep));
            System.out.println("Janela de CEP detectada.");

            try {
                WebElement linkCep = driver.findElement(linkNaoSeiCep);
                linkCep.click();
            } catch (NoSuchElementException e) {
                WebElement linkLocalizacao = driver.findElement(linkUsarLocalizacao);
                linkLocalizacao.click();
            }

        } catch (TimeoutException e) {
            System.out.println("Janela de CEP não apareceu, seguindo com o teste.");
        }
    }
}