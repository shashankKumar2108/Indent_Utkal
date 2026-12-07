package utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Captures browser screenshots on test failures into test-output/screenshots.
 */
public final class ScreenshotUtils {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() {
    }

    public static Path capture(WebDriver driver, String testName) {
        if (driver == null) {
            return null;
        }
        try {
            Path dir = Paths.get("test-output", "screenshots");
            Files.createDirectories(dir);
            String fileName = testName + "_" + LocalDateTime.now().format(FORMATTER) + ".png";
            Path target = dir.resolve(fileName);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(src, target.toFile());
            return target;
        } catch (IOException e) {
            return null;
        }
    }
}
