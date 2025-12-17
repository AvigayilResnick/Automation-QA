package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

public class CheckoutReachTest extends TestBase {

    @Test
    public void shouldReachCheckoutPage() {
        HomePage home = new HomePage(driver);
        home.open();
        home.acceptCookiesIfPresent();

        CategoryPage eyes = home.openEyesCategory();
        ProductPage product = eyes.openFirstProduct();
        product.addToCart();

        CartDrawerPage drawer = new CartDrawerPage(driver);
        drawer.clickCheckout();

        //CheckoutFormPage checkout = new CheckoutFormPage(driver);
        //   checkout.waitForPage();

        //Assert.assertTrue(checkout.isLoaded(), "Checkout form did not load properly.");
        Assert.assertTrue(driver.getCurrentUrl().toLowerCase().contains("checkout")
                        || driver.getCurrentUrl().toLowerCase().contains("checkouts"),
                "Not on checkout URL. URL: " + driver.getCurrentUrl());
    }
}
