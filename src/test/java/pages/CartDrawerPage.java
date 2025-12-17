package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.CartItem;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * מייצג את ה-CART DRAWER (העגלה הצדדית).
 * כאן נעשה:
 *  - שינוי כמות
 *  - קריאת פריטים (שם, מחיר, כמות)
 *  - קריאת סכום כולל
 */
public class CartDrawerPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // כל השורות בעגלה הצדדית
    private By cartDrawerRoot = By.cssSelector("div.cart-drawer__items");
    private By cartItemRows   = By.cssSelector("div.cart-drawer__items div.cart__item");

    // בתוך שורת מוצר אחת:
    // שם המוצר
    private By itemNameInRow      = By.cssSelector("div.cart__item__content");
    // תא כמות (input number)
    private By quantityInputInRow = By.cssSelector("input.cart__item__quantity-field[name='updates[]']");
    // מחיר (תתאימי אם צריך לפי ה-HTML אצלך)
    private By itemPriceInRow     = By.cssSelector("p.cart__item__price");

    private By checkoutButton = By.cssSelector("button.cart__checkout:not([disabled])");

    // סכום כולל בתחתית ה-drawer (Total £133.40)
    // אם אצלך זה אלמנט אחר – פשוט תעדכני את ה-CSS פה.
    By totalAmount = By.cssSelector(
            "[data-la-dn-shortcode-offer='TOTAL'] .money"
            );
    // כפתור X לסגירת ה-drawer (אם תרצי להשתמש)
    private By closeButton = By.cssSelector("button[class*='cart-drawer__close'], button[aria-label='Close cart'], .cart-drawer__close");

    public CartDrawerPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        // מחכים שה-drawer באמת פתוח
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartDrawerRoot));
    }

    /**
     * שינוי כמות של הפריט הראשון בעגלה הצדדית
     */
    public void changeQuantityOfFirstItem(int quantity) {
        List<WebElement> rows =
                wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(cartItemRows));

        if (rows.isEmpty()) {
            throw new RuntimeException("No items in cart drawer!");
        }

        WebElement firstRow = rows.get(0);
        WebElement qtyInput = firstRow.findElement(quantityInputInRow);

        WebElement plusBtn = firstRow.findElement(
                By.cssSelector("button.cart__item__quantity-plus")
        );

        // נקרא את הכמות הנוכחית
        int currentQty = Integer.parseInt(qtyInput.getAttribute("value"));

        // נגדיל עד שנגיע לכמות שרצינו
        while (currentQty < quantity) {
            plusBtn.click();

            // נחכה שהvalue יתעדכן (שלא נעשה לולאה מהר מדי)
            int prev = currentQty;
            currentQty = wait.until(driver -> {
                String val = qtyInput.getAttribute("value");
                try {
                    int q = Integer.parseInt(val);
                    return (q != prev) ? q : null;
                } catch (NumberFormatException e) {
                    return null;
                }
            });
        }

        // אם את רוצה, אפשר גם לבדוק שלא עברנו בטעות:
        if (currentQty != quantity) {
            throw new RuntimeException("Quantity did not reach desired value! current=" + currentQty);
        }
    }

    /**
     * קריאת כל הפריטים שב-drawer:
     * שם, מחיר יחידה, כמות
     */
    public List<CartItem> getCartItems() {
        // נעשה כמה ניסיונות אם יש StaleElement
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                // קודם כל לוודא שה-drawer פתוח
                wait.until(ExpectedConditions.visibilityOfElementLocated(cartDrawerRoot));

                // נוותר על visibilityOfAllElements (שמשתמש ב-isDisplayed על אלמנטים ישנים)
                List<WebElement> rows =
                        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(cartItemRows));

                if (rows.isEmpty()) {
                    throw new RuntimeException("No items in cart drawer!");
                }

                List<CartItem> items = new ArrayList<>();

                for (WebElement row : rows) {

                    String name = row.findElement(itemNameInRow).getText().trim();

                    WebElement priceElement = row.findElement(itemPriceInRow);
                    String priceText = priceElement.getText().trim();
                    double unitPrice = parsePrice(priceText);

                    WebElement qtyInput = row.findElement(quantityInputInRow);
                    int quantity = Integer.parseInt(qtyInput.getAttribute("value"));

                    items.add(new CartItem(name, unitPrice, quantity));
                }

                // אם הגענו עד כאן בלי חריגה – מחזירים
                return items;

            } catch (StaleElementReferenceException e) {
                System.out.println("WARN: StaleElement in getCartItems, retry " + (attempt + 1));
                // נעשה ניסיון נוסף – ה-loop יחזור וימצא מחדש את האלמנטים
                try {
                    Thread.sleep(300); // הפסקה קטנה כדי שה-DOM יסיים להתעדכן
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        throw new RuntimeException("Failed to read cart items due to stale elements");
    }

    /**
     * קריאת ה-Total שמופיע בתחתית ה-drawer
     */
    public double getDisplayedTotal() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(300));
        WebElement totalElement =
                wait.until(ExpectedConditions.visibilityOfElementLocated(totalAmount));

        String totalText = totalElement.getText().trim();
        return parsePrice(totalText);
    }

    /**
     * סגירת ה-drawer (אם צריך להמשיך לגלוש באתר)
     */
    public void close() {
        List<WebElement> buttons = driver.findElements(closeButton);
        if (!buttons.isEmpty()) {
            buttons.get(0).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(cartDrawerRoot));
        }
    }

    /**
     * המרה מטקסט כמו "£23.80" למספר double
     */
    private double parsePrice(String text) {
        String numeric = text.replaceAll("[^0-9.]", "");
        if (numeric.isEmpty()) {
            return 0.0;
        }
        return Double.parseDouble(numeric);
    }
    public int getItemCount() {
        List<WebElement> rows =
                wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(cartItemRows));
        return rows.size();
    }

    public void clickCheckout() {
        wait.until(ExpectedConditions.elementToBeClickable(checkoutButton)).click();
    }

}