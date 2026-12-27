package io.github.logeshlodi.testng.basics;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Data-driven testing from an Excel sheet ({@code src/test/resources/testdata/logins.xlsx}) with
 * Apache POI. The first row holds column names; each later row becomes one test run.
 *
 * <p>{@link DataFormatter} reads every cell as the text you see in Excel, so a number like 1 is not
 * read back as "1.0". Teams often prefer CSV or JSON for test data because it diffs well in git;
 * Excel helps when testers outside the team maintain the data.
 */
public class ExcelDataProviderTest {

	@DataProvider(name = "excelLogins")
	public Object[][] excelLogins() throws Exception {
		List<Object[]> rows = new ArrayList<>();
		DataFormatter formatter = new DataFormatter();
		try (InputStream excelFile = getClass().getResourceAsStream("/testdata/logins.xlsx");
				Workbook workbook = new XSSFWorkbook(excelFile)) {
			Sheet sheet = workbook.getSheet("logins");
			for (Row row : sheet) {
				if (row.getRowNum() == 0) {
					continue; // header row
				}
				rows.add(new Object[] {
						formatter.formatCellValue(row.getCell(0)),
						formatter.formatCellValue(row.getCell(1)),
						Boolean.parseBoolean(formatter.formatCellValue(row.getCell(2))) });
			}
		}
		return rows.toArray(new Object[0][]);
	}

	@Test(dataProvider = "excelLogins")
	public void rowsAreReadFromExcel(String email, String password, boolean valid) {
		assertThat(email).contains("@");
		assertThat(password.equals("secret-demo")).isEqualTo(valid);
	}
}
