package tests;

import org.testng.annotations.Test;
import pages.HomePage;

public class BasicTest extends TestBase {

    @Test
    public void openSiteTest() {
        driver.get("https://natashadenona.com/en-gb/");
        System.out.println("Page title is: " + driver.getTitle());
    }

    @Test
    public void openCategoriesTest() {
        HomePage home = new HomePage(driver);
        home.open();

        home.openEyesCategory();
        driver.navigate().back();

        home.openLipsCategory();
        driver.navigate().back();

        home.openCheeksCategory();
    }

}