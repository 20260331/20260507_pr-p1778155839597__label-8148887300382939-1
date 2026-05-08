package com.example.app.service;

import com.example.app.entity.Person;
import com.example.app.repository.PersonRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Excel 导出数据一致性专项测试")
class ExcelExportConsistencyTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonService personService;

    private Workbook readWorkbook(byte[] data) throws IOException {
        return new XSSFWorkbook(new ByteArrayInputStream(data));
    }

    @Nested
    @DisplayName("Excel 表头一致性测试")
    class HeaderConsistencyTests {

        @Test
        @DisplayName("表头列数应为9列")
        void shouldHave9HeaderColumns() throws IOException {
            when(personRepository.findAll()).thenReturn(Collections.emptyList());

            byte[] result = personService.exportToExcel(null, null);
            try (Workbook wb = readWorkbook(result)) {
                Sheet sheet = wb.getSheet("人员信息");
                Row header = sheet.getRow(0);
                assertEquals(9, header.getPhysicalNumberOfCells());
            }
        }

        @Test
        @DisplayName("表头名称顺序应与定义一致")
        void shouldHaveCorrectHeaderOrder() throws IOException {
            when(personRepository.findAll()).thenReturn(Collections.emptyList());

            byte[] result = personService.exportToExcel(null, null);
            try (Workbook wb = readWorkbook(result)) {
                Sheet sheet = wb.getSheet("人员信息");
                Row header = sheet.getRow(0);

                String[] expectedHeaders = {"ID", "姓名", "性别", "身份证号", "查询次数", "种类", "基础资质", "测额倍率", "期望利率"};
                for (int i = 0; i < expectedHeaders.length; i++) {
                    assertEquals(expectedHeaders[i], header.getCell(i).getStringCellValue(),
                            "第" + i + "列表头不匹配");
                }
            }
        }

        @Test
        @DisplayName("表头样式应为粗体并有灰色背景")
        void shouldHaveBoldHeaderWithGrayBackground() throws IOException {
            when(personRepository.findAll()).thenReturn(Collections.emptyList());

            byte[] result = personService.exportToExcel(null, null);
            try (Workbook wb = readWorkbook(result)) {
                Sheet sheet = wb.getSheet("人员信息");
                Row header = sheet.getRow(0);
                CellStyle style = header.getCell(0).getCellStyle();
                assertNotNull(style);
                Font font = wb.getFontAt(style.getFontIndexAsInt());
                assertTrue(font.getBold());
                assertEquals(IndexedColors.GREY_25_PERCENT.getIndex(), style.getFillForegroundColor());
                assertEquals(FillPatternType.SOLID_FOREGROUND, style.getFillPattern());
            }
        }
    }

    @Nested
    @DisplayName("数据行数值精确性测试")
    class NumericPrecisionTests {

        @Test
        @DisplayName("baseQualification精确到2位小数")
        void shouldMaintainBaseQualification2DecimalPlaces() throws IOException {
            Person p = new Person(1L, "精度测试", "男", "110101199001011111",
                    "1", "A类", new BigDecimal("12345.67"), "1倍", new BigDecimal("0.0500"));
            when(personRepository.findAll()).thenReturn(List.of(p));

            byte[] result = personService.exportToExcel(null, null);
            try (Workbook wb = readWorkbook(result)) {
                Row row = wb.getSheet("人员信息").getRow(1);
                assertEquals(12345.67, row.getCell(6).getNumericCellValue(), 0.001);
            }
        }

        @Test
        @DisplayName("expectedRate精确到4位小数")
        void shouldMaintainExpectedRate4DecimalPlaces() throws IOException {
            Person p = new Person(1L, "利率精度", "男", "110101199001012222",
                    "1", "A类", BigDecimal.ONE, "1倍", new BigDecimal("0.0350"));
            when(personRepository.findAll()).thenReturn(List.of(p));

            byte[] result = personService.exportToExcel(null, null);
            try (Workbook wb = readWorkbook(result)) {
                Row row = wb.getSheet("人员信息").getRow(1);
                assertEquals(0.0350, row.getCell(8).getNumericCellValue(), 0.00001);
            }
        }

        @Test
        @DisplayName("BigDecimal极大值导出不丢失精度")
        void shouldNotLosePrecisionForLargeValues() throws IOException {
            BigDecimal largeBase = new BigDecimal("99999999999999.99");
            BigDecimal largeRate = new BigDecimal("9.9999");
            Person p = new Person(1L, "极大值", "男", "110101199001013333",
                    "1", "A类", largeBase, "1倍", largeRate);
            when(personRepository.findAll()).thenReturn(List.of(p));

            byte[] result = personService.exportToExcel(null, null);
            try (Workbook wb = readWorkbook(result)) {
                Row row = wb.getSheet("人员信息").getRow(1);
                assertEquals(largeBase.doubleValue(), row.getCell(6).getNumericCellValue(), 1.0);
                assertEquals(largeRate.doubleValue(), row.getCell(8).getNumericCellValue(), 0.0001);
            }
        }

        @Test
        @DisplayName("id为null时导出为0")
        void shouldExportNullIdAsZero() throws IOException {
            Person p = new Person(null, "空ID", "男", "110101199001014444",
                    "1", "A类", BigDecimal.ONE, "1倍", BigDecimal.ONE);
            when(personRepository.findAll()).thenReturn(List.of(p));

            byte[] result = personService.exportToExcel(null, null);
            try (Workbook wb = readWorkbook(result)) {
                Row row = wb.getSheet("人员信息").getRow(1);
                assertEquals(0, (long) row.getCell(0).getNumericCellValue());
            }
        }
    }

    @Nested
    @DisplayName("大量数据导出一致性测试")
    class BulkExportTests {

        @Test
        @DisplayName("导出100条数据行数正确")
        void shouldExport100RowsCorrectly() throws IOException {
            List<Person> persons = new ArrayList<>();
            for (int i = 1; i <= 100; i++) {
                persons.add(new Person((long) i, "用户" + i, i % 2 == 0 ? "男" : "女",
                        String.format("%018d", i), String.valueOf(i % 10),
                        "类别" + (i % 5), new BigDecimal(i * 1000),
                        (i % 3 + 1) + "倍", new BigDecimal("0.0" + (i % 10))));
            }
            when(personRepository.findAll()).thenReturn(persons);

            byte[] result = personService.exportToExcel(null, null);
            try (Workbook wb = readWorkbook(result)) {
                Sheet sheet = wb.getSheet("人员信息");
                assertEquals(101, sheet.getPhysicalNumberOfRows());

                assertEquals("用户1", sheet.getRow(1).getCell(1).getStringCellValue());
                assertEquals("用户100", sheet.getRow(100).getCell(1).getStringCellValue());
            }
        }

        @Test
        @DisplayName("导出数据与原始数据逐条比对一致")
        void shouldMatchOriginalDataExactly() throws IOException {
            Person p1 = new Person(1L, "甲", "男", "111111111111111111",
                    "1", "X类", new BigDecimal("11111.11"), "1倍", new BigDecimal("0.0111"));
            Person p2 = new Person(2L, "乙", "女", "222222222222222222",
                    "2", "Y类", new BigDecimal("22222.22"), "2倍", new BigDecimal("0.0222"));
            Person p3 = new Person(3L, "丙", "男", "333333333333333333",
                    "3", "Z类", new BigDecimal("33333.33"), "3倍", new BigDecimal("0.0333"));

            when(personRepository.findAll()).thenReturn(List.of(p1, p2, p3));

            byte[] result = personService.exportToExcel(null, null);
            try (Workbook wb = readWorkbook(result)) {
                Sheet sheet = wb.getSheet("人员信息");

                for (int i = 0; i < 3; i++) {
                    Row row = sheet.getRow(i + 1);
                    Person original = List.of(p1, p2, p3).get(i);

                    assertEquals(original.getId(), (long) row.getCell(0).getNumericCellValue());
                    assertEquals(original.getName(), row.getCell(1).getStringCellValue());
                    assertEquals(original.getGender(), row.getCell(2).getStringCellValue());
                    assertEquals(original.getIdCard(), row.getCell(3).getStringCellValue());
                    assertEquals(original.getQueryCount(), row.getCell(4).getStringCellValue());
                    assertEquals(original.getCategory(), row.getCell(5).getStringCellValue());
                    assertEquals(original.getBaseQualification().doubleValue(),
                            row.getCell(6).getNumericCellValue(), 0.01);
                    assertEquals(original.getCreditMultiplier(), row.getCell(7).getStringCellValue());
                    assertEquals(original.getExpectedRate().doubleValue(),
                            row.getCell(8).getNumericCellValue(), 0.0001);
                }
            }
        }
    }

    @Nested
    @DisplayName("过滤导出数据一致性测试")
    class FilteredExportTests {

        @Test
        @DisplayName("按name和category同时过滤导出")
        void shouldExportWithBothFilters() throws IOException {
            Person p = new Person(1L, "过滤测试", "男", "110101199001015555",
                    "1", "特殊类", BigDecimal.ONE, "1倍", BigDecimal.ONE);
            Page<Person> page = new PageImpl<>(List.of(p));
            when(personRepository.findByFilters(eq("过滤测试"), isNull(), eq("特殊类"), any(Pageable.class)))
                    .thenReturn(page);

            byte[] result = personService.exportToExcel("过滤测试", "特殊类");
            try (Workbook wb = readWorkbook(result)) {
                Sheet sheet = wb.getSheet("人员信息");
                assertEquals(2, sheet.getPhysicalNumberOfRows());
                assertEquals("过滤测试", sheet.getRow(1).getCell(1).getStringCellValue());
                assertEquals("特殊类", sheet.getRow(1).getCell(5).getStringCellValue());
            }
        }

        @Test
        @DisplayName("过滤后无匹配数据时仅输出表头")
        void shouldOutputOnlyHeaderWhenNoMatch() throws IOException {
            Page<Person> emptyPage = new PageImpl<>(Collections.emptyList());
            when(personRepository.findByFilters(eq("不存在"), isNull(), isNull(), any(Pageable.class)))
                    .thenReturn(emptyPage);

            byte[] result = personService.exportToExcel("不存在", null);
            try (Workbook wb = readWorkbook(result)) {
                Sheet sheet = wb.getSheet("人员信息");
                assertEquals(1, sheet.getPhysicalNumberOfRows());
                assertNotNull(sheet.getRow(0));
            }
        }
    }
}
