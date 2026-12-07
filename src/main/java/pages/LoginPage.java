package pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.WaitUtils;

/**
 * Page object for VistaMax Login screen (#/auth/login) supporting both v2.4.x (utkal-dev/prod) and legacy UI.
 */
public class LoginPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By passwordModeButton = By.cssSelector("button[label='Password']");
    private final By usernameInput = By.cssSelector("input#username, input[formcontrolname='username']");
    private final By passwordInput = By.cssSelector("input#password, input[formcontrolname='password']");
    private final By signInButton = By.cssSelector("button.sign-in[type='submit'], button[label='LOGIN']");
    private final By errorBanner = By.cssSelector("form div.text-red-500, .p-message-error");

    public LoginPage(WebDriver driver, WaitUtils wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void login(String username, String password) {
        List<WebElement> modeButtons = driver.findElements(passwordModeButton);
        if (!modeButtons.isEmpty() && modeButtons.get(0).isDisplayed()) {
            wait.click(passwordModeButton);
        }
        wait.type(usernameInput, username);
        wait.type(passwordInput, password);
        wait.click(signInButton);
        wait.waitForUrlContains("#/home");
    }

    public boolean isErrorDisplayed() {
        return !driver.findElements(errorBanner).isEmpty();
    }
}
