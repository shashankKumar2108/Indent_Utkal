package pages.deptindent;

import java.util.List;
import models.DeptIndentTestData.ItemSpec;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.PrimeNgHelper;
import utils.WaitUtils;

/**
 * Page object for Department Indent Approval (#/indent/department-indent/indent-approve
 * and #/indent/department-indent/approve-items).
 */
public class DeptIndentApprovalPage {

    private final WaitUtils wait;
    private final PrimeNgHelper primeNg;

    private final By listTable = By.cssSelector("p-table");
    private final By actionSplitButton = By.cssSelector("p-splitbutton[icon='pi pi-check']");
    private final By approveSubmitButton = By.xpath("//button[.//span[normalize-space()='Approve'] or normalize-space()='Approve']");

    public DeptIndentApprovalPage(WebDriver driver, WaitUtils wait) {
        this.wait = wait;
        this.primeNg = new PrimeNgHelper(driver, wait);
    }

    public void approveIndent(String indentNumber, List<ItemSpec> items) {
        primeNg.selectTableRowByText(listTable, indentNumber);
        // utkal-dev v2.4.4 enables "Edit" in Action menu to open approve-items; legacy/other roles may enable "Approve"
        primeNg.clickSplitButtonMenuItem(actionSplitButton, "Edit", "Approve");
        wait.waitForUrlContains("/approve-items");

        for (ItemSpec item : items) {
            if (item.getApprovedQty() <= 0) {
                continue;
            }
            By rowLocator = By.xpath("//p-table[.//*[contains(.,'Approved Qty')]]//tr[contains(.,'"
                    + item.getItemCode() + "') and .//input]");
            WebElement row = wait.waitForVisible(rowLocator);
            List<WebElement> qtyInputs = row.findElements(By.cssSelector("input:not([disabled])"));
            if (!qtyInputs.isEmpty()) {
                wait.typeIntoElement(qtyInputs.get(0), String.valueOf(item.getApprovedQty()));
            }
        }

        wait.click(approveSubmitButton);
        wait.waitForUrlContains("/indent-approve");
    }
}
