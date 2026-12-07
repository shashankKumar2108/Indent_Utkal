package pages.deptindent;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.PrimeNgHelper;
import utils.WaitUtils;

/**
 * Page object for IMS -> Reports -> Current Stock Report (#/IMS/inventory-report).
 */
public class CurrentStockReportPage {

    private final WebDriver driver;
    private final WaitUtils wait;
    private final PrimeNgHelper primeNg;

    private final By locationAutoComplete = By.cssSelector("p-autocomplete[formcontrolname='SourceLocation']");
    private final By itemCodeInput = By.cssSelector("input[formcontrolname='ItemCode']");
    private final By searchButton = By.cssSelector("button#Search");
    private final By clearButton = By.cssSelector("button[label='Clear']");
    private final By reportTable = By.cssSelector("p-table table");
    private final By dialogRoot = By.cssSelector("div.p-dialog");
    private final By ledgerSearchButton = By.cssSelector("div.p-dialog button#Search");

    public CurrentStockReportPage(WebDriver driver, WaitUtils wait) {
        this.driver = driver;
        this.wait = wait;
        this.primeNg = new PrimeNgHelper(driver, wait);
    }

    public void searchByLocationAndItemCode(String location, String itemCode) {
        if (!driver.findElements(clearButton).isEmpty()) {
            wait.click(clearButton);
        }
        primeNg.selectAutoComplete(locationAutoComplete, location);
        wait.type(itemCodeInput, itemCode);
        wait.click(searchButton);
        wait.waitForVisible(reportTable);
    }

    public int getCurrentBalance(String itemCode) {
        WebElement row = findItemRow(itemCode);
        List<WebElement> cells = row.findElements(By.cssSelector("td"));
        String balanceText = cells.get(4).getText().trim();
        return Integer.parseInt(balanceText.replaceAll("[^0-9-]", ""));
    }

    public int getBatchModalRowCount(String itemCode) {
        WebElement row = findItemRow(itemCode);
        row.findElement(By.xpath(".//button[contains(@class,'p-button-link') and normalize-space()='Batch']")).click();
        wait.waitForVisible(dialogRoot);
        int count = driver.findElements(By.cssSelector("div.p-dialog p-table tbody tr")).size();
        primeNg.closeDialog();
        wait.waitForInvisible(dialogRoot);
        return count;
    }

    public boolean verifyLedgerContainsTransactionType(String itemCode, String expectedType) {
        WebElement row = findItemRow(itemCode);
        row.findElement(By.xpath(".//button[contains(@class,'p-button-link') and normalize-space()='Ledger']")).click();
        wait.waitForVisible(dialogRoot);
        if (!driver.findElements(ledgerSearchButton).isEmpty()) {
            wait.click(ledgerSearchButton);
        }
        String modalText = wait.waitForVisible(dialogRoot).getText();
        boolean matched = modalText.contains(expectedType);
        primeNg.closeDialog();
        wait.waitForInvisible(dialogRoot);
        return matched;
    }

    private WebElement findItemRow(String itemCode) {
        By rowLocator = By.xpath("//p-table//tbody/tr[td[contains(normalize-space(),'" + itemCode + "')]]");
        return wait.waitForVisible(rowLocator);
    }
}
