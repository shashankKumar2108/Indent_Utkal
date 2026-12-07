package pages.deptindent;

import java.util.List;
import models.DeptIndentTestData.ItemSpec;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.PrimeNgHelper;
import utils.WaitUtils;

/**
 * Page object for Department Indent Accept (#/indent/department-indent/accept
 * and #/indent/department-indent/accept-items).
 */
public class DeptIndentAcceptPage {

    private final WebDriver driver;
    private final WaitUtils wait;
    private final PrimeNgHelper primeNg;

    private final By listTable = By.cssSelector("p-table");
    private final By actionSplitButton = By.cssSelector("p-splitbutton[icon='pi pi-check']");
    private final By acceptItemsButton = By.xpath("//button[.//span[normalize-space()='Accept Items'] or normalize-space()='Accept Items']");

    public DeptIndentAcceptPage(WebDriver driver, WaitUtils wait) {
        this.driver = driver;
        this.wait = wait;
        this.primeNg = new PrimeNgHelper(driver, wait);
    }

    /**
     * Accepts the pending dispense matching the Indent Number and returns the Dispense Number (e.g. UH/ID/...).
     */
    public String acceptPendingDispense(String indentNumber, List<ItemSpec> items) {
        WebElement row = primeNg.selectTableRowByText(listTable, indentNumber);
        String dispenseNumber = row.findElement(By.cssSelector("td:nth-child(1), th:nth-child(1)")).getText().trim().split("\\R")[0].trim();

        primeNg.clickSplitButtonMenuItem(actionSplitButton, "Edit");
        wait.waitForUrlContains("/accept-items");

        expandCollapsedRows();

        List<WebElement> receiveInputs = driver.findElements(
                By.cssSelector("p-table.custom-table input[type='number']:not([disabled]):not([readonly]), p-table input[type='number']:not([disabled]):not([readonly])"));
        for (int i = 0; i < items.size() && i < receiveInputs.size(); i++) {
            WebElement input = receiveInputs.get(i);
            int qty = items.get(i).getReceiveQty();
            if (qty > 0 && input.isDisplayed() && input.isEnabled()) {
                wait.typeIntoElement(input, String.valueOf(qty));
            }
        }

        wait.click(acceptItemsButton);
        wait.getWait().until(d -> !d.getCurrentUrl().contains("/accept-items")
                && d.getCurrentUrl().endsWith("/accept"));
        return dispenseNumber;
    }

    public String getAcceptStatus(String dispenseNumber) {
        WebElement row = primeNg.selectTableRowByText(listTable, dispenseNumber);
        List<WebElement> cells = row.findElements(By.cssSelector("td, th"));
        return cells.isEmpty() ? "" : cells.get(cells.size() - 1).getText().trim();
    }

    private void expandCollapsedRows() {
        List<WebElement> expanders = driver.findElements(By.cssSelector("p-table tbody tr a i.pi-chevron-right"));
        for (WebElement chevron : expanders) {
            if (chevron.isDisplayed()) {
                wait.scrollIntoView(chevron);
                chevron.click();
            }
        }
    }
}
