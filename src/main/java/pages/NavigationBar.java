package pages;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.WaitUtils;

/**
 * Shared navigation helper for VistaMax Home cards, Topbar App Switcher, and Sidebar links.
 */
public class NavigationBar {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By homeSearchInput = By.cssSelector("app-home input[type='text'], app-home input[type='search']");
    private final By showMoreButton = By.xpath("//app-home//button[contains(normalize-space(),'Show more')]");
    private final By appSwitcherTrigger = By.cssSelector("app-topbar ul.layout-topbar-items li a i.pi-th-large");
    private final By appSearchInput = By.cssSelector("input#appSerach");

    public NavigationBar(WebDriver driver, WaitUtils wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /**
     * Opens a module ("Indent" or "Inventory") from #/home or via the topbar app switcher.
     */
    public void openModule(String moduleName) {
        if (driver.getCurrentUrl().contains("#/home")) {
            wait.waitForVisible(By.cssSelector("app-home div.card"));

            By cardLocator = By.xpath("//app-home//div[contains(@class,'card')][.//*[normalize-space()='" + moduleName + "']]");
            if (driver.findElements(cardLocator).isEmpty()) {
                List<WebElement> showMore = driver.findElements(showMoreButton);
                if (!showMore.isEmpty()) {
                    wait.scrollIntoView(showMore.get(0));
                    wait.jsClick(showMore.get(0));
                }
            }

            wait.waitForVisible(cardLocator);
            wait.click(cardLocator);
            wait.getWait().until(d -> !d.getCurrentUrl().contains("#/home"));
            wait.waitForVisible(By.cssSelector("app-sidebar a[href^='#/']"));
            wait.getWait().until(d -> d.getCurrentUrl().split("/").length >= 6);
            return;
        }

        wait.click(appSwitcherTrigger);
        wait.type(appSearchInput, moduleName);
        By switcherItem = By.xpath("//div[contains(@class,'layout-topbar-action-item')][.//*[normalize-space()='" + moduleName + "']]");
        wait.click(switcherItem);
        wait.waitForVisible(By.cssSelector("app-sidebar a[href^='#/']"));
        wait.getWait().until(d -> d.getCurrentUrl().split("/").length >= 5);
    }

    public void navigateToHashRoute(String hashRoute) {
        String current = driver.getCurrentUrl();
        URI uri = URI.create(current);
        String target = uri.getScheme() + "://" + uri.getAuthority() + "/#" + hashRoute;
        driver.navigate().to(target);
        wait.waitForUrlContains(hashRoute);
    }

    public void openDeptIndentRequest() {
        clickSidebarOrNavigate("a[href='#/indent/department-indent/dept-request']", "/indent/department-indent/dept-request", "Department Indent");
    }

    public void openDeptIndentApproval() {
        clickSidebarOrNavigate("a[href='#/indent/department-indent/indent-approve']", "/indent/department-indent/indent-approve", "Approve");
    }

    public void openDeptIndentAccept() {
        clickSidebarOrNavigate("a[href='#/indent/department-indent/accept']", "/indent/department-indent/accept", "Accept");
    }

    public void openDeptIndentReturn() {
        clickSidebarOrNavigate("a[href='#/indent/department-indent/department-indent-return']", "/indent/department-indent/department-indent-return", "Return");
    }

    public void openImsDeptIndentIssue() {
        clickSidebarOrNavigate("a[href='#/IMS/dept-indent-dispense']", "/IMS/dept-indent-dispense", "Department Indent Issue");
    }

    public void openImsDeptReturnAccept() {
        clickSidebarOrNavigate("a[href='#/IMS/dept-indent-return']", "/IMS/dept-indent-return", "Department Return Accept");
    }

    private void clickSidebarOrNavigate(String cssSelector, String hashRoute, String expectedBreadcrumbText) {
        List<WebElement> sidebars = driver.findElements(By.cssSelector("app-sidebar"));
        if (!sidebars.isEmpty()) {
            new Actions(driver).moveToElement(sidebars.get(0)).perform();
            try {
                new WebDriverWait(driver, Duration.ofSeconds(3))
                        .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-sidebar input[placeholder='Search Menus']")));
            } catch (TimeoutException ignored) {
                // Sidebar already pinned or search box absent
            }
        }

        List<WebElement> links = driver.findElements(By.cssSelector(cssSelector));
        if (links.isEmpty() || !links.get(0).isDisplayed()) {
            // In Inventory Management, "Department Indent" is a collapsible parent group
            List<WebElement> deptGroups = driver.findElements(By.xpath("//app-sidebar//a[.//span[normalize-space()='Department Indent']]"));
            if (!deptGroups.isEmpty()) {
                wait.scrollIntoView(deptGroups.get(0));
                wait.jsClick(deptGroups.get(0));
                links = driver.findElements(By.cssSelector(cssSelector));
            }
        }

        if (!links.isEmpty() && links.get(0).isDisplayed()) {
            WebElement targetLink = links.get(0);
            wait.scrollIntoView(targetLink);
            new Actions(driver).moveToElement(targetLink).click().perform();
            try {
                new WebDriverWait(driver, Duration.ofSeconds(6))
                        .until(ExpectedConditions.urlContains(hashRoute));
            } catch (TimeoutException ignored) {
                wait.jsClick(targetLink);
                try {
                    new WebDriverWait(driver, Duration.ofSeconds(4))
                            .until(ExpectedConditions.urlContains(hashRoute));
                } catch (TimeoutException ignoredAgain) {
                    navigateToHashRoute(hashRoute);
                }
            }
        } else {
            navigateToHashRoute(hashRoute);
        }

        By breadcrumbMatch = By.xpath(
                "//app-topbar//*[contains(normalize-space(),'" + expectedBreadcrumbText + "')]"
                + " | //div[contains(@class,'layout-content')]//*[self::h1 or self::h2 or self::h3 or self::h4 or self::h5 or self::span or self::div][contains(normalize-space(),'"
                + expectedBreadcrumbText + "')]");
        wait.waitForVisible(breadcrumbMatch);
    }
}
