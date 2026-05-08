package com.example.app.service;

import com.example.app.dto.PageResponse;
import com.example.app.dto.PersonDTO;
import com.example.app.entity.Person;
import com.example.app.repository.PersonRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PersonService 单元测试")
class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonService personService;

    private Person samplePerson;
    private PersonDTO sampleDTO;

    @BeforeEach
    void setUp() {
        samplePerson = new Person(
                1L, "张三", "男", "110101199001011234",
                "3", "A类", new BigDecimal("50000.00"),
                "2倍", new BigDecimal("0.0350")
        );
        sampleDTO = new PersonDTO(
                1L, "张三", "男", "110101199001011234",
                "3", "A类", new BigDecimal("50000.00"),
                "2倍", new BigDecimal("0.0350")
        );
    }

    @Nested
    @DisplayName("getPersonById 测试")
    class GetPersonByIdTests {

        @Test
        @DisplayName("正常查询 - 返回正确的DTO")
        void shouldReturnPersonWhenIdExists() {
            when(personRepository.findById(1L)).thenReturn(Optional.of(samplePerson));

            PersonDTO result = personService.getPersonById(1L);

            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertEquals("张三", result.getName());
            assertEquals("男", result.getGender());
            assertEquals("110101199001011234", result.getIdCard());
            assertEquals("3", result.getQueryCount());
            assertEquals("A类", result.getCategory());
            assertEquals(new BigDecimal("50000.00"), result.getBaseQualification());
            assertEquals("2倍", result.getCreditMultiplier());
            assertEquals(new BigDecimal("0.0350"), result.getExpectedRate());
        }

        @Test
        @DisplayName("边界条件 - 查询不存在的ID应抛出异常")
        void shouldThrowWhenIdNotFound() {
            when(personRepository.findById(999L)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> personService.getPersonById(999L));
            assertTrue(exception.getMessage().contains("Person not found"));
        }

        @Test
        @DisplayName("边界条件 - 查询ID为null的记录应抛出异常")
        void shouldThrowWhenIdIsNull() {
            when(personRepository.findById(null)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> personService.getPersonById(null));
        }
    }

    @Nested
    @DisplayName("getPersonList 测试")
    class GetPersonListTests {

        @Test
        @DisplayName("正常分页查询 - 返回分页结果")
        void shouldReturnPagedResult() {
            Page<Person> page = new PageImpl<>(List.of(samplePerson));
            when(personRepository.findByFilters(any(), any(), any(), any(Pageable.class)))
                    .thenReturn(page);

            PageResponse<PersonDTO> result = personService.getPersonList(0, 10, null, null, null);

            assertNotNull(result);
            assertEquals(1, result.getContent().size());
            assertEquals(0, result.getPageNumber());
            assertEquals(1, result.getTotalElements());
        }

        @Test
        @DisplayName("边界条件 - 空结果集")
        void shouldReturnEmptyPageWhenNoData() {
            Page<Person> emptyPage = new PageImpl<>(Collections.emptyList());
            when(personRepository.findByFilters(any(), any(), any(), any(Pageable.class)))
                    .thenReturn(emptyPage);

            PageResponse<PersonDTO> result = personService.getPersonList(0, 10, null, null, null);

            assertNotNull(result);
            assertTrue(result.getContent().isEmpty());
            assertEquals(0, result.getTotalElements());
        }

        @Test
        @DisplayName("带过滤条件查询 - 按姓名过滤")
        void shouldFilterByName() {
            Page<Person> page = new PageImpl<>(List.of(samplePerson));
            when(personRepository.findByFilters(eq("张三"), any(), any(), any(Pageable.class)))
                    .thenReturn(page);

            PageResponse<PersonDTO> result = personService.getPersonList(0, 10, "张三", null, null);

            assertNotNull(result);
            assertEquals(1, result.getContent().size());
            assertEquals("张三", result.getContent().get(0).getName());
        }

        @Test
        @DisplayName("带过滤条件查询 - 按种类过滤")
        void shouldFilterByCategory() {
            Page<Person> page = new PageImpl<>(List.of(samplePerson));
            when(personRepository.findByFilters(any(), any(), eq("A类"), any(Pageable.class)))
                    .thenReturn(page);

            PageResponse<PersonDTO> result = personService.getPersonList(0, 10, null, null, "A类");

            assertNotNull(result);
            assertEquals("A类", result.getContent().get(0).getCategory());
        }
    }

    @Nested
    @DisplayName("createPerson 测试")
    class CreatePersonTests {

        @Test
        @DisplayName("正常创建 - 返回保存后的DTO")
        void shouldCreatePersonSuccessfully() {
            PersonDTO newDTO = new PersonDTO(null, "李四", "女", "320102198805052345",
                    "1", "B类", new BigDecimal("30000.00"), "1.5倍", new BigDecimal("0.0420"));
            Person savedPerson = new Person(2L, "李四", "女", "320102198805052345",
                    "1", "B类", new BigDecimal("30000.00"), "1.5倍", new BigDecimal("0.0420"));

            when(personRepository.save(any(Person.class))).thenReturn(savedPerson);

            PersonDTO result = personService.createPerson(newDTO);

            assertNotNull(result);
            assertEquals(2L, result.getId());
            assertEquals("李四", result.getName());
            assertEquals("女", result.getGender());
        }

        @Test
        @DisplayName("边界条件 - 创建时DTO的id应被忽略(置null)")
        void shouldIgnoreIdOnCreate() {
            PersonDTO dtoWithId = new PersonDTO(999L, "王五", "男", "440301199503033456",
                    "5", "C类", new BigDecimal("10000.00"), "1倍", new BigDecimal("0.0500"));
            Person savedPerson = new Person(1L, "王五", "男", "440301199503033456",
                    "5", "C类", new BigDecimal("10000.00"), "1倍", new BigDecimal("0.0500"));

            when(personRepository.save(any(Person.class))).thenReturn(savedPerson);

            PersonDTO result = personService.createPerson(dtoWithId);

            assertEquals(1L, result.getId());
            assertNotEquals(999L, result.getId());
        }

        @Test
        @DisplayName("边界条件 - 创建时所有字符串字段为null")
        void shouldCreateWithNullStringFields() {
            PersonDTO nullDTO = new PersonDTO(null, null, null, null, null, null, null, null, null);
            Person savedPerson = new Person(3L, null, null, null, null, null, null, null, null);

            when(personRepository.save(any(Person.class))).thenReturn(savedPerson);

            PersonDTO result = personService.createPerson(nullDTO);

            assertNotNull(result);
            assertEquals(3L, result.getId());
            assertNull(result.getName());
            assertNull(result.getGender());
        }

        @Test
        @DisplayName("边界条件 - 创建时数值字段为零值")
        void shouldCreateWithZeroValues() {
            PersonDTO zeroDTO = new PersonDTO(null, "零值测试", "男", "110101199001011111",
                    "0", "A类", BigDecimal.ZERO, "0倍", BigDecimal.ZERO);
            Person savedPerson = new Person(4L, "零值测试", "男", "110101199001011111",
                    "0", "A类", BigDecimal.ZERO, "0倍", BigDecimal.ZERO);

            when(personRepository.save(any(Person.class))).thenReturn(savedPerson);

            PersonDTO result = personService.createPerson(zeroDTO);

            assertEquals(BigDecimal.ZERO, result.getBaseQualification());
            assertEquals(BigDecimal.ZERO, result.getExpectedRate());
        }

        @Test
        @DisplayName("边界条件 - 创建时数值字段为极大值")
        void shouldCreateWithMaxValues() {
            BigDecimal maxBD = new BigDecimal("99999999999999.99");
            PersonDTO maxDTO = new PersonDTO(null, "极大值测试", "男", "110101199001012222",
                    "999", "Z类", maxBD, "999倍", new BigDecimal("9.9999"));
            Person savedPerson = new Person(5L, "极大值测试", "男", "110101199001012222",
                    "999", "Z类", maxBD, "999倍", new BigDecimal("9.9999"));

            when(personRepository.save(any(Person.class))).thenReturn(savedPerson);

            PersonDTO result = personService.createPerson(maxDTO);

            assertEquals(maxBD, result.getBaseQualification());
            assertEquals(new BigDecimal("9.9999"), result.getExpectedRate());
        }
    }

    @Nested
    @DisplayName("updatePerson 测试")
    class UpdatePersonTests {

        @Test
        @DisplayName("正常更新 - 修改所有字段")
        void shouldUpdateAllFields() {
            PersonDTO updateDTO = new PersonDTO(1L, "赵六", "女", "510102199707074567",
                    "10", "B类", new BigDecimal("80000.00"), "3倍", new BigDecimal("0.0280"));

            when(personRepository.findById(1L)).thenReturn(Optional.of(samplePerson));
            when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));

            PersonDTO result = personService.updatePerson(1L, updateDTO);

            assertEquals("赵六", result.getName());
            assertEquals("女", result.getGender());
            assertEquals("510102199707074567", result.getIdCard());
            assertEquals("10", result.getQueryCount());
            assertEquals("B类", result.getCategory());
            assertEquals(new BigDecimal("80000.00"), result.getBaseQualification());
            assertEquals("3倍", result.getCreditMultiplier());
            assertEquals(new BigDecimal("0.0280"), result.getExpectedRate());
        }

        @Test
        @DisplayName("边界条件 - 更新不存在的ID应抛出异常")
        void shouldThrowWhenUpdateNonExistentId() {
            PersonDTO updateDTO = new PersonDTO(null, "测试", "男", "123456789012345678",
                    "1", "A类", BigDecimal.ONE, "1倍", BigDecimal.ONE);

            when(personRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> personService.updatePerson(999L, updateDTO));
        }

        @Test
        @DisplayName("数据一致性 - 更新后字段值与入参完全一致")
        void shouldMaintainDataConsistencyAfterUpdate() {
            PersonDTO updateDTO = new PersonDTO(null, "一致性测试", "女", "330102199203031111",
                    "7", "C类", new BigDecimal("12345.67"), "2.5倍", new BigDecimal("0.0456"));

            when(personRepository.findById(1L)).thenReturn(Optional.of(samplePerson));
            when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));

            PersonDTO result = personService.updatePerson(1L, updateDTO);

            assertEquals(updateDTO.getName(), result.getName());
            assertEquals(updateDTO.getGender(), result.getGender());
            assertEquals(updateDTO.getIdCard(), result.getIdCard());
            assertEquals(updateDTO.getQueryCount(), result.getQueryCount());
            assertEquals(updateDTO.getCategory(), result.getCategory());
            assertEquals(updateDTO.getBaseQualification(), result.getBaseQualification());
            assertEquals(updateDTO.getCreditMultiplier(), result.getCreditMultiplier());
            assertEquals(updateDTO.getExpectedRate(), result.getExpectedRate());
        }
    }

    @Nested
    @DisplayName("deletePerson 测试")
    class DeletePersonTests {

        @Test
        @DisplayName("正常删除 - 存在的ID")
        void shouldDeleteExistingPerson() {
            when(personRepository.existsById(1L)).thenReturn(true);
            doNothing().when(personRepository).deleteById(1L);

            assertDoesNotThrow(() -> personService.deletePerson(1L));
            verify(personRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("边界条件 - 删除不存在的ID应抛出异常")
        void shouldThrowWhenDeleteNonExistentId() {
            when(personRepository.existsById(999L)).thenReturn(false);

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> personService.deletePerson(999L));
            assertTrue(exception.getMessage().contains("Person not found"));
            verify(personRepository, never()).deleteById(any());
        }
    }

    @Nested
    @DisplayName("exportToExcel 测试")
    class ExportToExcelTests {

        @Test
        @DisplayName("正常导出 - 无过滤条件导出全部数据")
        void shouldExportAllPersonsWithoutFilter() throws IOException {
            when(personRepository.findAll()).thenReturn(List.of(samplePerson));

            byte[] result = personService.exportToExcel(null, null);

            assertNotNull(result);
            assertTrue(result.length > 0);

            try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
                Sheet sheet = workbook.getSheet("人员信息");
                assertNotNull(sheet);
                assertEquals(2, sheet.getPhysicalNumberOfRows());

                Row headerRow = sheet.getRow(0);
                assertEquals("ID", headerRow.getCell(0).getStringCellValue());
                assertEquals("姓名", headerRow.getCell(1).getStringCellValue());
                assertEquals("性别", headerRow.getCell(2).getStringCellValue());
                assertEquals("身份证号", headerRow.getCell(3).getStringCellValue());
                assertEquals("查询次数", headerRow.getCell(4).getStringCellValue());
                assertEquals("种类", headerRow.getCell(5).getStringCellValue());
                assertEquals("基础资质", headerRow.getCell(6).getStringCellValue());
                assertEquals("测额倍率", headerRow.getCell(7).getStringCellValue());
                assertEquals("期望利率", headerRow.getCell(8).getStringCellValue());

                Row dataRow = sheet.getRow(1);
                assertEquals(1, (long) dataRow.getCell(0).getNumericCellValue());
                assertEquals("张三", dataRow.getCell(1).getStringCellValue());
                assertEquals("男", dataRow.getCell(2).getStringCellValue());
                assertEquals("110101199001011234", dataRow.getCell(3).getStringCellValue());
                assertEquals("3", dataRow.getCell(4).getStringCellValue());
                assertEquals("A类", dataRow.getCell(5).getStringCellValue());
                assertEquals(50000.00, dataRow.getCell(6).getNumericCellValue(), 0.01);
                assertEquals("2倍", dataRow.getCell(7).getStringCellValue());
                assertEquals(0.0350, dataRow.getCell(8).getNumericCellValue(), 0.0001);
            }
        }

        @Test
        @DisplayName("带过滤条件导出 - 按姓名过滤")
        void shouldExportWithFilter() throws IOException {
            Page<Person> page = new PageImpl<>(List.of(samplePerson));
            when(personRepository.findByFilters(eq("张三"), any(), any(), any(Pageable.class)))
                    .thenReturn(page);

            byte[] result = personService.exportToExcel("张三", null);

            assertNotNull(result);
            assertTrue(result.length > 0);

            try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
                Sheet sheet = workbook.getSheet("人员信息");
                assertEquals(2, sheet.getPhysicalNumberOfRows());
                assertEquals("张三", sheet.getRow(1).getCell(1).getStringCellValue());
            }
        }

        @Test
        @DisplayName("边界条件 - 导出空数据集")
        void shouldExportEmptyDataset() throws IOException {
            when(personRepository.findAll()).thenReturn(Collections.emptyList());

            byte[] result = personService.exportToExcel(null, null);

            assertNotNull(result);
            try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
                Sheet sheet = workbook.getSheet("人员信息");
                assertNotNull(sheet);
                assertEquals(1, sheet.getPhysicalNumberOfRows());

                Row headerRow = sheet.getRow(0);
                assertNotNull(headerRow);
                assertEquals(9, headerRow.getPhysicalNumberOfCells());
            }
        }

        @Test
        @DisplayName("数据一致性 - 导出数据与原始数据完全一致")
        void shouldMaintainDataConsistencyInExport() throws IOException {
            Person person = new Person(10L, "数据一致性", "女", "110101199909099999",
                    "15", "D类", new BigDecimal("99999.99"), "5倍", new BigDecimal("0.1234"));
            when(personRepository.findAll()).thenReturn(List.of(person));

            byte[] result = personService.exportToExcel(null, null);

            try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
                Sheet sheet = workbook.getSheet("人员信息");
                Row dataRow = sheet.getRow(1);

                assertEquals(10, (long) dataRow.getCell(0).getNumericCellValue());
                assertEquals("数据一致性", dataRow.getCell(1).getStringCellValue());
                assertEquals("女", dataRow.getCell(2).getStringCellValue());
                assertEquals("110101199909099999", dataRow.getCell(3).getStringCellValue());
                assertEquals("15", dataRow.getCell(4).getStringCellValue());
                assertEquals("D类", dataRow.getCell(5).getStringCellValue());
                assertEquals(99999.99, dataRow.getCell(6).getNumericCellValue(), 0.01);
                assertEquals("5倍", dataRow.getCell(7).getStringCellValue());
                assertEquals(0.1234, dataRow.getCell(8).getNumericCellValue(), 0.0001);
            }
        }

        @Test
        @DisplayName("边界条件 - 导出含null字段的数据时使用默认值")
        void shouldHandleNullFieldsInExport() throws IOException {
            Person personWithNulls = new Person(1L, "空值测试", null, null,
                    null, null, null, null, null);
            when(personRepository.findAll()).thenReturn(List.of(personWithNulls));

            byte[] result = personService.exportToExcel(null, null);

            try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
                Sheet sheet = workbook.getSheet("人员信息");
                Row dataRow = sheet.getRow(1);

                assertEquals(1, (long) dataRow.getCell(0).getNumericCellValue());
                assertEquals("空值测试", dataRow.getCell(1).getStringCellValue());
                assertEquals("", dataRow.getCell(2).getStringCellValue());
                assertEquals("", dataRow.getCell(3).getStringCellValue());
                assertEquals("", dataRow.getCell(4).getStringCellValue());
                assertEquals("", dataRow.getCell(5).getStringCellValue());
                assertEquals(0, dataRow.getCell(6).getNumericCellValue(), 0.01);
                assertEquals("", dataRow.getCell(7).getStringCellValue());
                assertEquals(0, dataRow.getCell(8).getNumericCellValue(), 0.0001);
            }
        }

        @Test
        @DisplayName("边界条件 - 导出多条数据时行数正确")
        void shouldExportMultipleRowsCorrectly() throws IOException {
            Person p1 = new Person(1L, "用户1", "男", "111111111111111111",
                    "1", "A类", BigDecimal.ONE, "1倍", BigDecimal.ONE);
            Person p2 = new Person(2L, "用户2", "女", "222222222222222222",
                    "2", "B类", BigDecimal.TEN, "2倍", BigDecimal.TEN);
            Person p3 = new Person(3L, "用户3", "男", "333333333333333333",
                    "3", "C类", new BigDecimal("100"), "3倍", new BigDecimal("0.1"));

            when(personRepository.findAll()).thenReturn(List.of(p1, p2, p3));

            byte[] result = personService.exportToExcel(null, null);

            try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
                Sheet sheet = workbook.getSheet("人员信息");
                assertEquals(4, sheet.getPhysicalNumberOfRows());
                assertEquals("用户1", sheet.getRow(1).getCell(1).getStringCellValue());
                assertEquals("用户2", sheet.getRow(2).getCell(1).getStringCellValue());
                assertEquals("用户3", sheet.getRow(3).getCell(1).getStringCellValue());
            }
        }

        @Test
        @DisplayName("过滤条件 - 仅name不为空时走过滤逻辑")
        void shouldUseFilterWhenOnlyNameProvided() throws IOException {
            Page<Person> page = new PageImpl<>(List.of(samplePerson));
            when(personRepository.findByFilters(eq("张三"), isNull(), isNull(), any(Pageable.class)))
                    .thenReturn(page);

            byte[] result = personService.exportToExcel("张三", null);

            assertNotNull(result);
            verify(personRepository).findByFilters(eq("张三"), isNull(), isNull(), any(Pageable.class));
            verify(personRepository, never()).findAll();
        }

        @Test
        @DisplayName("过滤条件 - 仅category不为空时走过滤逻辑")
        void shouldUseFilterWhenOnlyCategoryProvided() throws IOException {
            Page<Person> page = new PageImpl<>(List.of(samplePerson));
            when(personRepository.findByFilters(isNull(), isNull(), eq("A类"), any(Pageable.class)))
                    .thenReturn(page);

            byte[] result = personService.exportToExcel(null, "A类");

            assertNotNull(result);
            verify(personRepository).findByFilters(isNull(), isNull(), eq("A类"), any(Pageable.class));
            verify(personRepository, never()).findAll();
        }

        @Test
        @DisplayName("过滤条件 - 空字符串等同于无过滤")
        void shouldTreatEmptyStringAsNoFilter() throws IOException {
            when(personRepository.findAll()).thenReturn(List.of(samplePerson));

            byte[] result = personService.exportToExcel("", "");

            assertNotNull(result);
            verify(personRepository).findAll();
            verify(personRepository, never()).findByFilters(any(), any(), any(), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("DTO-Entity 转换测试")
    class ConversionTests {

        @Test
        @DisplayName("数据一致性 - Entity转DTO字段完全对应")
        void shouldConvertEntityToDTOCorrectly() {
            when(personRepository.findById(1L)).thenReturn(Optional.of(samplePerson));

            PersonDTO result = personService.getPersonById(1L);

            assertEquals(samplePerson.getId(), result.getId());
            assertEquals(samplePerson.getName(), result.getName());
            assertEquals(samplePerson.getGender(), result.getGender());
            assertEquals(samplePerson.getIdCard(), result.getIdCard());
            assertEquals(samplePerson.getQueryCount(), result.getQueryCount());
            assertEquals(samplePerson.getCategory(), result.getCategory());
            assertEquals(samplePerson.getBaseQualification(), result.getBaseQualification());
            assertEquals(samplePerson.getCreditMultiplier(), result.getCreditMultiplier());
            assertEquals(samplePerson.getExpectedRate(), result.getExpectedRate());
        }

        @Test
        @DisplayName("数据一致性 - 创建时DTO转Entity字段完全对应")
        void shouldConvertDTOToEntityCorrectly() {
            PersonDTO inputDTO = new PersonDTO(null, "转换测试", "女", "440301199503033456",
                    "8", "B类", new BigDecimal("60000.00"), "2.5倍", new BigDecimal("0.0380"));

            when(personRepository.save(any(Person.class))).thenAnswer(invocation -> {
                Person p = invocation.getArgument(0);
                p.setId(100L);
                return p;
            });

            PersonDTO result = personService.createPerson(inputDTO);

            verify(personRepository).save(argThat(person -> {
                assertEquals("转换测试", person.getName());
                assertEquals("女", person.getGender());
                assertEquals("440301199503033456", person.getIdCard());
                assertEquals("8", person.getQueryCount());
                assertEquals("B类", person.getCategory());
                assertEquals(new BigDecimal("60000.00"), person.getBaseQualification());
                assertEquals("2.5倍", person.getCreditMultiplier());
                assertEquals(new BigDecimal("0.0380"), person.getExpectedRate());
                return true;
            }));

            assertEquals("转换测试", result.getName());
            assertEquals("女", result.getGender());
        }
    }
}
