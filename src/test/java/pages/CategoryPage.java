package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * מייצג דף קטגוריה (לדוגמה: Eyes / Lips / Cheeks)
 * כאן בוחרים מוצר מרשימת המוצרים.
 */
public class CategoryPage {

    private WebDriver driver;

    // לוקייטור לכל כרטיס מוצר בקטגוריה
    private By productCards = By.cssSelector("a.product__media__holder");

    public CategoryPage(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * בחירת המוצר הראשון ברשימה
     */
    public ProductPage openFirstProduct() {
        List<WebElement> products = driver.findElements(productCards);
        if (products.isEmpty()) {
            throw new RuntimeException("No products found in this category!");
        }

        products.get(0).click();
        return new ProductPage(driver);
    }
}