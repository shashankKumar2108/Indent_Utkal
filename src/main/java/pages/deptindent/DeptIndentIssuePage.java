package pages.deptindent;

import java.util.List;
import models.DeptIndentTestData.ItemSpec;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.PrimeNgHelper;
import utils.WaitUtils;

/**
 * Page object for Inventory Management -> Department Indent Issue
 * (#/IMS/dept-indent-dispense and #/IMS/dept-indent-dispense/dept-indent-issue-items).
 */
public class DeptIndentIssuePage {

    private final WebDriver driver;
    private final WaitUtils wait;
    private final PrimeNgHelper primeNg;

    private final By listTable = By.cssSelector("p-table");
    private final By actionSplitButton = By.cssSelector("p-splitbutton[icon='pi pi-check']");
    private final By globalCaret = By.cssSelector("app-topbar span.custom-button i.pi-caret-down");
    private final By indentSearchInput = By.cssSelector("lib-dep-inden-issue input[formcontrolname='indentNo']");
    private final By overlaySearchButton = By.xpath("//div[contains(@class,'p-overlaypanel')]//button[.//span[normalize-space()='Search'] or normalize-space()='Search']");
    private final By commitTransferButton = By.xpath("//button[.//span[normalize-space()='Commit Transfer'] or normalize-space()='Commit Transfer']");

    public DeptIndentIssuePage(WebDriver driver, WaitUtils wait) {
        this.driver = driver;
        this.wait = wait;
        this.primeNg = new PrimeNgHelper(driver, wait);
    }

    public void issueIndent(String indentNumber, List<ItemSpec> items) {
        String mainWindow = driver.getWindowHandle();
        primeNg.selectTableRowByText(listTable, indentNumber);

        primeNg.clickSplitButtonMenuItem(actionSplitButton, "Dispense", "Issue", "Edit");
        wait.waitForUrlContains("/dept-indent-issue-items");

        for (ItemSpec item : items) {
            By rowLocator = By.xpath("//p-table[.//*[contains(.,'Issue Qty')]]//tr[contains(.,'"
                    + item.getItemCode() + "') and .//input]");
            WebElement row = wait.waitForVisible(rowLocator);
            WebElement issueQtyInput = row.findElement(By.cssSelector("input:not([disabled])"));
            wait.typeIntoElement(issueQtyInput, String.valueOf(item.getIssueQty()));
        }

        wait.click(commitTransferButton);
        primeNg.closeExtraTabsAndSwitchBack(mainWindow);
        wait.getWait().until(d -> !d.getCurrentUrl().contains("/dept-indent-issue-items")
                && d.getCurrentUrl().endsWith("/dept-indent-dispense"));
    }

    private void filterByIndentNumberIfNeeded(String indentNumber) {
        wait.waitForVisible(listTable);
        if (driver.findElement(listTable).getText().contains(indentNumber)) {
            return;
        }
        if (!driver.findElements(globalCaret).isEmpty()) {
            wait.click(globalCaret);
            wait.type(indentSearchInput, indentNumber);
            wait.click(overlaySearchButton);
        }
    }
}
