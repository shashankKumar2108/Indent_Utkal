package pages.deptindent;

import java.util.List;
import models.DeptIndentTestData.ItemSpec;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.PrimeNgHelper;
import utils.WaitUtils;

/**
 * Page object for Department Indent Return (#/indent/department-indent/department-indent-return
 * and #/indent/department-indent/indent-return-items).
 */
public class DeptIndentReturnPage {

    private final WebDriver driver;
    private final WaitUtils wait;
    private final PrimeNgHelper primeNg;

    private final By listTable = By.cssSelector("p-table");
    private final By addNewButton = By.xpath("//button[contains(@class,'p-button-success') and .//span[normalize-space()='Add New']]");

    private final By typeDropdown = By.cssSelector("[formcontrolname='type']");
    private final By returningStoreDropdown = By.cssSelector("[formcontrolname='sourceLocation']");
    private final By acceptingStoreWidget = By.cssSelector("[formcontrolname='destinationLocation']");
    private final By selectIndentDropdown = By.cssSelector("[formcontrolname='indent']");
    private final By addItemPlusButton = By.cssSelector("button.p-button-success.p-button-icon-only");

    private final By dialogRoot = By.cssSelector("div.p-dialog");
    private final By modalSubmitButton = By.xpath("//div[contains(@class,'p-dialog')]//button[.//span[normalize-space()='Submit'] or normalize-space()='Submit']");
    private final By saveButton = By.xpath("//button[.//span[normalize-space()='Save'] or normalize-space()='Save']");

    public DeptIndentReturnPage(WebDriver driver, WaitUtils wait) {
        this.driver = driver;
        this.wait = wait;
        this.primeNg = new PrimeNgHelper(driver, wait);
    }

    /**
     * Creates a department indent return against an accepted Dispense Number and returns the Return Number (e.g. UH/DEPTRTN/...).
     */
    public String createReturn(
            String returningStore,
            String acceptingStore,
            String dispenseNumber,
            List<ItemSpec> items,
            String returnReason) {

        wait.click(addNewButton);
        wait.waitForUrlContains("/indent-return-items");

        primeNg.selectDropdownOrAutoComplete(typeDropdown, "Indent", false);
        primeNg.selectDropdownOrAutoComplete(returningStoreDropdown, returningStore, true);
        primeNg.selectDropdownOrAutoComplete(acceptingStoreWidget, acceptingStore, true);
        primeNg.selectDropdownOrAutoComplete(selectIndentDropdown, dispenseNumber, true);

        wait.click(addItemPlusButton);
        wait.waitForVisible(dialogRoot);

        for (ItemSpec item : items) {
            if (item.getReturnQty() <= 0) {
                continue;
            }
            String searchKey = (item.getItemName() != null && !item.getItemName().isBlank())
                    ? item.getItemName()
                    : item.getItemCode();
            By checkbox = By.xpath("//div[contains(@class,'p-dialog')]//tbody/tr[contains(normalize-space(),'"
                    + searchKey + "')]//div[contains(@class,'p-checkbox-box')]");
            wait.jsClick(checkbox);
        }

        wait.click(modalSubmitButton);
        wait.waitForInvisible(dialogRoot);

        // Indent Return table may leave Item Code blank and render cells as <th>, so match by itemName fallback itemCode
        for (ItemSpec item : items) {
            if (item.getReturnQty() <= 0) {
                continue;
            }
            String rowKey = (item.getItemName() != null && !item.getItemName().isBlank())
                    ? item.getItemName()
                    : item.getItemCode();
            By rowLocator = By.xpath("//p-table[.//*[contains(.,'Return Qty')]]//tr[contains(.,'"
                    + rowKey + "') and .//input]");
            WebElement row = wait.waitForVisible(rowLocator);

            WebElement qtyInput = row.findElement(By.cssSelector("input:not([disabled])"));
            wait.typeIntoElement(qtyInput, String.valueOf(item.getReturnQty()));

            WebElement reasonDropdown = row.findElement(By.cssSelector("p-dropdown"));
            primeNg.selectDropdownElement(reasonDropdown, returnReason, false);
        }

        wait.click(saveButton);
        wait.waitForUrlContains("/department-indent-return");

        return captureLatestReturnNumber(returningStore);
    }

    public String captureLatestReturnNumber(String returningStore) {
        wait.waitForVisible(listTable);
        return wait.getWait().until(d -> {
            List<WebElement> rows = d.findElements(By.cssSelector("p-table tbody tr"));
            for (WebElement row : rows) {
                if (row.getText().toLowerCase().contains(returningStore.toLowerCase())) {
                    String firstLine = row.findElement(By.cssSelector("td:nth-child(1), th:nth-child(1)"))
                            .getText().trim().split("\\R")[0].trim();
                    if (!firstLine.isEmpty()) {
                        return firstLine;
                    }
                }
            }
            return null;
        });
    }

    public String getReturnStatus(String returnNumber) {
        WebElement row = primeNg.selectTableRowByText(listTable, returnNumber);
        List<WebElement> cells = row.findElements(By.cssSelector("td, th"));
        return cells.isEmpty() ? "" : cells.get(cells.size() - 1).getText().trim();
    }
}
