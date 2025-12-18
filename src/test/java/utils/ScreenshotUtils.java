package utils;

import org.openqa.selenium.*;
import java.io.File;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotUtils {

    public static void takeViewportScreenshot(WebDriver driver, String name) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

            Path screenshotsDir = Paths.get("target", "screenshots");
            Files.createDirectories(screenshotsDir);

            Path destination = screenshotsDir
                    .resolve(name + "_" + timestamp + ".png");

            Files.copy(src.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

        } catch (Exception e) {
            throw new RuntimeException("Screenshot failed", e);
        }
    }
}
