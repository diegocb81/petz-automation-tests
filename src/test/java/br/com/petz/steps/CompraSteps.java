package br.com.petz.steps;

import br.com.petz.core.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.pt.*;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.io.File;
import java.io.IOException;
import java.time.Duration;

public class CompraSteps {

    WebDriver driver = DriverFactory.getDriver();
    String valorProduto;
    String valorSacola;

    @Dado("que estou na página inicial da Petz")
    public void acessarPaginaInicial() {
        driver.get("https://www.petz.com.br");

        // Limpa interferências visuais
        limparInterferenciasVisuais();

        // Fecha abas extras, se houver
        String abaPrincipal = driver.getWindowHandle();
        for (String aba : driver.getWindowHandles()) {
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

    public void limparInterferenciasVisuais() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        // Aceita cookies, se visível
        try {
            WebElement aceitarCookies = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("button[data-testid='cookie-accept'], .btn-accept-cookies")
            ));
            aceitarCookies.click();
            System.out.println("✅ Cookies aceitos.");
        } catch (TimeoutException ignored) {
            System.out.println("⚠️ Nenhum banner de cookies visível.");
        }

        // Fecha pop-up de notificação, se visível
        try {
            WebElement popupFechar = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(".popup-close, .notification-close")
            ));
            popupFechar.click();
            System.out.println("✅ Pop-up de notificação fechado.");
        } catch (TimeoutException ignored) {
            System.out.println("⚠️ Nenhum pop-up de notificação visível.");
        }
    }

    @Quando("seleciono o primeiro produto da lista")
    public void seleciono_o_primeiro_produto_da_lista() {
        limparInterferenciasVisuais();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        try {
            WebElement produto = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("a[href*='escada-baw-e-miaw-grafite']")
            ));

            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", produto);
            produto.click();

            // ✅ Verifica se a página do produto foi carregada
            wait.until(ExpectedConditions.titleContains("Escada Baw & Miaw"));

            // ✅ Aguarda o preço aparecer para garantir que o DOM está pronto
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("p.ptz-card-price.ptz-card-price-showcase")
            ));

            System.out.println("✅ Produto selecionado com sucesso.");

        } catch (TimeoutException e) {
            System.out.println("❌ Falha ao selecionar o produto.");
            tirarScreenshot("erro_selecao_produto.png");
            throw e;
        }
    }

    @Quando("adiciono o produto ao carrinho")
    public void adiciono_o_produto_ao_carrinho() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        try {
            // Aguarda o preço aparecer e extrai o valor
            WebElement preco = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("p.ptz-card-price.ptz-card-price-showcase")
            ));
            valorProduto = preco.getText()
                    .replace("A partir de", "")
                    .replace("\u00a0", " ")
                    .replace("R$", "R$")
                    .trim();
            System.out.println("💰 Valor do produto: " + valorProduto);

            // Remove interferências visuais
            limparInterferenciasVisuais();

            // Aguarda sumir qualquer loader/modal
            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.cssSelector(".loader, .overlay, .modal")
            ));

            // Aguarda botão estar presente no DOM
            By botaoAdicionarSelector = By.cssSelector("button[data-testid='ptz-button-adicionar-à-sacola']");
            wait.until(ExpectedConditions.presenceOfElementLocated(botaoAdicionarSelector));

            // Aguarda visibilidade e clicabilidade
            WebElement botaoAdicionar = wait.until(ExpectedConditions.visibilityOfElementLocated(botaoAdicionarSelector));
            wait.until(ExpectedConditions.elementToBeClickable(botaoAdicionar));

            // Rola até o botão
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", botaoAdicionar);

            // Clica via JavaScript
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", botaoAdicionar);

            System.out.println("🛒 Produto adicionado ao carrinho com sucesso.");

        } catch (TimeoutException e) {
            System.out.println("❌ Timeout ao tentar adicionar o produto ao carrinho.");
            System.out.println("🔗 URL atual: " + driver.getCurrentUrl());
            System.out.println("📄 Título atual: " + driver.getTitle());
            tirarScreenshot("erro_adicionar_sacola.png");
            throw e;
        }
    }

    public void tirarScreenshot(String nomeArquivo) {
        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destino = new File("target/screenshots/" + nomeArquivo);
            FileUtils.copyFile(screenshot, destino);
            System.out.println("📸 Screenshot salvo em: " + destino.getAbsolutePath());
        } catch (IOException ex) {
            System.out.println("⚠️ Falha ao salvar screenshot.");
            ex.printStackTrace();
        }
    }

    @Quando("vou para o carrinho")
    public void vou_para_o_carrinho() {
        WebElement iconeCarrinho = driver.findElement(By.id("cart-icon")); // ajuste o ID conforme necessário
        iconeCarrinho.click();
    }

    @Então("o valor da sacola deve ser igual ao valor do produto")
    public void verificar_valor_da_sacola() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            WebElement precoSacola = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector(".cart-item-price") // ajuste conforme necessário
            ));
            valorSacola = precoSacola.getText().trim();
            System.out.println("🛒 Valor na sacola: " + valorSacola);

            if (valorProduto.equals(valorSacola)) {
                System.out.println("✅ Os valores estão corretos.");
            } else {
                throw new AssertionError("❌ Valor do produto (" + valorProduto + ") é diferente do valor na sacola (" + valorSacola + ")");
            }

        } catch (Exception e) {
            System.out.println("❌ Falha ao verificar valor da sacola.");
            e.printStackTrace();
            throw e;
        }
    }

    @After
    public void encerrarDriver() {
        driver.quit();
    }
}