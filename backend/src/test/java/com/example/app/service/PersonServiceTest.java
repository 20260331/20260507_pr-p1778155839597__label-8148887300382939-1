package com.example.app.service;

import com.example.app.dto.PageResponse;
import com.example.app.dto.PersonDTO;
import com.example.app.entity.Person;
import com.example.app.repository.PersonRepository;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonService personService;

    private Person testPerson;
    private PersonDTO testPersonDTO;

    @BeforeEach
    void setUp() {
        testPerson = new Person(
                1L,
                "张三",
                "男",
                "110101199001011234",
                "10",
                "A类",
                new BigDecimal("1000000.00"),
                "2.5",
                new BigDecimal("5.5000")
        );

        testPersonDTO = new PersonDTO(
                1L,
                "张三",
                "男",
                "110101199001011234",
                "10",
                "A类",
                new BigDecimal("1000000.00"),
                "2.5",
                new BigDecimal("5.5000")
        );
    }

    @Test
    @DisplayName("测试分页查询人员列表 - 正常情况")
    void testGetPersonList_Normal() {
        List<Person> persons = Arrays.asList(testPerson);
        Page<Person> personPage = new PageImpl<>(persons, PageRequest.of(0, 10), 1);

        when(personRepository.findByFilters(anyString(), anyString(), anyString(), any(Pageable.class)))
                .thenReturn(personPage);

        PageResponse<PersonDTO> result = personService.getPersonList(0, 10, "张", "男", "A类");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isFirst());
        assertTrue(result.isLast());
        assertEquals(1, result.getContent().size());
        assertEquals("张三", result.getContent().get(0).getName());
    }

    @Test
    @DisplayName("测试分页查询人员列表 - 空结果")
    void testGetPersonList_Empty() {
        Page<Person> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);

        when(personRepository.findByFilters(nullable(String.class), nullable(String.class), nullable(String.class), any(Pageable.class)))
                .thenReturn(emptyPage);

        PageResponse<PersonDTO> result = personService.getPersonList(0, 10, null, null, null);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
    }

    @Test
    @DisplayName("测试根据ID查询人员 - 存在")
    void testGetPersonById_Exists() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(testPerson));

        PersonDTO result = personService.getPersonById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("张三", result.getName());
    }

    @Test
    @DisplayName("测试根据ID查询人员 - 不存在")
    void testGetPersonById_NotExists() {
        when(personRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            personService.getPersonById(999L);
        });

        assertEquals("Person not found with id: 999", exception.getMessage());
    }

    @Test
    @DisplayName("测试创建人员")
    void testCreatePerson() {
        when(personRepository.save(any(Person.class))).thenReturn(testPerson);

        PersonDTO result = personService.createPerson(testPersonDTO);

        assertNotNull(result);
        assertEquals("张三", result.getName());
        verify(personRepository, times(1)).save(any(Person.class));
    }

    @Test
    @DisplayName("测试创建人员时ID为空")
    void testCreatePerson_NullId() {
        testPersonDTO.setId(null);
        testPerson.setId(null);
        
        when(personRepository.save(any(Person.class))).thenReturn(testPerson);

        PersonDTO result = personService.createPerson(testPersonDTO);

        assertNotNull(result);
        assertNull(result.getId());
        verify(personRepository, times(1)).save(any(Person.class));
    }

    @Test
    @DisplayName("测试更新人员 - 存在")
    void testUpdatePerson_Exists() {
        PersonDTO updateDTO = new PersonDTO(
                1L,
                "李四",
                "女",
                "110101199001015678",
                "20",
                "B类",
                new BigDecimal("2000000.00"),
                "3.0",
                new BigDecimal("6.0000")
        );

        when(personRepository.findById(1L)).thenReturn(Optional.of(testPerson));
        when(personRepository.save(any(Person.class))).thenReturn(testPerson);

        PersonDTO result = personService.updatePerson(1L, updateDTO);

        assertNotNull(result);
        verify(personRepository, times(1)).save(any(Person.class));
    }

    @Test
    @DisplayName("测试更新人员 - 不存在")
    void testUpdatePerson_NotExists() {
        when(personRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            personService.updatePerson(999L, testPersonDTO);
        });

        assertEquals("Person not found with id: 999", exception.getMessage());
    }

    @Test
    @DisplayName("测试删除人员 - 存在")
    void testDeletePerson_Exists() {
        when(personRepository.existsById(1L)).thenReturn(true);
        doNothing().when(personRepository).deleteById(1L);

        personService.deletePerson(1L);

        verify(personRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("测试删除人员 - 不存在")
    void testDeletePerson_NotExists() {
        when(personRepository.existsById(999L)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            personService.deletePerson(999L);
        });

        assertEquals("Person not found with id: 999", exception.getMessage());
    }

    @Test
    @DisplayName("测试导出Excel - 全部数据")
    void testExportToExcel_All() throws IOException {
        List<Person> persons = Arrays.asList(testPerson);
        when(personRepository.findAll()).thenReturn(persons);

        byte[] excelData = personService.exportToExcel(null, null);

        assertNotNull(excelData);
        assertTrue(excelData.length > 0);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excelData))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertEquals("人员信息", sheet.getSheetName());
            assertNotNull(sheet.getRow(0));
            assertNotNull(sheet.getRow(1));
            assertEquals("张三", sheet.getRow(1).getCell(1).getStringCellValue());
        }
    }

    @Test
    @DisplayName("测试导出Excel - 带过滤条件")
    void testExportToExcel_WithFilters() throws IOException {
        List<Person> persons = Arrays.asList(testPerson);
        Page<Person> personPage = new PageImpl<>(persons, PageRequest.of(0, Integer.MAX_VALUE), 1);

        when(personRepository.findByFilters(eq("张"), isNull(), eq("A类"), any(Pageable.class)))
                .thenReturn(personPage);

        byte[] excelData = personService.exportToExcel("张", "A类");

        assertNotNull(excelData);
        assertTrue(excelData.length > 0);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excelData))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertEquals("人员信息", sheet.getSheetName());
            assertEquals(1, sheet.getLastRowNum());
        }
    }

    @Test
    @DisplayName("测试导出Excel - 空数据")
    void testExportToExcel_EmptyData() throws IOException {
        when(personRepository.findAll()).thenReturn(List.of());

        byte[] excelData = personService.exportToExcel(null, null);

        assertNotNull(excelData);
        assertTrue(excelData.length > 0);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excelData))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertEquals(0, sheet.getLastRowNum());
        }
    }

    @Test
    @DisplayName("测试导出Excel - 大数据量")
    void testExportToExcel_LargeData() throws IOException {
        List<Person> largeList = createMultiplePersons(100);
        when(personRepository.findAll()).thenReturn(largeList);

        byte[] excelData = personService.exportToExcel(null, null);

        assertNotNull(excelData);
        assertTrue(excelData.length > 0);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excelData))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertEquals(100, sheet.getLastRowNum());
        }
    }

    @Test
    @DisplayName("测试导出Excel - 边界值测试")
    void testExportToExcel_BoundaryValues() throws IOException {
        Person boundaryPerson = new Person(
                2L,
                "",
                "",
                "",
                "",
                "",
                new BigDecimal("0.00"),
                "",
                new BigDecimal("0.0000")
        );

        List<Person> persons = Arrays.asList(testPerson, boundaryPerson);
        when(personRepository.findAll()).thenReturn(persons);

        byte[] excelData = personService.exportToExcel(null, null);

        assertNotNull(excelData);
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excelData))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertEquals(2, sheet.getLastRowNum());
        }
    }

    private List<Person> createMultiplePersons(int count) {
        List<Person> persons = new java.util.ArrayList<>();
        for (int i = 1; i <= count; i++) {
            persons.add(new Person(
                    (long) i,
                    "用户" + i,
                    i % 2 == 0 ? "男" : "女",
                    "11010119900101" + String.format("%04d", i),
                    String.valueOf(i),
                    i % 3 == 0 ? "A类" : (i % 3 == 1 ? "B类" : "C类"),
                    new BigDecimal(i * 100000 + ".00"),
                    String.valueOf((double) i / 2),
                    new BigDecimal(i * 0.01 + "000")
            ));
        }
        return persons;
    }
}
