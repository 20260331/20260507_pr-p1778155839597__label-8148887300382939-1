package com.example.app.controller;

import com.example.app.exception.GlobalExceptionHandler;
import com.example.app.dto.PersonDTO;
import com.example.app.service.PersonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PersonController 校验集成测试")
class PersonControllerValidationTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private PersonService personService;

    @InjectMocks
    private PersonController personController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(personController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    private PersonDTO validDTO() {
        return new PersonDTO(
                null, "张三", "男", "110101199001011234",
                "3", "A类", new BigDecimal("50000.00"),
                "2倍", new BigDecimal("0.0350")
        );
    }

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Nested
    @DisplayName("POST /api/persons 创建校验")
    class CreateValidation {

        @Test
        @DisplayName("合法数据 - 创建成功")
        void shouldCreateWithValidData() throws Exception {
            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(validDTO())))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("必填项 - 姓名为空返回400和字段错误")
        void shouldReturn400WhenNameIsBlank() throws Exception {
            PersonDTO dto = validDTO();
            dto.setName("");

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("参数校验失败"))
                    .andExpect(jsonPath("$.errors").isArray())
                    .andExpect(jsonPath("$.errors[?(@.field=='name')].message").value(hasItem(containsString("不能为空"))));
        }

        @Test
        @DisplayName("必填项 - 姓名为null返回400和字段错误")
        void shouldReturn400WhenNameIsNull() throws Exception {
            PersonDTO dto = validDTO();
            dto.setName(null);

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='name')].message").value(hasItem(containsString("不能为空"))));
        }

        @Test
        @DisplayName("长度校验 - 姓名超长返回400")
        void shouldReturn400WhenNameTooLong() throws Exception {
            PersonDTO dto = validDTO();
            dto.setName("A".repeat(51));

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='name')].message").value(hasItem(containsString("50"))));
        }

        @Test
        @DisplayName("枚举校验 - 性别非法值返回400和具体提示")
        void shouldReturn400WithSpecificMessageWhenGenderInvalid() throws Exception {
            PersonDTO dto = validDTO();
            dto.setGender("未知");

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='gender')].message").value(hasItem(containsString("男"))));
        }

        @Test
        @DisplayName("格式校验 - 身份证格式错误返回400和具体提示")
        void shouldReturn400WithSpecificMessageWhenIdCardInvalid() throws Exception {
            PersonDTO dto = validDTO();
            dto.setIdCard("abc123");

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='idCard')].message").value(hasItem(containsString("身份证号格式不正确"))));
        }

        @Test
        @DisplayName("格式校验 - 查询次数含字母返回400")
        void shouldReturn400WhenQueryCountNonNumeric() throws Exception {
            PersonDTO dto = validDTO();
            dto.setQueryCount("abc");

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='queryCount')].message").value(hasItem(containsString("数字"))));
        }

        @Test
        @DisplayName("范围校验 - 基础资质为负数返回400和具体提示")
        void shouldReturn400WithSpecificMessageWhenBaseQualificationNegative() throws Exception {
            PersonDTO dto = validDTO();
            dto.setBaseQualification(new BigDecimal("-100.00"));

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='baseQualification')].message").value(hasItem(containsString("不能为负数"))));
        }

        @Test
        @DisplayName("范围校验 - 基础资质超过上限返回400")
        void shouldReturn400WhenBaseQualificationExceedsMax() throws Exception {
            PersonDTO dto = validDTO();
            dto.setBaseQualification(new BigDecimal("100000000000000.00"));

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='baseQualification')].message").value(hasItem(containsString("不能超过"))));
        }

        @Test
        @DisplayName("范围校验 - 期望利率为负数返回400和具体提示")
        void shouldReturn400WithSpecificMessageWhenExpectedRateNegative() throws Exception {
            PersonDTO dto = validDTO();
            dto.setExpectedRate(new BigDecimal("-0.01"));

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='expectedRate')].message").value(hasItem(containsString("不能为负数"))));
        }

        @Test
        @DisplayName("范围校验 - 期望利率超过100%返回400")
        void shouldReturn400WhenExpectedRateExceeds1() throws Exception {
            PersonDTO dto = validDTO();
            dto.setExpectedRate(new BigDecimal("1.5"));

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='expectedRate')].message").value(hasItem(containsString("不能超过1"))));
        }

        @Test
        @DisplayName("多字段错误 - 返回所有字段级错误信息")
        void shouldReturnAllFieldErrors() throws Exception {
            PersonDTO dto = new PersonDTO();
            dto.setName("");
            dto.setGender("外星人");
            dto.setBaseQualification(new BigDecimal("-1"));

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("参数校验失败"))
                    .andExpect(jsonPath("$.errors").isArray())
                    .andExpect(jsonPath("$.errors[*].field").value(hasItems("name", "gender", "baseQualification")))
                    .andExpect(jsonPath("$.errors[*].message").value(everyItem(not(emptyOrNullString()))))
                    .andExpect(jsonPath("$.errors[*].rejectedValue").value(everyItem(notNullValue())));
        }

        @Test
        @DisplayName("空请求体 - 返回400")
        void shouldReturn400WhenEmptyBody() throws Exception {
            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='name')]").exists());
        }
    }

    @Nested
    @DisplayName("PUT /api/persons/{id} 更新校验")
    class UpdateValidation {

        @Test
        @DisplayName("合法数据 - 更新成功")
        void shouldUpdateWithValidData() throws Exception {
            mockMvc.perform(put("/api/persons/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(validDTO())))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("必填项 - 姓名为空返回400和字段错误")
        void shouldReturn400WhenNameIsBlank() throws Exception {
            PersonDTO dto = validDTO();
            dto.setName("");

            mockMvc.perform(put("/api/persons/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='name')].message").value(hasItem(containsString("不能为空"))));
        }

        @Test
        @DisplayName("范围校验 - 期望利率超过100%返回400")
        void shouldReturn400WhenExpectedRateExceeds1() throws Exception {
            PersonDTO dto = validDTO();
            dto.setExpectedRate(new BigDecimal("2.0"));

            mockMvc.perform(put("/api/persons/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='expectedRate')].message").value(hasItem(containsString("不能超过1"))));
        }

        @Test
        @DisplayName("格式校验 - 身份证格式错误返回400")
        void shouldReturn400WhenIdCardInvalid() throws Exception {
            PersonDTO dto = validDTO();
            dto.setIdCard("not-a-valid-id");

            mockMvc.perform(put("/api/persons/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='idCard')].message").value(hasItem(containsString("身份证号格式不正确"))));
        }

        @Test
        @DisplayName("精度校验 - 基础资质小数超过2位返回400")
        void shouldReturn400WhenBaseQualificationPrecisionExceeded() throws Exception {
            PersonDTO dto = validDTO();
            dto.setBaseQualification(new BigDecimal("100.123"));

            mockMvc.perform(put("/api/persons/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='baseQualification')].message").value(hasItem(containsString("2位小数"))));
        }
    }

    @Nested
    @DisplayName("错误响应格式验证")
    class ErrorResponseFormat {

        @Test
        @DisplayName("校验失败响应包含 status/message/errors/timestamp 字段")
        void shouldContainStatusMessageErrorsFields() throws Exception {
            PersonDTO dto = validDTO();
            dto.setName("");

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").exists())
                    .andExpect(jsonPath("$.errors").isArray())
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("每个错误项包含 field/message/rejectedValue 三个字段")
        void shouldContainFieldMessageRejectedValueInEachError() throws Exception {
            PersonDTO dto = validDTO();
            dto.setName("");

            mockMvc.perform(post("/api/persons")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").exists())
                    .andExpect(jsonPath("$.errors[0].message").exists())
                    .andExpect(jsonPath("$.errors[0].rejectedValue").exists());
        }
    }
}
