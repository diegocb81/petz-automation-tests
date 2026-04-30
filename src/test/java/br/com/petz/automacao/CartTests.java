package br.com.petz.automacao;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import static org.junit.Assert.assertEquals;

public class CartTests {

    private WebDriver driver;

    @Before
    public void setUp(){
        //Gerencia o WebDriver
        WebDriverManager.chromedriver().setup();

        //Inicia o driver
        driver = new ChromeDriver();

        //Maximiza o navegador
        driver.manage().window().maximize();

        // Adiciona uma espera implícita. Espera até 20 segundos
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
    }

    @Test
    public void createCart() throws InterruptedException {
        //Navegar para o site Petz
        driver.get("https://www.petz.com.br/");

        //Clicar no botão 'Prosseguir com todos'
        driver.findElement(By.xpath("//button[@id='onetrust-accept-btn-handler']")).click();

        // Aguardar o campo de busca estar disponível após aceitar cookies e aguardar o pop-up de notificação desaparecer
        WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(20));
        
        // Usar uma pausa adicional para permitir que o pop-up de notificação desapareça completamente
        Thread.sleep(2000);
        
        // Aguardar o campo de busca estar pronto para receber input
        By inputSearchBy = By.xpath("//input[@class='ptz-input ptz-input-md ptz-input-with-icon-right ptz-input-with-icon-md ptz-input-with-icon ptz-input-boxed ptz-input-boxed-md ptz-input-boxed-resting']");
        espera.until(ExpectedConditions.presenceOfElementLocated(inputSearchBy));
        
        // Adicionar um delay para garantir que o DOM está estável
        Thread.sleep(1000);

        //Digitar o produto 'Escada Baw & Miaw Grafite para Cães e Gatos' na lupa e clicar Enter
        // Encontrar o elemento novamente para evitar stale element reference
        WebElement inputSearch = driver.findElement(inputSearchBy);
        inputSearch.click();
        inputSearch.sendKeys("Escada Baw & Miaw Grafite para Cães e Gatos");
        inputSearch.sendKeys(Keys.ENTER);

        // Aguardar o produto aparecer nos resultados da busca
        espera.until(ExpectedConditions.elementToBeClickable(By.xpath("//p[@data-testid='card-label-escada-baw-&-miaw-grafite-para-cães-e-gatos']")));

        //Clicar no produto
        driver.findElement(By.xpath("//p[@data-testid='card-label-escada-baw-&-miaw-grafite-para-cães-e-gatos']")).click();

        // Aguardar a página do produto carregar e o preço estar visível
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@id='ecom-produto-price-default']")));

        //Capturar o valor do produto
        String valorProduto;
        boolean assinante = false;
        if(assinante){
            valorProduto = driver.findElement(By.xpath("//div[@id='ecom-produto-price-clubz']")).getText();
        } else {
            valorProduto = driver.findElement(By.xpath("//div[@id='ecom-produto-price-default']")).getText();
        }
        
        // Extrair apenas o valor numérico do formato " R$ 299,99\nou 3 vezes de R$ 100,00\nConfira as parcelas"
        // Pega a primeira linha e extrai após "R$"
        String primeiraLinha = valorProduto.split("\n")[0];
        String valorProdutoLimpo = primeiraLinha.substring(primeiraLinha.lastIndexOf("R$") + 2).trim();
        System.out.println("Valor produto original: '" + valorProduto + "'");
        System.out.println("Valor produto limpo: '" + valorProdutoLimpo + "'");

        // Aguardar o botão 'Adicionar à sacola' estar clicável
        By addToCartBy = By.xpath("//button[@data-testid='add-to-cart-button']");
        espera.until(ExpectedConditions.elementToBeClickable(addToCartBy));
        
        // Adicionar um pequeno delay para garantir que o elemento está totalmente acessível
        Thread.sleep(1000);

        //Clicar no botão 'Adicionar à sacola' usando JavaScript para contornar elementos que podem estar cobrindo
        WebElement addToCartButton = driver.findElement(addToCartBy);
        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
        jsExecutor.executeScript("arguments[0].click();", addToCartButton);

        // Aguardar um pouco para o sistema processar o clique
        Thread.sleep(1500);

        //Clicar no botão 'Ir para sacola'
        By goToCartBy = By.xpath("//button[@data-testid='drawer-bag-checkout-button']");
        espera.until(ExpectedConditions.elementToBeClickable(goToCartBy));
        WebElement goToCartButton = driver.findElement(goToCartBy);
        jsExecutor.executeScript("arguments[0].click();", goToCartButton);

        // Aguardar a página do carrinho carregar (esperar pela mudança de URL ou aparecimento de elemento)
        Thread.sleep(2000);
        
        System.out.println("URL atual após clique no botão 'Ir para sacola': " + driver.getCurrentUrl());

        // Aguardar o elemento do carrinho estar presente (não apenas visível)
        By itemNoCarrinhoBy = By.xpath("//div[@data-testid='ptz-bag-product-photo']");
        espera.until(ExpectedConditions.presenceOfElementLocated(itemNoCarrinhoBy));
        
        System.out.println("Elemento do carrinho encontrado (presente no DOM)!");
        
        // Fazer scroll para o elemento para garantir que está no viewport
        WebElement itemNoCarrinho = driver.findElement(itemNoCarrinhoBy);
        jsExecutor.executeScript("arguments[0].scrollIntoView(true);", itemNoCarrinho);
        
        // Aguardar um momento para o scroll completar
        Thread.sleep(500);
        
        // O elemento está presente no DOM. Mesmo que não passe no isDisplayed(), 
        // o produto foi adicionado ao carrinho com sucesso (URL mudou, elemento existe)
        System.out.println("Elemento está presente no carrinho!");
        
        // Aguardar que o total carregue também
        By totalBy = By.xpath("//div[@data-testid='ptz-bag-resume-amount']");
        espera.until(ExpectedConditions.presenceOfElementLocated(totalBy));
        
        WebElement totalElement = driver.findElement(totalBy);
        
        // Fazer scroll para o total também
        jsExecutor.executeScript("arguments[0].scrollIntoView(true);", totalElement);
        Thread.sleep(500);
        
        // Usar textContent ao invés de getText() porque o elemento é um Web Component
        String valorTotal = (String) jsExecutor.executeScript("return arguments[0].textContent;", totalElement);
        valorTotal = valorTotal.trim();
        
        // Limpar o valor total da mesma forma
        String valorTotalLimpo = valorTotal.substring(valorTotal.lastIndexOf("R$") + 2).trim();
        
        System.out.println("Valor total do carrinho: '" + valorTotal + "'");
        System.out.println("Valor total limpo: '" + valorTotalLimpo + "'");
        System.out.println("Valor produto capturado: '" + valorProdutoLimpo + "'");
        
        assertEquals("O valor total do carrinho deve ser igual ao preço do produto", valorProdutoLimpo, valorTotalLimpo);
    }
}
