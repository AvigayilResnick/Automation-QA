package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ProductPage {

    private WebDriver driver;

    // לוקייטור לכפתור Add to Cart
    private By addToCartButton = By.cssSelector("button[name='add']");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * הוספת המוצר לעגלה
     */
    public void addToCart() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // 1) מחכים שהכפתור יהיה ב-DOM
        WebElement addBtn = wait.until(
                ExpectedConditions.presenceOfElementLocated(addToCartButton)
        );

        // 2) גוללים כך שהוא יופיע במרכז המסך
        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", addBtn);

        // 3) מחכים שהכפתור באמת לחיץ (שקוף, לא מכוסה, לא זז…)
        wait.until(ExpectedConditions.elementToBeClickable(addBtn));

        // 4) לוחצים
        addBtn.click();
    }
}