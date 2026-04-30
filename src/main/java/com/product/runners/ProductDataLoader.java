package com.product.runners;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
//import org.springframework.stereotype.Component;

import com.product.entity.Product;
import com.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;

//@Component
@RequiredArgsConstructor
public class ProductDataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;

	@Override
	public void run(String... args) throws Exception {
		if (productRepository.count() > 0) {
			System.out.println("Data already loaded");
			return;
		}

		InputStream is = new ClassPathResource("product_data_350.xlsx").getInputStream();
		Workbook workbook = WorkbookFactory.create(is);
		Sheet sheet = workbook.getSheetAt(0);

		List<Product> products = new ArrayList<>();

		for (int i = 1; i <= sheet.getLastRowNum(); i++) { // skip header
			Row row = sheet.getRow(i);

			Product p = Product.builder().name(getString(row.getCell(1))).description(getString(row.getCell(2)))
					.brand(getString(row.getCell(3))).catagory(getString(row.getCell(4))) // match fixed field
					.stock((int) row.getCell(5).getNumericCellValue())
					.price(BigDecimal.valueOf(row.getCell(6).getNumericCellValue()))
					.isActive(row.getCell(7).getBooleanCellValue()).createdAt(getDate(row.getCell(8)))
					.updateAt(getDate(row.getCell(9))).build();

			products.add(p);
		}

		productRepository.saveAll(products);

		System.out.println("✅ Loaded " + products.size() + " products");
		workbook.close();
	}

	private String getString(Cell cell) {
		return cell != null ? cell.getStringCellValue() : null;
	}

	private LocalDateTime getDate(Cell cell) {
	    if (cell == null) return null;

	    try {
	        if (cell.getCellType() == CellType.NUMERIC) {
	            return cell.getDateCellValue()
	                    .toInstant()
	                    .atZone(ZoneId.systemDefault())
	                    .toLocalDateTime();
	        } else if (cell.getCellType() == CellType.STRING) {
	            String dateStr = cell.getStringCellValue();
	            return LocalDateTime.parse(dateStr.replace(" ", "T"));
	        }
	    } catch (Exception e) {
	        System.out.println("Invalid date format: " + cell);
	    }

	    return null;
	}

}
