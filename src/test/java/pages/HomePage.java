package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import pages.CategoryPage;

public class HomePage {

    private WebDriver driver;
    private String baseUrl = "https://natashadenona.com/en-gb/";

    // לוקייטור לכפתור cookies
    private By acceptCookiesButton = By.cssSelector("button.cc-btn.cc-btn-decision.cc-allow");

    // לוקייטור לפופאפ שמסתיר (ראינו אותו קודם)
    private By promoPopup = By.cssSelector("div.limoniapps-col-info");


    // CSS Selectors (עדיין נעדכן אותם בהמשך לפי ה-IDים המדויקים שלך)
    private By eyesCategory = By.cssSelector("#listCollectionsItem--collection_GF4hyn");
    private By lipsCategory = By.cssSelector("#listCollectionsItem--collection_zV7BfN");
    private By cheeksCategory = By.cssSelector("#listCollectionsItem--collection_TfchtJ");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * פתיחת האתר
     */
    public void open() {
        driver.get(baseUrl);
    }

    /**
     * קבלת cookies אם הבאנר מופיע
     */
    public void acceptCookiesIfPresent() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(6));
        try {
            WebElement btn = wait.until(
                    ExpectedConditions.elementToBeClickable(acceptCookiesButton)
            );
            btn.click();
            Thread.sleep(400); // לפעמים האנימציה מונעת קליק מידי
        } catch (Exception e) {
            // אם לא מצא – מתעלמים
        }
    }

    /**
     * סגירת פופאפ שמסתיר כפתורים
     */
    public void closePromoIfPresent() {
        try {
            java.util.List<WebElement> list = driver.findElements(promoPopup);
            if (!list.isEmpty()) {
                ((JavascriptExecutor) driver)
                        .executeScript("arguments[0].style.display='none';", list.get(0));
            }
        } catch (Exception ignored) {}
    }

    /**
     * פונקציה משותפת לכל הקטגוריות
     */
    private void clickCategory(By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // מחכים שהאלמנט יופיע
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));

        // גוללים לאמצע המסך
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", element);

        // מחכים שיהיה לחיץ
        wait.until(ExpectedConditions.elementToBeClickable(element));

        // לוחצים
        element.click();
    }

    public CategoryPage openEyesCategory() {
        clickCategory(eyesCategory);
        return new CategoryPage(driver);
    }

    public CategoryPage openLipsCategory() {
        clickCategory(lipsCategory);
        return new CategoryPage(driver);
    }

    public CategoryPage openCheeksCategory() {
        clickCategory(cheeksCategory);
        return new CategoryPage(driver);
    }

   private By cartIcon = By.cssSelector("a[href*='cart']");
    private By cartDrawerRoot = By.cssSelector("div.cart-drawer__items");

    public CartDrawerPage openCartDrawer() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // אם ה-drawer כבר פתוח – פשוט מחזירים אותו
        if (!driver.findElements(cartDrawerRoot).isEmpty()) {
            return new CartDrawerPage(driver);
        }

        WebElement icon = wait.until(ExpectedConditions.elementToBeClickable(cartIcon));
        icon.click();

        return new CartDrawerPage(driver);
    }
//
//    public CartPage openCart() {
//        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//
//        // גלילה לראש הדף
//        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
//
//        WebElement cartBtn = wait.until(ExpectedConditions.elementToBeClickable(cartIcon));
//
//        // ניסיון ראשון ללחוץ
//        try {
//            cartBtn.click();
//        } catch (Exception e) {
//            // ניסיון שני: קליק דרך JS
//            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cartBtn);
//        }
//
//        return new CartPage(driver);
//    }

//    public CartPage openCart() {
//        // ניווט ישיר לעגלת הקניות
//        driver.get("https://natashadenona.com/en-gb/cart");
//        return new CartPage(driver);
//    }

//public CartPage openCart() {
//    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//
//    closePromoIfPresent();
//
//    WebElement cart = wait.until(ExpectedConditions.elementToBeClickable(cartIcon));
//    cart.click();
//
//    return new CartPage(driver);
//}

}