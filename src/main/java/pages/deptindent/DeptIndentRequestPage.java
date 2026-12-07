package pages.deptindent;

import java.time.Duration;
import java.util.List;
import models.DeptIndentTestData.ItemSpec;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PrimeNgHelper;
import utils.WaitUtils;

/**
 * Page object for Department Indent Request list (#/indent/department-indent/dept-request)
 * and New Department Request form (#/indent/department-indent/new-department-request).
 */
public class DeptIndentRequestPage {

    private final WebDriver driver;
    private final WaitUtils wait;
    private final PrimeNgHelper primeNg;

    private final By addNewButton = By.xpath("//app-department-request//button[contains(@class,'p-button-success') and .//span[normalize-space()='Add New']]");
    private final By listTable = By.cssSelector("app-department-request p-table, p-table");

    private final By indentStoreDropdown = By.cssSelector("[formcontrolname='destinationLocation']");
    private final By supplyStoreWidget = By.cssSelector("[formcontrolname='sourceLocation']");
    private final By priorityDropdown = By.cssSelector("[formcontrolname='priority']");
    private final By addItemsButton = By.cssSelector("button[label='Add Items']");

    private final By dialogRoot = By.cssSelector("div.p-dialog");
    private final By itemCodeFilterInput = By.xpath("//div[contains(@class,'p-dialog')]//label[contains(normalize-space(),'Item Code')]/following::input[1]");
    private final By modalSearchButton = By.xpath("//div[contains(@class,'p-dialog')]//button[.//span[normalize-space()='Search'] or normalize-space()='Search']");
    private final By modalClearButton = By.xpath("//div[contains(@class,'p-dialog')]//button[.//span[normalize-space()='Clear'] or normalize-space()='Clear']");
    private final By modalSubmitButton = By.xpath("//div[contains(@class,'p-dialog')]//div[contains(@class,'p-dialog-footer')]//button[.//span[normalize-space()='Submit'] or normalize-space()='Submit']");

    private final By saveAndSubmitButton = By.xpath("//button[.//span[normalize-space()='Save & Submit'] or normalize-space()='Save & Submit']");

    public DeptIndentRequestPage(WebDriver driver, WaitUtils wait) {
        this.driver = driver;
        this.wait = wait;
        this.primeNg = new PrimeNgHelper(driver, wait);
    }

    public String createAndSubmitIndent(String indentStore, String supplyStore, String priority, List<ItemSpec> items) {
        wait.click(addNewButton);
        wait.waitForUrlContains("/new-department-request");

        primeNg.selectDropdownOrAutoComplete(indentStoreDropdown, indentStore, true);
        primeNg.selectDropdownOrAutoComplete(supplyStoreWidget, supplyStore, true);
        primeNg.selectDropdownOrAutoComplete(priorityDropdown, priority, false);

        wait.click(addItemsButton);
        wait.waitForVisible(dialogRoot);

        for (int i = 0; i < items.size(); i++) {
            ItemSpec item = items.get(i);
            if (i > 0 && !driver.findElements(modalClearButton).isEmpty()) {
                wait.click(modalClearButton);
            }
            wait.waitForVisible(By.cssSelector("div.p-dialog tbody tr"));
            String preDialogText = driver.findElement(dialogRoot).getText();
            int preCount = driver.findElements(By.cssSelector("div.p-dialog tbody tr")).size();

            wait.type(itemCodeFilterInput, item.getItemCode());
            wait.click(modalSearchButton);

            try {
                new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> {
                    int nowCount = d.findElements(By.cssSelector("div.p-dialog tbody tr")).size();
                    String nowText = d.findElement(dialogRoot).getText();
                    return nowCount != preCount || !nowText.equals(preDialogText);
                });
            } catch (Exception ignored) {
                // Single-page dataset already matched
            }

            By checkboxLocator = By.xpath(
                    "//div[contains(@class,'p-dialog')]//tbody/tr[.//*[normalize-space()='" + item.getItemCode()
                    + "']]//div[contains(@class,'p-checkbox-box')]");
            WebElement box = wait.waitForClickable(checkboxLocator);
            String hl = box.getAttribute("data-p-highlight");
            if (!"true".equalsIgnoreCase(hl)) {
                box.click();
            }
            wait.getWait().until(d -> {
                WebElement b = d.findElement(checkboxLocator);
                return "true".equalsIgnoreCase(b.getAttribute("data-p-highlight"))
                        || (b.getAttribute("class") != null && b.getAttribute("class").contains("p-highlight"));
            });
        }

        wait.click(modalSubmitButton);
        wait.waitForInvisible(dialogRoot);

        List<WebElement> warnToasts = driver.findElements(By.cssSelector("p-toast .p-toast-message-warn, p-toast .p-toast-message-error"));
        if (!warnToasts.isEmpty() && warnToasts.get(0).isDisplayed()) {
            throw new IllegalStateException("Add Items blocked by application toast: " + warnToasts.get(0).getText().trim());
        }

        for (ItemSpec item : items) {
            By rowLocator = By.xpath("//p-table[.//*[contains(.,'Indent Qty')]]//tr[contains(.,'"
                    + item.getItemCode() + "') and .//input]");
            WebElement row = wait.waitForVisible(rowLocator);

            List<WebElement> cells = row.findElements(By.cssSelector("td, th"));
            if (cells.size() > 1) {
                item.setItemName(cells.get(1).getText().trim());
            }

            WebElement qtyInput = row.findElement(By.cssSelector("input:not([disabled])"));
            wait.typeIntoElement(qtyInput, String.valueOf(item.getIndentQty()));
        }

        wait.click(saveAndSubmitButton);
        wait.waitForUrlContains("/dept-request");

        return captureLatestIndentNumber(indentStore);
    }

    public String captureLatestIndentNumber(String indentStore) {
        wait.waitForVisible(listTable);
        return wait.getWait().until(d -> {
            List<WebElement> rows = d.findElements(By.cssSelector("p-table tbody tr"));
            for (WebElement row : rows) {
                if (row.getText().toLowerCase().contains(indentStore.toLowerCase())) {
                    WebElement firstCell = row.findElement(By.cssSelector("td:nth-child(1), th:nth-child(1)"));
                    String firstLine = firstCell.getText().trim().split("\\R")[0].trim();
                    if (!firstLine.isEmpty()) {
                        return firstLine;
                    }
                }
            }
            return null;
        });
    }
}
