package utils;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Helper for PrimeNG widgets (p-dropdown, p-autocomplete, p-splitbutton, p-table, dialogs, tabs).
 */
public class PrimeNgHelper {

    private final WebDriver driver;
    private final WaitUtils wait;

    private static final By DROPDOWN_PANEL = By.cssSelector("div.p-dropdown-panel");
    private static final By DROPDOWN_FILTER = By.cssSelector("div.p-dropdown-panel input.p-dropdown-filter");
    private static final By DROPDOWN_ITEMS = By.cssSelector("div.p-dropdown-panel li.p-dropdown-item");

    private static final By AUTOCOMPLETE_ITEMS = By.cssSelector("div.p-autocomplete-panel li.p-autocomplete-item");
    private static final By TIERED_MENU_ITEMS = By.cssSelector("div.p-tieredmenu-overlay li.p-menuitem:not(.p-disabled) a.p-menuitem-link");

    public PrimeNgHelper(WebDriver driver, WaitUtils wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /**
     * Automatically selects from either a PrimeNG p-dropdown or p-autocomplete based on tag name.
     */
    public void selectDropdownOrAutoComplete(By locator, String optionText, boolean useFilter) {
        WebElement el = wait.waitForVisible(locator);
        if ("p-autocomplete".equalsIgnoreCase(el.getTagName())) {
            selectAutoComplete(locator, optionText);
        } else {
            selectDropdown(locator, optionText, useFilter);
        }
    }

    /**
     * Selects an option inside a PrimeNG p-dropdown by visible text (exact match preferred, then contains).
     */
    public void selectDropdown(By dropdownLocator, String optionText, boolean useFilter) {
        WebElement dropdown = wait.waitForVisible(dropdownLocator);
        selectDropdownElement(dropdown, optionText, useFilter);
    }

    public void selectDropdownElement(WebElement dropdownElement, String optionText) {
        selectDropdownElement(dropdownElement, optionText, true);
    }

    public void selectDropdownElement(WebElement dropdownElement, String optionText, boolean useFilter) {
        wait.scrollIntoView(dropdownElement);
        WebElement trigger = dropdownElement.findElement(By.cssSelector(".p-dropdown-trigger, .p-dropdown-label"));
        trigger.click();
        wait.waitForVisible(DROPDOWN_PANEL);

        if (useFilter && !driver.findElements(DROPDOWN_FILTER).isEmpty()) {
            wait.type(DROPDOWN_FILTER, optionText);
        }

        List<WebElement> items = wait.waitForAllVisible(DROPDOWN_ITEMS);
        String target = optionText.trim();
        for (WebElement item : items) {
            if (item.getText().trim().equalsIgnoreCase(target)) {
                wait.scrollIntoView(item);
                item.click();
                return;
            }
        }
        for (WebElement item : items) {
            if (item.getText().trim().toLowerCase().contains(target.toLowerCase())) {
                wait.scrollIntoView(item);
                item.click();
                return;
            }
        }
        throw new IllegalStateException("Dropdown option not found: " + optionText);
    }

    /**
     * Types into a PrimeNG p-autocomplete and picks the matching item.
     */
    public void selectAutoComplete(By autoCompleteLocator, String text) {
        WebElement container = wait.waitForVisible(autoCompleteLocator);
        wait.scrollIntoView(container);
        WebElement input = container.findElement(By.cssSelector("input.p-autocomplete-input"));
        wait.typeIntoElement(input, text);

        List<WebElement> items = wait.waitForAllVisible(AUTOCOMPLETE_ITEMS);
        String target = text.trim();
        for (WebElement item : items) {
            if (item.getText().trim().equalsIgnoreCase(target)) {
                wait.scrollIntoView(item);
                item.click();
                return;
            }
        }
        for (WebElement item : items) {
            if (item.getText().trim().toLowerCase().contains(target.toLowerCase())) {
                wait.scrollIntoView(item);
                item.click();
                return;
            }
        }
        throw new IllegalStateException("AutoComplete option not found: " + text);
    }

    /**
     * Clicks a row in a PrimeNG p-table whose visible text contains the target identifier.
     */
    public WebElement selectTableRowByText(By tableLocator, String text) {
        wait.waitForVisible(tableLocator);
        WebElement matched = wait.getWait().until(d -> {
            WebElement table = d.findElement(tableLocator);
            List<WebElement> rows = table.findElements(By.cssSelector("tbody tr"));
            if (rows.isEmpty()) {
                rows = table.findElements(By.cssSelector("thead tr:not(:first-child)"));
            }
            for (WebElement row : rows) {
                if (row.getText().contains(text)) {
                    return row;
                }
            }
            return null;
        });
        wait.scrollIntoView(matched);
        matched.click();
        return matched;
    }

    /**
     * Opens the Action p-splitbutton menu and clicks the first enabled menu item matching any candidate label.
     */
    public void clickSplitButtonMenuItem(By splitButtonLocator, String... candidateLabels) {
        WebElement splitButton = wait.waitForVisible(splitButtonLocator);
        wait.scrollIntoView(splitButton);
        WebElement menuToggle = splitButton.findElement(By.cssSelector("button.p-splitbutton-menubutton"));
        menuToggle.click();

        List<WebElement> menuItems = wait.waitForAllVisible(TIERED_MENU_ITEMS);
        for (String candidate : candidateLabels) {
            for (WebElement item : menuItems) {
                if (item.getText().trim().equalsIgnoreCase(candidate.trim())) {
                    item.click();
                    return;
                }
            }
        }
        throw new IllegalStateException("Enabled splitbutton menu item not found: " + String.join(", ", candidateLabels));
    }

    /**
     * Closes any newly opened PDF/print tabs (e.g. blob: URLs) and switches focus back to the main tab.
     */
    public void closeExtraTabsAndSwitchBack(String mainHandle) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> d.getWindowHandles().size() > 1);
        } catch (Exception ignored) {
            // No extra tab opened
        }
        Set<String> handles = driver.getWindowHandles();
        for (String handle : handles) {
            if (!handle.equals(mainHandle)) {
                driver.switchTo().window(handle);
                driver.close();
            }
        }
        driver.switchTo().window(mainHandle);
    }

    public void closeDialog() {
        wait.click(By.cssSelector("div.p-dialog button.p-dialog-header-close"));
    }
}
