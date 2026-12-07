package tests;

import base.BaseTest;
import models.DeptIndentTestData;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.NavigationBar;
import pages.deptindent.DeptIndentAcceptPage;
import pages.deptindent.DeptIndentApprovalPage;
import pages.deptindent.DeptIndentIssuePage;
import pages.deptindent.DeptIndentRequestPage;
import pages.deptindent.DeptIndentReturnPage;
import pages.deptindent.DeptReturnAcceptancePage;
import utils.ConfigReader;
import utils.ExcelDataReader;

/**
 * Independent end-to-end test suite for Department Indent lifecycle driven by Excel/CSV data:
 * Indent (Raise -> Approve) -> Inventory -> Dept Indent Issue -> Indent Accept -> Optional Return & Return Acceptance.
 */
public class DepartmentIndentTest extends BaseTest {

    @DataProvider(name = "deptIndentData")
    public Object[][] deptIndentData() {
        return ExcelDataReader.loadDeptIndentData(
                ConfigReader.get("dept.indent.data.file"),
                ConfigReader.get("dept.indent.data.sheet")
        );
    }

    @Test(dataProvider = "deptIndentData")
    public void verifyDepartmentIndentEndToEndFlow(DeptIndentTestData data) {
        if (data.getUsername() == null || data.getUsername().isBlank()
                || data.getPassword() == null || data.getPassword().isBlank()) {
            throw new SkipException("Missing User id or Password in Excel/CSV row: " + data);
        }

        LoginPage loginPage = new LoginPage(driver, waitUtils);
        NavigationBar nav = new NavigationBar(driver, waitUtils);
        DeptIndentRequestPage requestPage = new DeptIndentRequestPage(driver, waitUtils);
        DeptIndentApprovalPage approvalPage = new DeptIndentApprovalPage(driver, waitUtils);
        DeptIndentIssuePage issuePage = new DeptIndentIssuePage(driver, waitUtils);
        DeptIndentAcceptPage acceptPage = new DeptIndentAcceptPage(driver, waitUtils);
        DeptIndentReturnPage returnPage = new DeptIndentReturnPage(driver, waitUtils);
        DeptReturnAcceptancePage returnAcceptPage = new DeptReturnAcceptancePage(driver, waitUtils);

        // 1. Login and navigate to Indent
        loginPage.login(data.getUsername(), data.getPassword());
        nav.openModule("Indent");

        // 2. Raise the Indent
        nav.openDeptIndentRequest();
        String indentNo = requestPage.createAndSubmitIndent(
                data.getIndentStore(),
                data.getSupplyStore(),
                data.getPriority(),
                data.getItems()
        );
        Assert.assertFalse(indentNo.isBlank(), "Indent number should be generated");

        // 3. Approve the Indent
        nav.openDeptIndentApproval();
        approvalPage.approveIndent(indentNo, data.getItems());

        // 4. Navigate to Inventory -> Dept Indent -> Department Indent Issue
        nav.openModule("Inventory");
        nav.openImsDeptIndentIssue();
        issuePage.issueIndent(indentNo, data.getItems());

        // 5. Navigate to Indent -> Indent Accept
        nav.openModule("Indent");
        nav.openDeptIndentAccept();
        String dispenseNo = acceptPage.acceptPendingDispense(indentNo, data.getItems());
        Assert.assertFalse(dispenseNo.isBlank(), "Dispense number should be captured");
        Assert.assertTrue(
                acceptPage.getAcceptStatus(dispenseNo).contains("RECEIVED"),
                "Expected RECEIVED status after Accept Items"
        );

        // 6. If return is required -> Indent Return & Return Acceptance
        if (data.isPerformReturn()) {
            nav.openDeptIndentReturn();
            String returnNo = returnPage.createReturn(
                    data.getIndentStore(),
                    data.getSupplyStore(),
                    dispenseNo,
                    data.getItems(),
                    data.getReturnReason()
            );
            Assert.assertFalse(returnNo.isBlank(), "Return number should be generated");

            nav.openModule("Inventory");
            nav.openImsDeptReturnAccept();
            returnAcceptPage.acceptReturn(returnNo);
            Assert.assertTrue(
                    returnAcceptPage.getReturnAcceptanceStatus(returnNo).contains("RETURNED"),
                    "Expected RETURNED status in IMS Return Acceptance"
            );

            nav.openModule("Indent");
            nav.openDeptIndentReturn();
            Assert.assertTrue(
                    returnPage.getReturnStatus(returnNo).contains("RETURNED"),
                    "Expected RETURNED status in Indent Return"
            );
        }
    }
}
