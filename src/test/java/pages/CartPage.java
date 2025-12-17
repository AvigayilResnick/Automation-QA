package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.CartItem;

import java.util.ArrayList;
import java.util.List;

/**
 * מייצג את עמוד עגלת הקניות
 */
public class CartPage {

    private WebDriver driver;

    // ❗ את ה-Selectors פה תתאימי לפי ה-Inspect אצלך בעגלה

    // כל שורת מוצר בעגלה
    private By cartRows = By.cssSelector("div.cart-item");

    // מתוך כל שורה: שם מוצר
    private By itemName = By.cssSelector(".cart-item__title");

    // מתוך כל שורה: מחיר ליחידה
    private By itemUnitPrice = By.cssSelector(".cart-item__price");

    // מתוך כל שורה: שדה כמות (input)
    private By itemQuantityInput = By.cssSelector("input.quantity-input");

    // מתוך כל שורה: מחיר כולל לשורה (אם מופיע)
    private By itemLineTotal = By.cssSelector(".cart-item__subtotal");

    // סכום כולל בעגלה (Total)
    private By cartTotal = By.cssSelector(".cart__footer .totals__value");

    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * משנה את הכמות של השורה הראשונה בעגלה
     */
    public void changeQuantityOfFirstItem(int quantity) {
        List<WebElement> rows = driver.findElements(cartRows);
        if (rows.isEmpty()) {
            throw new RuntimeException("No items in cart!");
        }

        WebElement firstRow = rows.get(0);
        WebElement qtyInput = firstRow.findElement(itemQuantityInput);

        qtyInput.clear();
        qtyInput.sendKeys(String.valueOf(quantity));

        // לפעמים צריך טריגר ל-Update (כמו TAB או לחיצה בחוץ) – תוסיפי לפי צורך
    }

    /**
     * קורא את כל הפריטים בעגלה ומחזיר רשימת CartItem
     */
    public List<CartItem> getCartItems() {
        List<CartItem> items = new ArrayList<>();
        List<WebElement> rows = driver.findElements(cartRows);

        for (WebElement row : rows) {
            String name = row.findElement(itemName).getText();

            String unitPriceText = row.findElement(itemUnitPrice).getText();
            double unitPrice = parsePrice(unitPriceText);

            WebElement qtyInput = row.findElement(itemQuantityInput);
            int quantity = Integer.parseInt(qtyInput.getAttribute("value"));

            String lineTotalText = row.findElement(itemLineTotal).getText();
            double lineTotal = parsePrice(lineTotalText);

            items.add(new CartItem(name, unitPrice, quantity));
        }

        return items;
    }

    /**
     * מחזיר את הסכום הכולל בעגלה (כפי שמוצג באתר)
     */
    public double getDisplayedTotal() {
        String totalText = driver.findElement(cartTotal).getText();
        return parsePrice(totalText);
    }

    /**
     * עוזר בפירוק מחיר מטקסט למספר
     * לדוגמה: "£45.00" → 45.00
     */
    private double parsePrice(String text) {
        // מסיר מטבע ורווחים
        String cleaned = text.replaceAll("[^0-9.,]", "").replace(",", ".");
        return Double.parseDouble(cleaned);
    }
}
