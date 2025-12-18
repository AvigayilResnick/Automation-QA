package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CybaverseContactPage;

public class CybaverseContactFormTest extends TestBase {

    // ערכים “בטוחים” ל-UK
    private static final String FN = "Avigayil";
    private static final String LN = "Test";
    private static final String EMAIL_VALID = "avigayil.test@proton.me";
    private static final String EMAIL_INVALID = "avigayil.test";
    private static final String PHONE_VALID = "07700900123";
    private static final String PHONE_INVALID = "abc123";
    private static final String COMPANY = "QA Automation";
    private static final String NAME_FIELD = "Test Name"; // השדה name=0-2/name
    private static final String PRODUCT = "Consultancy";
    private static final String MARKETING_NO = "No";

    @Test
    public void contactForm_shouldLoad() {
        CybaverseContactPage page = new CybaverseContactPage(driver);
        page.open();

        Assert.assertTrue(page.isLoaded(), "Contact form fields were not found / not loaded.");
    }

    @Test
    public void contactForm_shouldShowErrors_whenSubmitEmpty() {
        CybaverseContactPage page = new CybaverseContactPage(driver);
        page.open();

        page.clickSubmit();
        page.pauseForDemo(4000);

        Assert.assertTrue(page.hasAnyFieldErrors(),
                "Expected required field errors after submitting empty form.");
    }

    @Test
    public void contactForm_shouldShowEmailRequiredError_whenEmailMissing() {
        CybaverseContactPage page = new CybaverseContactPage(driver);
        page.open();

        page.fillAllExceptEmail(FN, LN, PHONE_VALID, COMPANY, NAME_FIELD, PRODUCT, MARKETING_NO);
        page.clickSubmit();
        page.pauseForDemo(3500);

        Assert.assertTrue(page.isEmailInvalid(), "Expected Email to be invalid when missing.");
    }

    @Test
    public void contactForm_shouldShowPhoneRequiredError_whenPhoneMissing() {
        CybaverseContactPage page = new CybaverseContactPage(driver);
        page.open();

        page.fillAllExceptPhone(FN, LN, EMAIL_VALID, COMPANY, NAME_FIELD, PRODUCT, MARKETING_NO);
        page.clickSubmit();
        page.pauseForDemo(3500);

        Assert.assertTrue(page.isPhoneInvalid(), "Expected Phone to be invalid when missing.");
    }

    @Test
    public void contactForm_shouldShowProductRequiredError_whenProductNotSelected() {
        CybaverseContactPage page = new CybaverseContactPage(driver);
        page.open();

        page.fillAllExceptMarketing(FN, LN, EMAIL_VALID, PHONE_VALID, COMPANY, NAME_FIELD, PRODUCT);
        page.clickSubmit();
        page.pauseForDemo(3500);

        Assert.assertTrue(page.hasProductOfInterestError(),
                "Expected Product of interest field error when not selected.");

    }

    @Test
    public void contactForm_shouldValidateEmailFormat() {
        CybaverseContactPage page = new CybaverseContactPage(driver);
        page.open();

        // קודם אימייל לא תקין
        page.fillRequiredFields(FN, LN, EMAIL_INVALID, PHONE_VALID, COMPANY, PRODUCT,
                "demo", MARKETING_NO);
        page.clickSubmit();
        page.pauseForDemo(3500);

        Assert.assertTrue(page.isEmailInvalid(), "Expected Email to be invalid with bad format.");

        // מתקנים לאימייל תקין
        page.fillRequiredFields(FN, LN, EMAIL_VALID, PHONE_VALID, COMPANY, PRODUCT,
                "demo", MARKETING_NO);

        Assert.assertFalse(page.isEmailInvalid(), "Expected Email to become valid after fixing.");
    }

    @Test
    public void contactForm_shouldValidatePhoneFormat() {
        CybaverseContactPage page = new CybaverseContactPage(driver);
        page.open();

        // קודם טלפון לא תקין
        page.fillRequiredFields(FN, LN, EMAIL_VALID, PHONE_INVALID, COMPANY, PRODUCT,
                "demo", MARKETING_NO);
        page.clickSubmit();
        page.pauseForDemo(3500);

        Assert.assertTrue(page.isPhoneInvalid(), "Expected Phone to be invalid with bad format.");

        // מתקנים לטלפון תקין
        page.fillRequiredFields(FN, LN, EMAIL_VALID, PHONE_VALID, COMPANY, PRODUCT,
                "demo", MARKETING_NO);

        Assert.assertFalse(page.isPhoneInvalid(), "Expected Phone to become valid after fixing.");
    }

    @Test
    public void contactForm_shouldAcceptValidInput_withoutFieldErrors() {
        CybaverseContactPage page = new CybaverseContactPage(driver);
        page.open();

        page.fillRequiredFields(FN, LN, EMAIL_VALID, PHONE_VALID, COMPANY, PRODUCT,
                "demo", MARKETING_NO);

        // לא שולחים באמת (לא Submit) – רק בודקים שאין שגיאות שדה
        Assert.assertFalse(page.hasAnyFieldErrors(),
                "There are still field errors after filling valid values.");
    }
}
