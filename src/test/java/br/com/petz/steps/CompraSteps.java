package br.com.petz.steps;

import br.com.petz.core.DriverFactory;
import io.cucumber.java.pt.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Set;

public class CompraSteps {

    WebDriver driver = DriverFactory.getDriver();

    @Dado("que estou na página inicial da Petz")
    public void acessarPaginaInicial() {
        driver.get("https://www.petz.com.br");

        // Fecha pop-up de notificação, se existir
        try {
            WebElement popupFechar = driver.findElement(By.cssSelector(".popup-close, .notification-close"));
            if (popupFechar.isDisplayed()) {
                popupFechar.click();
            }
        } catch (NoSuchElementException ignored) {}

        // Aceita cookies, se botão estiver visível
        try {
            WebElement aceitarCookies = driver.findElement(By.cssSelector("button[data-testid='cookie-accept'], .btn-accept-cookies"));
            if (aceitarCookies.isDisplayed()) {
                aceitarCookies.click();
            }
        } catch (NoSuchElementException ignored) {}

        // Fecha abas extras, se houver
        String abaPrincipal = driver.getWindowHandle();
        Set<String> todasAsAbas = driver.getWindowHandles();

        for (String aba : todasAsAbas) {
            if (!aba.equals(abaPrincipal)) {
                driver.switchTo().window(aba);
                driver.close();
            }
        }

        driver.switchTo().window(abaPrincipal);
    }

    @Quando("eu busco por {string}")
    public void eu_busco_por(String termo) {
        WebElement campoBusca = driver.findElement(By.id("headerSearch"));
        campoBusca.sendKeys(termo);
        campoBusca.submit();
    }

    public void fecharBannerCookiesSePresente() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement botaoFechar = wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("onetrust-close-btn-container")
            ));
            botaoFechar.click();
        } catch (TimeoutException e) {
            // Banner não apareceu, segue o fluxo
        }
    }

    @Quando("seleciono o primeiro produto da lista")
    public void seleciono_o_primeiro_produto_da_lista() {
        fecharBannerCookiesSePresente(); // 👈 chama aqui
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement produto = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href*='escada-baw-e-miaw-grafite']")
        ));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", produto);
        produto.click();
    }

    @Quando("adiciono o produto ao carrinho")
    public void adiciono_o_produto_ao_carrinho() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        try {
            // (1) Se necessário, trocar para o iframe
            // driver.switchTo().frame("iframe-id");

            // (2) Localiza o botão
            WebElement botao = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("button[data-testid='ptz-button-adicionar-à-sacola']")
            ));

            // (3) Aguarda que overlays desapareçam
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".loader, .overlay, .modal")));

            // (4) Scroll até o botão
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", botao);

            // (5) Aguarda visibilidade e clique
            wait.until(ExpectedConditions.visibilityOf(botao));
            wait.until(ExpectedConditions.elementToBeClickable(botao));

            // (6) Clica via JavaScript
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", botao);

            // (7) Se usou iframe, volte para o contexto principal
            // driver.switchTo().defaultContent();

        } catch (Exception e) {
            System.out.println("❌ Falha ao clicar no botão 'Adicionar à sacola'.");
            e.printStackTrace();
            throw e;
        }
    }

    @Quando("vou para o carrinho")
    public void vou_para_o_carrinho() {
        WebElement iconeCarrinho = driver.findElement(By.id("cart-icon")); // ajuste o ID conforme necessário
        iconeCarrinho.click();
    }

    @Quando("clico em {string}")
    public void clico_em(String textoBotao) {
        WebElement botao = driver.findElement(By.xpath("//button[contains(text(),'" + textoBotao + "')]"));
        botao.click();
    }

    @Quando("preencho os dados de entrega e pagamento")
    public void preencho_os_dados_de_entrega_e_pagamento() {
        // Simulação de preenchimento — ajuste conforme os campos reais
        driver.findElement(By.id("cep")).sendKeys("88000000");
        driver.findElement(By.id("endereco")).sendKeys("Rua Teste, 123");
        driver.findElement(By.id("pagamento-cartao")).click();
    }

    @Quando("confirmo a compra")
    public void confirmo_a_compra() {
        driver.findElement(By.id("confirmar-pedido")).click();
    }

    @Então("vejo a mensagem {string}")
    public void vejo_a_mensagem(String mensagemEsperada) {
        WebElement mensagem = driver.findElement(By.xpath("//*[contains(text(),'" + mensagemEsperada + "')]"));
        assert mensagem.isDisplayed();
        driver.quit();
    }
}