package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;
import utils.CartItem;
import utils.ExcelWriter;

import java.util.List;

public class ShoppingCartTest extends TestBase {

    @Test
    public void cartFlowWithThreeCategories() {
        HomePage home = new HomePage(driver);
        home.open();
        home.acceptCookiesIfPresent();   // אם כבר יש לך פונקציה כזו
        int expectedCount = 0;

        // 1) מוצר מקטגוריית Eyes
        CategoryPage eyesCategory = home.openEyesCategory();
        ProductPage eyesProduct = eyesCategory.openFirstProduct();
        eyesProduct.addToCart();
        expectedCount++;

        // ה-drawer נפתח -> נסגור אותו ונחזור ל-Home
        CartDrawerPage drawer = new CartDrawerPage(driver);
        int actual = drawer.getItemCount();

        if (actual != expectedCount) {
            System.out.println("WARNING: Item count mismatch! Expected: "
                    + expectedCount + ", but found: " + actual);
        } else {
            System.out.println("SUCCESS: Drawer contains expected count: " + actual);
        }
        drawer.close();
        driver.navigate().back(); // חזרה לקטגוריה
        driver.navigate().back(); // חזרה ל-Home

        // 2) מוצר מקטגוריית Lips
        CategoryPage lipsCategory = home.openLipsCategory();
        ProductPage lipsProduct = lipsCategory.openFirstProduct();
        lipsProduct.addToCart();
        expectedCount++;

        drawer = new CartDrawerPage(driver);
        actual = drawer.getItemCount();

        if (actual != expectedCount) {
            System.out.println("WARNING: Item count mismatch! Expected: "
                    + expectedCount + ", but found: " + actual);
        } else {
            System.out.println("SUCCESS: Drawer contains expected count: " + actual);
        }
        drawer.close();
        driver.navigate().back();
        driver.navigate().back();

        // 3) מוצר מקטגוריית Cheeks
        CategoryPage cheeksCategory = home.openCheeksCategory();
        ProductPage cheeksProduct = cheeksCategory.openFirstProduct();
        cheeksProduct.addToCart();

        // עכשיו ה-drawer כבר פתוח אחרי ההוספה השלישית
        CartDrawerPage cartDrawer = new CartDrawerPage(driver);

        // אחד הפריטים בכמות 2
        cartDrawer.changeQuantityOfFirstItem(2);

        // קוראות את כל הפריטים
        List<CartItem> items = cartDrawer.getCartItems();

        // מחשבות Expected Total
        double expectedTotal = 0;
        for (CartItem item : items) {
            expectedTotal += item.getUnitPrice() * item.getQuantity();
        }

        // קוראות את הסכום שמוצג ב-drawer
        double actualTotal = cartDrawer.getDisplayedTotal();

        // השוואה
        Assert.assertEquals(actualTotal, expectedTotal, 0.01,
                "Total price in cart drawer does not match calculated value!");

        // כתיבה לאקסל
        ExcelWriter.writeCartResult(
                items,
                expectedTotal,
                actualTotal,
                "cart-result.xlsx"
        );
    }
}

//package tests;
//
//import org.testng.Assert;
//import org.testng.annotations.Test;
//import pages.CartPage;
//import pages.CategoryPage;
//import pages.HomePage;
//import pages.ProductPage;
//import utils.CartItem;
//import utils.ExcelWriter;
//
//import java.util.List;
//
//public class ShoppingCartTest extends TestBase {
//
//    @Test
//    public void cartFlowWithThreeCategories() {
//        HomePage home = new HomePage(driver);
//        home.open();
//
//        // קבלת cookies
//        home.acceptCookiesIfPresent();
//
//        // סגירת פופאפ אם יש
//        home.closePromoIfPresent();
//
//        // 1) מוצר מקטגוריית Eyes
//        CategoryPage eyesCategory = home.openEyesCategory();
//        ProductPage eyesProduct = eyesCategory.openFirstProduct();
//        eyesProduct.addToCart();
//
//        // חזרה לדף הבית (תתאימי איך אצלך – חזור אחורה או Logo)
//        driver.navigate().back();
//        driver.navigate().back();
//
//        // 2) מוצר מקטגוריית Lips
//        CategoryPage lipsCategory = home.openLipsCategory();
//        ProductPage lipsProduct = lipsCategory.openFirstProduct();
//        lipsProduct.addToCart();
//
//        driver.navigate().back();
//        driver.navigate().back();
//
//        // 3) מוצר מקטגוריית Cheeks
//        CategoryPage cheeksCategory = home.openCheeksCategory();
//        ProductPage cheeksProduct = cheeksCategory.openFirstProduct();
//        cheeksProduct.addToCart();
//
//
//        CartPage cartPage = home.openCart();
//        try {
//            Thread.sleep(5000);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//        System.out.println("URL in cart: " + driver.getCurrentUrl());
//
//        // אחד הפריטים צריך להיות בכמות 2:
//        cartPage.changeQuantityOfFirstItem(2);
//
//        // קוראים את כל הפריטים
//        List<CartItem> items = cartPage.getCartItems();
//
//        // מחשבים Expected Total
//        double expectedTotal = 0;
//        for (CartItem item : items) {
//            expectedTotal += item.getUnitPrice() * item.getQuantity();
//        }
//
//        // קוראים את הסכום שמוצג באתר
//        double actualTotal = cartPage.getDisplayedTotal();
//
//        // בדיקה אוטומטית
//        Assert.assertEquals(actualTotal, expectedTotal, 0.01,
//                "Total price in cart does not match calculated value!");
//
//        // כתיבה לאקסל
//        ExcelWriter.writeCartResult(
//                items,
//                expectedTotal,
//                actualTotal,
//                "cart-result.xlsx"
//        );
//    }
//}