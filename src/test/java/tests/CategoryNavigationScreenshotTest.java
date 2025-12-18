package tests;

import org.testng.annotations.Test;
import pages.HomePage;
import pages.CategoryPage;
import utils.ScreenshotUtils;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class CategoryNavigationScreenshotTest extends TestBase {

    @Test
    public void categoryNavigation_screenshotsBeforeAfter() {

        HomePage home = new HomePage(driver);

        home.open();
        home.acceptCookiesIfPresent();
        home.closePromoIfPresent();

        ScreenshotUtils.takeViewportScreenshot(driver, "before_click_category");

        // פעולה שגורמת לעבור דף:
        CategoryPage category = home.openEyesCategory();

        // מחכים שיהיה ברור שעברנו דף (URL השתנה + עוגן בדף)
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.not(
                        ExpectedConditions.urlToBe("https://natashadenona.com/en-gb/")
                ));

        category.waitForCategoryToLoad();

        ScreenshotUtils.takeViewportScreenshot(driver, "after_category_loaded");
    }
}
