package tests;

import org.testng.annotations.Test;
import pages.CategoryPage;
import pages.HomePage;
import pages.ProductPage;

public class AddSingleProductTest extends TestBase {

    @Test
    public void addProductFromEyesCategory() {
        HomePage home = new HomePage(driver);
        home.open();

        // מעבר לקטגוריית Eyes → חוזר CategoryPage
        CategoryPage eyesCategory = home.openEyesCategory();

        // בחירת מוצר ראשון בקטגוריה → חוזר ProductPage
        ProductPage productPage = eyesCategory.openFirstProduct();

        // הוספת המוצר לעגלה בכמות 1
        productPage.addToCart();

        // פה בהמשך נוסיף:
        // - מעבר לעגלה
        // - בדיקת שהמוצר בעגלה
    }
}