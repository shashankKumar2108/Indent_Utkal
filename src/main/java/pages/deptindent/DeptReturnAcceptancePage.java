package pages.deptindent;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.PrimeNgHelper;
import utils.WaitUtils;

/**
 * Page object for Inventory Management -> Department Return Acceptance
 * (#/IMS/dept-indent-return and #/IMS/dept-indent-return/department-indent-accept-items).
 */
public class DeptReturnAcceptancePage {

    private final WaitUtils wait;
    private final PrimeNgHelper primeNg;

    private final By listTable = By.cssSelector("p-table");
    private final By actionSplitButton = By.cssSelector("p-splitbutton[icon='pi pi-check']");
    private final By commitTransferButton = By.xpath("//button[.//span[normalize-space()='Commit Transfer'] or normalize-space()='Commit Transfer']");

    public DeptReturnAcceptancePage(WebDriver driver, WaitUtils wait) {
        this.wait = wait;
        this.primeNg = new PrimeNgHelper(driver, wait);
    }

    public void acceptReturn(String returnNumber) {
        primeNg.selectTableRowByText(listTable, returnNumber);
        primeNg.clickSplitButtonMenuItem(actionSplitButton, "Return");
        wait.waitForUrlContains("/department-indent-accept-items");

        wait.click(commitTransferButton);
        wait.getWait().until(d -> !d.getCurrentUrl().contains("/department-indent-accept-items")
                && d.getCurrentUrl().endsWith("/dept-indent-return"));
    }

    public String getReturnAcceptanceStatus(String returnNumber) {
        WebElement row = primeNg.selectTableRowByText(listTable, returnNumber);
        List<WebElement> cells = row.findElements(By.cssSelector("td, th"));
        return cells.isEmpty() ? "" : cells.get(cells.size() - 1).getText().trim();
    }
}
