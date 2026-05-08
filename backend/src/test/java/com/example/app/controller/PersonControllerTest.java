package com.example.app.controller;

import com.example.app.dto.ApiResponse;
import com.example.app.dto.PersonDTO;
import com.example.app.entity.Person;
import com.example.app.repository.PersonRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PersonRepository personRepository;

    private Person testPerson;
    private PersonDTO validPersonDTO;
    private PersonDTO invalidPersonDTO;

    @BeforeEach
    void setUp() {
        personRepository.deleteAll();

        testPerson = new Person(
                null,
                "TestUser",
                "Male",
                "110101199001011234",
                "10",
                "CatA",
                new BigDecimal("1000000.00"),
                "2.5",
                new BigDecimal("5.5000")
        );

        validPersonDTO = new PersonDTO(
                null,
                "ValidUser",
                "Female",
                "110101199203045678",
                "20",
                "CatB",
                new BigDecimal("2000000.00"),
                "3.0",
                new BigDecimal("6.5000")
        );

        invalidPersonDTO = new PersonDTO(
                null,
                "",
                "InvalidGender",
                "123456",
                "abc",
                "ThisCategoryNameIsWayTooLongForTheLimit",
                new BigDecimal("-100.00"),
                "abc",
                new BigDecimal("200.0000")
        );
    }

    @Test
    @DisplayName("测试分页查询人员列表")
    void testGetPersonList() throws Exception {
        personRepository.save(testPerson);

        MvcResult result = mockMvc.perform(get("/api/persons")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        ApiResponse<?> apiResponse = objectMapper.readValue(responseBody, ApiResponse.class);
        
        assertNotNull(apiResponse);
        assertEquals(200, apiResponse.getCode());
    }

    @Test
    @DisplayName("测试分页查询人员列表 - 带过滤条件")
    void testGetPersonList_WithFilters() throws Exception {
        personRepository.save(testPerson);

        MvcResult result = mockMvc.perform(get("/api/persons")
                        .param("page", "0")
                        .param("size", "10")
                        .param("name", "Test")
                        .param("gender", "Male")
                        .param("category", "CatA")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        ApiResponse<?> apiResponse = objectMapper.readValue(responseBody, ApiResponse.class);
        
        assertNotNull(apiResponse);
        assertEquals(200, apiResponse.getCode());
    }

    @Test
    @DisplayName("测试根据ID查询人员 - 存在")
    void testGetPersonById_Exists() throws Exception {
        Person saved = personRepository.save(testPerson);

        MvcResult result = mockMvc.perform(get("/api/persons/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        ApiResponse<?> apiResponse = objectMapper.readValue(responseBody, ApiResponse.class);
        
        assertNotNull(apiResponse);
        assertEquals(200, apiResponse.getCode());
    }

    @Test
    @DisplayName("测试根据ID查询人员 - 不存在")
    void testGetPersonById_NotExists() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/persons/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Map<String, Object> errorResponse = objectMapper.readValue(responseBody, Map.class);
        
        assertNotNull(errorResponse);
        assertEquals(400, errorResponse.get("status"));
        assertEquals("Person not found with id: 999", errorResponse.get("message"));
        assertNotNull(errorResponse.get("timestamp"));
    }

    @Test
    @DisplayName("测试创建人员 - 有效数据")
    void testCreatePerson_ValidData() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validPersonDTO)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        ApiResponse<?> apiResponse = objectMapper.readValue(responseBody, ApiResponse.class);
        
        assertNotNull(apiResponse);
        assertEquals(200, apiResponse.getCode());
        assertNotNull(apiResponse.getData());
    }

    @Test
    @DisplayName("测试创建人员 - 数据校验失败")
    void testCreatePerson_ValidationFailure() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidPersonDTO)))
                .andExpect(status().isInternalServerError())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Map<String, Object> errorResponse = objectMapper.readValue(responseBody, Map.class);
        
        assertNotNull(errorResponse);
        assertEquals(500, errorResponse.get("status"));
        assertEquals("Internal server error", errorResponse.get("message"));
        assertNotNull(errorResponse.get("timestamp"));
    }

    @Test
    @DisplayName("测试创建人员 - 姓名为空校验失败")
    void testCreatePerson_NameBlank_ValidationFailure() throws Exception {
        PersonDTO nameBlankDTO = new PersonDTO(
                null,
                "",
                "Male",
                "110101199001011234",
                "10",
                "CatA",
                new BigDecimal("1000000.00"),
                "2.5",
                new BigDecimal("5.5000")
        );

        mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nameBlankDTO)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试创建人员 - 性别值校验失败")
    void testCreatePerson_InvalidGender_ValidationFailure() throws Exception {
        PersonDTO invalidGenderDTO = new PersonDTO(
                null,
                "TestUser",
                "Invalid",
                "110101199001011234",
                "10",
                "CatA",
                new BigDecimal("1000000.00"),
                "2.5",
                new BigDecimal("5.5000")
        );

        mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidGenderDTO)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试创建人员 - 身份证格式校验失败")
    void testCreatePerson_InvalidIdCard_ValidationFailure() throws Exception {
        PersonDTO invalidIdCardDTO = new PersonDTO(
                null,
                "TestUser",
                "Male",
                "12345678901234567X",
                "10",
                "CatA",
                new BigDecimal("1000000.00"),
                "2.5",
                new BigDecimal("5.5000")
        );

        mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidIdCardDTO)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试创建人员 - 数值范围校验失败")
    void testCreatePerson_InvalidNumericRange_ValidationFailure() throws Exception {
        PersonDTO invalidNumericDTO = new PersonDTO(
                null,
                "TestUser",
                "Male",
                "110101199001011234",
                "10",
                "CatA",
                new BigDecimal("0.00"),
                "2.5",
                new BigDecimal("150.0000")
        );

        mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidNumericDTO)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试创建人员 - 边界值测试")
    void testCreatePerson_BoundaryValues() throws Exception {
        String name50 = "01234567890123456789012345678901234567890123456789";
        String category20 = "01234567890123456789";
        
        assertEquals(50, name50.length());
        assertEquals(20, category20.length());

        PersonDTO boundaryDTO = new PersonDTO(
                null,
                name50,
                "Other",
                "110101199001011234",
                "1",
                category20,
                new BigDecimal("0.01"),
                "9999999999999999.99",
                new BigDecimal("100.0000")
        );

        MvcResult result = mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(boundaryDTO)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        ApiResponse<?> apiResponse = objectMapper.readValue(responseBody, ApiResponse.class);
        
        assertNotNull(apiResponse);
        assertEquals(200, apiResponse.getCode());
    }

    @Test
    @DisplayName("测试创建人员 - 超出边界值")
    void testCreatePerson_ExceedBoundaryValues() throws Exception {
        PersonDTO exceedDTO = new PersonDTO(
                null,
                "This name exceeds the maximum limit of 50 characters for testing boundary conditions",
                "Male",
                "110101199001011234",
                "10",
                "ThisCategoryNameExceedsTheMaximumLimitOf20Characters",
                new BigDecimal("99999999999999999.99"),
                "2.555",
                new BigDecimal("100.0001")
        );

        mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(exceedDTO)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试更新人员 - 有效数据")
    void testUpdatePerson_ValidData() throws Exception {
        Person saved = personRepository.save(testPerson);

        PersonDTO updateDTO = new PersonDTO(
                saved.getId(),
                "UpdatedUser",
                "Female",
                "110101199001011234",
                "30",
                "CatC",
                new BigDecimal("3000000.00"),
                "4.0",
                new BigDecimal("7.0000")
        );

        MvcResult result = mockMvc.perform(put("/api/persons/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        ApiResponse<?> apiResponse = objectMapper.readValue(responseBody, ApiResponse.class);
        
        assertNotNull(apiResponse);
        assertEquals(200, apiResponse.getCode());
        assertNotNull(apiResponse.getData());
    }

    @Test
    @DisplayName("测试更新人员 - 数据校验失败")
    void testUpdatePerson_ValidationFailure() throws Exception {
        Person saved = personRepository.save(testPerson);

        mockMvc.perform(put("/api/persons/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidPersonDTO)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试更新人员 - 人员不存在")
    void testUpdatePerson_NotFound() throws Exception {
        MvcResult result = mockMvc.perform(put("/api/persons/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validPersonDTO)))
                .andExpect(status().isBadRequest())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Map<String, Object> errorResponse = objectMapper.readValue(responseBody, Map.class);
        
        assertNotNull(errorResponse);
        assertEquals(400, errorResponse.get("status"));
        assertEquals("Person not found with id: 999", errorResponse.get("message"));
        assertNotNull(errorResponse.get("timestamp"));
    }

    @Test
    @DisplayName("测试删除人员 - 存在")
    void testDeletePerson_Exists() throws Exception {
        Person saved = personRepository.save(testPerson);

        MvcResult result = mockMvc.perform(delete("/api/persons/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        ApiResponse<?> apiResponse = objectMapper.readValue(responseBody, ApiResponse.class);
        
        assertNotNull(apiResponse);
        assertEquals(200, apiResponse.getCode());
    }

    @Test
    @DisplayName("测试删除人员 - 不存在")
    void testDeletePerson_NotFound() throws Exception {
        MvcResult result = mockMvc.perform(delete("/api/persons/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Map<String, Object> errorResponse = objectMapper.readValue(responseBody, Map.class);
        
        assertNotNull(errorResponse);
        assertEquals(400, errorResponse.get("status"));
        assertEquals("Person not found with id: 999", errorResponse.get("message"));
        assertNotNull(errorResponse.get("timestamp"));
    }

    @Test
    @DisplayName("测试导出Excel")
    void testExportToExcel() throws Exception {
        personRepository.save(testPerson);

        MvcResult result = mockMvc.perform(get("/api/persons/export")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Disposition"))
                .andReturn();

        byte[] excelData = result.getResponse().getContentAsByteArray();
        assertNotNull(excelData);
        assertTrue(excelData.length > 0);
    }

    @Test
    @DisplayName("测试导出Excel - 带过滤条件")
    void testExportToExcel_WithFilters() throws Exception {
        personRepository.save(testPerson);

        MvcResult result = mockMvc.perform(get("/api/persons/export")
                        .param("name", "Test")
                        .param("category", "CatA")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        byte[] excelData = result.getResponse().getContentAsByteArray();
        assertNotNull(excelData);
        assertTrue(excelData.length > 0);
    }

    @Test
    @DisplayName("测试导出Excel - 空数据")
    void testExportToExcel_EmptyData() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/persons/export")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        byte[] excelData = result.getResponse().getContentAsByteArray();
        assertNotNull(excelData);
        assertTrue(excelData.length > 0);
    }

    @Test
    @DisplayName("测试数据一致性 - 创建后查询")
    void testDataConsistency_CreateAndQuery() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validPersonDTO)))
                .andExpect(status().isOk())
                .andReturn();

        String createResponseBody = createResult.getResponse().getContentAsString();
        ApiResponse<PersonDTO> createResponse = objectMapper.readValue(
                createResponseBody,
                objectMapper.getTypeFactory().constructParametricType(ApiResponse.class, PersonDTO.class)
        );

        PersonDTO created = createResponse.getData();
        assertNotNull(created.getId());

        MvcResult queryResult = mockMvc.perform(get("/api/persons/{id}", created.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String queryResponseBody = queryResult.getResponse().getContentAsString();
        ApiResponse<PersonDTO> queryResponse = objectMapper.readValue(
                queryResponseBody,
                objectMapper.getTypeFactory().constructParametricType(ApiResponse.class, PersonDTO.class)
        );

        PersonDTO queried = queryResponse.getData();
        assertEquals(created.getId(), queried.getId());
        assertEquals(created.getName(), queried.getName());
        assertEquals(created.getIdCard(), queried.getIdCard());
    }

    @Test
    @DisplayName("测试数据一致性 - 更新后验证")
    void testDataConsistency_UpdateAndVerify() throws Exception {
        Person saved = personRepository.save(testPerson);

        PersonDTO updateDTO = new PersonDTO(
                saved.getId(),
                "UpdatedName",
                "Other",
                "110101199001011234",
                "50",
                "CatD",
                new BigDecimal("5000000.00"),
                "5.5",
                new BigDecimal("8.5000")
        );

        MvcResult updateResult = mockMvc.perform(put("/api/persons/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andReturn();

        String updateResponseBody = updateResult.getResponse().getContentAsString();
        ApiResponse<PersonDTO> updateResponse = objectMapper.readValue(
                updateResponseBody,
                objectMapper.getTypeFactory().constructParametricType(ApiResponse.class, PersonDTO.class)
        );

        PersonDTO updated = updateResponse.getData();
        assertEquals("UpdatedName", updated.getName());
        assertEquals("Other", updated.getGender());
        assertEquals("50", updated.getQueryCount());
        assertEquals("CatD", updated.getCategory());
        assertEquals(0, new BigDecimal("5000000.00").compareTo(updated.getBaseQualification()));
    }

    @Test
    @DisplayName("测试普通失败返回格式 - 400 Bad Request")
    void testCommonFailure_Returns400() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/persons/{id}", 99999L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Map<String, Object> errorResponse = objectMapper.readValue(responseBody, Map.class);
        
        assertNotNull(errorResponse);
        assertTrue(errorResponse.containsKey("timestamp"));
        assertTrue(errorResponse.containsKey("message"));
        assertTrue(errorResponse.containsKey("status"));
        assertEquals(400, errorResponse.get("status"));
    }

    @Test
    @DisplayName("测试校验失败返回格式 - 500 Internal Server Error")
    void testValidationFailure_Returns500() throws Exception {
        PersonDTO invalidDTO = new PersonDTO(
                null,
                "",
                "Male",
                "110101199001011234",
                "10",
                "CatA",
                new BigDecimal("1000000.00"),
                "2.5",
                new BigDecimal("5.5000")
        );

        MvcResult result = mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isInternalServerError())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Map<String, Object> errorResponse = objectMapper.readValue(responseBody, Map.class);
        
        assertNotNull(errorResponse);
        assertTrue(errorResponse.containsKey("timestamp"));
        assertTrue(errorResponse.containsKey("message"));
        assertTrue(errorResponse.containsKey("status"));
        assertEquals(500, errorResponse.get("status"));
        assertEquals("Internal server error", errorResponse.get("message"));
    }
}
