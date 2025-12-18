package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.List;

public class CybaverseContactPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public static final String URL = "https://www.cybaverse.co.uk/contact";

    // טופס HubSpot בדרך כלל
    private final By form = By.cssSelector("form");

    // fields by name (יותר יציב מ-id)
    private final By firstName = By.cssSelector("input[name='firstname']");
    private final By lastName  = By.cssSelector("input[name='lastname']");
    private final By email     = By.cssSelector("input[name='email']");
    private final By phone     = By.cssSelector("input[name='phone']");
    private final By company   = By.cssSelector("input[name='0-2/name']");
    private final By jobTitle  = By.cssSelector("input[name='jobtitle']");
    private final By productOfInterest = By.cssSelector("select[name='product_of_interest']");
    private final By message   = By.cssSelector("textarea[name='message']");
    private final By marketingOptIn = By.cssSelector("select[name='marketing_opt_in']");

    // locator ל-X שסגרת
    private final By chatCloseBtn = By.cssSelector("button[data-test-id='ai-welcome-msg-close-button']");

    private final By submitBtn = By.cssSelector("input.hs-button.primary.large[type='submit']");

    // HubSpot error lists (ליד כל שדה)
    private final By fieldErrorMsgs = By.cssSelector("ul.hs-error-msgs");

    // recaptcha container (אם מופיע)
    private final By recaptchaBlock = By.cssSelector(".hs_recaptcha, .hs-recaptcha");

    public CybaverseContactPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void open() {
        driver.get(URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(form));
        closeChatIfPresent();
        closeOverlaysIfAny();
    }

    /** סוגר פופאפים נפוצים (צ'אט/קוקיז) בלי להיכשל אם לא קיים */
    public void closeOverlaysIfAny() {
        // Cookie banners נפוצים
        clickIfPresent(By.id("onetrust-accept-btn-handler"));
        clickIfPresent(By.cssSelector("button#acceptCookies"));

        // כפתור X כללי (צ'אט/ווידג'ט). שמרתי גנרי כדי שלא תיתקעי.
        clickIfPresent(By.cssSelector("button[aria-label='Close']"));
        clickIfPresent(By.cssSelector("button[title='Close']"));
        clickIfPresent(By.cssSelector("button[class*='close']"));
    }

    public boolean isLoaded() {
        return isPresent(firstName) && isPresent(lastName) && isPresent(email)
                && isPresent(phone) && isPresent(productOfInterest)
                && isPresent(message) && isPresent(marketingOptIn)
                && isPresent(submitBtn);
    }

    public void clickSubmit() {
        closeChatIfPresent();

        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(submitBtn));
        scrollIntoView(btn);

        btn = wait.until(ExpectedConditions.elementToBeClickable(submitBtn));
        try {
            btn.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }
    }

    public void fillRequiredFields(String fn, String ln, String mail, String phoneVal,
                                   String companyVal, String productValue, String msg,
                                   String marketingValue) {

        type(firstName, fn);
        type(lastName, ln);
        type(email, mail);
        type(phone, phoneVal);

        // company לפעמים required באתר שלך – מילאתי תמיד כדי להיות בטוחה
        if (isPresent(company)) type(company, companyVal);

        // selects
        selectByValueOrVisibleText(productOfInterest, productValue);
        type(message, msg);
        selectByValueOrVisibleText(marketingOptIn, marketingValue);
        driver.findElement(By.tagName("body")).click();
    }

    public void fillAllExceptEmail(String fn, String ln, String phoneVal,
                                   String companyVal, String nameVal,
                                   String productValue, String marketingValue) {

        type(firstName, fn);
        type(lastName, ln);
        type(phone, phoneVal);
        if (isPresent(company)) type(company, companyVal);

        selectByValueOrVisibleText(productOfInterest, productValue);
        selectByValueOrVisibleText(marketingOptIn, marketingValue);
    }

    public void fillAllExceptPhone(String fn, String ln, String mail,
                                   String companyVal, String nameVal,
                                   String productValue, String marketingValue) {

        type(firstName, fn);
        type(lastName, ln);
        type(email, mail);
        if (isPresent(company)) type(company, companyVal);

        selectByValueOrVisibleText(productOfInterest, productValue);
        selectByValueOrVisibleText(marketingOptIn, marketingValue);
    }

    public void fillAllExceptMarketing(String fn, String ln, String mail, String phoneVal,
                                     String companyVal, String nameVal,
                                     String productValue) {

        type(firstName, fn);
        type(lastName, ln);
        type(email, mail);
        type(phone, phoneVal);
        if (isPresent(company)) type(company, companyVal);

        selectByValueOrVisibleText(productOfInterest, productValue);
    }


    public boolean hasAnyFieldErrors() {
        return driver.findElements(fieldErrorMsgs)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public boolean hasRecaptchaBlockOnDom() {
        return !driver.findElements(recaptchaBlock).isEmpty();
    }

    private void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

        // קודם לסגור overlays (ליתר ביטחון) לפני כל הקלדה
        closeOverlaysIfAny();

        // לגלול למקום בטוח + לחכות שיהיה clickable
        scrollIntoView(el);
        el = wait.until(ExpectedConditions.elementToBeClickable(locator));

        try {
            // ניסיון קליק רגיל
            el.click();
        } catch (ElementClickInterceptedException e) {
            // fallback: קליק עם JS
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }

        el.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        el.sendKeys(text);
        el.sendKeys(Keys.TAB); // blur/validation
    }


    private void selectByValueOrVisibleText(By selectLocator, String valueOrText) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(selectLocator));
        scrollIntoView(el);
        Select select = new Select(el);
        try {
            select.selectByValue(valueOrText);
        } catch (NoSuchElementException e) {
            select.selectByVisibleText(valueOrText);
        }
    }

    private void clickIfPresent(By locator) {
        try {
            WebElement el = driver.findElement(locator);
            if (el.isDisplayed() && el.isEnabled()) {
                scrollIntoView(el);
                el.click();
            }
        } catch (NoSuchElementException ignored) { }
        catch (ElementClickInterceptedException ignored) { }
    }

    private boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    private void scrollIntoView(WebElement el) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", el);
    }

    public void closeChatIfPresent() {
        try {
            List<WebElement> btns = driver.findElements(chatCloseBtn);
            if (!btns.isEmpty() && btns.get(0).isDisplayed()) {
                btns.get(0).click();
                // אם את רוצה עוד יותר יציב:
                wait.until(ExpectedConditions.invisibilityOfElementLocated(chatCloseBtn));
            }
        } catch (Exception ignored) {}
    }
    private final By invalidInputs = By.cssSelector(".hs-input.invalid, input[aria-invalid='true'], select[aria-invalid='true'], textarea[aria-invalid='true']");

    public void printInvalidFields() {
        var els = driver.findElements(invalidInputs);
        System.out.println("Invalid fields count: " + els.size());
        for (WebElement el : els) {
            String name = el.getAttribute("name");
            String id = el.getAttribute("id");
            String aria = el.getAttribute("aria-invalid");
            String val = el.getAttribute("value");
            System.out.println("INVALID -> name=" + name + " id=" + id + " aria-invalid=" + aria + " value=" + val);
        }
    }
    private boolean isInvalid(By locator) {
        WebElement el = driver.findElement(locator);
        String cls = el.getAttribute("class");
        return cls != null && cls.contains("invalid");
    }

    public boolean isEmailInvalid() { return isInvalid(email); }
    public boolean isPhoneInvalid() { return isInvalid(phone); }
    public boolean isProductInvalid() { return isInvalid(productOfInterest); }

    public void waitEmailAndPhoneValid() {
        wait.until(d -> !isInvalid(email));
        wait.until(d -> !isInvalid(phone));
    }

    public void pauseForDemo(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public boolean hasProductOfInterestError() {
        By error = By.cssSelector(
                "select[name='marketing_opt_in']" +
                        " , select[name='marketing_opt_in']"
        );
        // ניגשים להורה הקרוב דרך JS ואז מחפשים שם hs-error-msgs
        WebElement sel = driver.findElement(marketingOptIn);
        WebElement field = (WebElement) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].closest('.hs-form-field')", sel);

        return !field.findElements(By.cssSelector("ul.hs-error-msgs li")).isEmpty();
    }



}
