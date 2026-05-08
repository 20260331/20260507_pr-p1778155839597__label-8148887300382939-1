package com.example.app.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PersonDTO 校验规则测试")
class PersonDTOValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    private List<String> getViolations(PersonDTO dto, String field) {
        return validator.validateProperty(dto, field).stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toList());
    }

    private List<String> getViolations(PersonDTO dto) {
        return validator.validate(dto).stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.toList());
    }

    private PersonDTO validDTO() {
        return new PersonDTO(
                null, "张三", "男", "110101199001011234",
                "3", "A类", new BigDecimal("50000.00"),
                "2倍", new BigDecimal("0.0350")
        );
    }

    @Nested
    @DisplayName("name 姓名校验")
    class NameValidation {

        @Test
        @DisplayName("正常值 - 合法姓名通过校验")
        void shouldPassWithValidName() {
            PersonDTO dto = validDTO();
            assertTrue(validator.validateProperty(dto, "name").isEmpty());
        }

        @Test
        @DisplayName("必填项 - 姓名为null不通过")
        void shouldFailWhenNameIsNull() {
            PersonDTO dto = validDTO();
            dto.setName(null);
            List<String> violations = getViolations(dto, "name");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("不能为空")));
        }

        @Test
        @DisplayName("必填项 - 姓名为空字符串不通过")
        void shouldFailWhenNameIsBlank() {
            PersonDTO dto = validDTO();
            dto.setName("");
            List<String> violations = getViolations(dto, "name");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("不能为空")));
        }

        @Test
        @DisplayName("必填项 - 姓名为纯空格不通过")
        void shouldFailWhenNameIsWhitespace() {
            PersonDTO dto = validDTO();
            dto.setName("   ");
            List<String> violations = getViolations(dto, "name");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("不能为空")));
        }

        @Test
        @DisplayName("长度限制 - 姓名恰好50字符通过")
        void shouldPassWhenNameIsExactly50() {
            PersonDTO dto = validDTO();
            dto.setName("A".repeat(50));
            assertTrue(validator.validateProperty(dto, "name").isEmpty());
        }

        @Test
        @DisplayName("长度限制 - 姓名超过50字符不通过")
        void shouldFailWhenNameExceeds50() {
            PersonDTO dto = validDTO();
            dto.setName("A".repeat(51));
            List<String> violations = getViolations(dto, "name");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("50")));
        }
    }

    @Nested
    @DisplayName("gender 性别校验")
    class GenderValidation {

        @Test
        @DisplayName("正常值 - 男通过")
        void shouldPassWithMale() {
            PersonDTO dto = validDTO();
            dto.setGender("男");
            assertTrue(validator.validateProperty(dto, "gender").isEmpty());
        }

        @Test
        @DisplayName("正常值 - 女通过")
        void shouldPassWithFemale() {
            PersonDTO dto = validDTO();
            dto.setGender("女");
            assertTrue(validator.validateProperty(dto, "gender").isEmpty());
        }

        @Test
        @DisplayName("正常值 - 其他通过")
        void shouldPassWithOther() {
            PersonDTO dto = validDTO();
            dto.setGender("其他");
            assertTrue(validator.validateProperty(dto, "gender").isEmpty());
        }

        @Test
        @DisplayName("正常值 - null通过（非必填）")
        void shouldPassWithNullGender() {
            PersonDTO dto = validDTO();
            dto.setGender(null);
            assertTrue(validator.validateProperty(dto, "gender").isEmpty());
        }

        @Test
        @DisplayName("正常值 - 空字符串通过（非必填）")
        void shouldPassWithEmptyGender() {
            PersonDTO dto = validDTO();
            dto.setGender("");
            assertTrue(validator.validateProperty(dto, "gender").isEmpty());
        }

        @Test
        @DisplayName("枚举校验 - 非法值不通过")
        void shouldFailWithInvalidGender() {
            PersonDTO dto = validDTO();
            dto.setGender("未知");
            List<String> violations = getViolations(dto, "gender");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("男") && m.contains("女")));
        }

        @Test
        @DisplayName("长度限制 - 超过10字符不通过")
        void shouldFailWhenGenderExceeds10() {
            PersonDTO dto = validDTO();
            dto.setGender("男男男男男男男男男男男");
            List<String> violations = getViolations(dto, "gender");
            assertFalse(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("idCard 身份证号校验")
    class IdCardValidation {

        @Test
        @DisplayName("正常值 - 标准18位身份证号通过")
        void shouldPassWithStandardIdCard() {
            PersonDTO dto = validDTO();
            dto.setIdCard("110101199001011234");
            assertTrue(validator.validateProperty(dto, "idCard").isEmpty());
        }

        @Test
        @DisplayName("正常值 - 以X结尾的身份证号通过")
        void shouldPassWithIdCardEndingX() {
            PersonDTO dto = validDTO();
            dto.setIdCard("11010119900101123X");
            assertTrue(validator.validateProperty(dto, "idCard").isEmpty());
        }

        @Test
        @DisplayName("正常值 - 以x结尾的身份证号通过")
        void shouldPassWithIdCardEndingLowerX() {
            PersonDTO dto = validDTO();
            dto.setIdCard("11010119900101123x");
            assertTrue(validator.validateProperty(dto, "idCard").isEmpty());
        }

        @Test
        @DisplayName("正常值 - null通过（非必填）")
        void shouldPassWithNullIdCard() {
            PersonDTO dto = validDTO();
            dto.setIdCard(null);
            assertTrue(validator.validateProperty(dto, "idCard").isEmpty());
        }

        @Test
        @DisplayName("格式校验 - 长度不足18位不通过")
        void shouldFailWithShortIdCard() {
            PersonDTO dto = validDTO();
            dto.setIdCard("1101011990");
            List<String> violations = getViolations(dto, "idCard");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("身份证号格式不正确")));
        }

        @Test
        @DisplayName("格式校验 - 包含字母不通过（非末位X）")
        void shouldFailWithLetterInIdCard() {
            PersonDTO dto = validDTO();
            dto.setIdCard("A10101199001011234");
            List<String> violations = getViolations(dto, "idCard");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("身份证号格式不正确")));
        }

        @Test
        @DisplayName("长度限制 - 超过18位不通过")
        void shouldFailWhenIdCardExceeds18() {
            PersonDTO dto = validDTO();
            dto.setIdCard("1234567890123456789");
            List<String> violations = getViolations(dto, "idCard");
            assertFalse(violations.isEmpty());
        }

        @Test
        @DisplayName("格式校验 - 纯空格不通过")
        void shouldFailWithWhitespaceIdCard() {
            PersonDTO dto = validDTO();
            dto.setIdCard("   ");
            List<String> violations = getViolations(dto, "idCard");
            assertFalse(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("queryCount 查询次数校验")
    class QueryCountValidation {

        @Test
        @DisplayName("正常值 - 数字字符串通过")
        void shouldPassWithNumericQueryCount() {
            PersonDTO dto = validDTO();
            dto.setQueryCount("3");
            assertTrue(validator.validateProperty(dto, "queryCount").isEmpty());
        }

        @Test
        @DisplayName("正常值 - null通过（非必填）")
        void shouldPassWithNullQueryCount() {
            PersonDTO dto = validDTO();
            dto.setQueryCount(null);
            assertTrue(validator.validateProperty(dto, "queryCount").isEmpty());
        }

        @Test
        @DisplayName("正常值 - 空字符串通过（非必填）")
        void shouldPassWithEmptyQueryCount() {
            PersonDTO dto = validDTO();
            dto.setQueryCount("");
            assertTrue(validator.validateProperty(dto, "queryCount").isEmpty());
        }

        @Test
        @DisplayName("格式校验 - 包含字母不通过")
        void shouldFailWithNonNumericQueryCount() {
            PersonDTO dto = validDTO();
            dto.setQueryCount("abc");
            List<String> violations = getViolations(dto, "queryCount");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("数字")));
        }

        @Test
        @DisplayName("格式校验 - 包含特殊字符不通过")
        void shouldFailWithSpecialCharQueryCount() {
            PersonDTO dto = validDTO();
            dto.setQueryCount("3次");
            List<String> violations = getViolations(dto, "queryCount");
            assertFalse(violations.isEmpty());
        }

        @Test
        @DisplayName("长度限制 - 超过20字符不通过")
        void shouldFailWhenQueryCountExceeds20() {
            PersonDTO dto = validDTO();
            dto.setQueryCount("123456789012345678901");
            List<String> violations = getViolations(dto, "queryCount");
            assertFalse(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("category 种类校验")
    class CategoryValidation {

        @Test
        @DisplayName("正常值 - 合法种类通过")
        void shouldPassWithValidCategory() {
            PersonDTO dto = validDTO();
            dto.setCategory("A类");
            assertTrue(validator.validateProperty(dto, "category").isEmpty());
        }

        @Test
        @DisplayName("正常值 - null通过（非必填）")
        void shouldPassWithNullCategory() {
            PersonDTO dto = validDTO();
            dto.setCategory(null);
            assertTrue(validator.validateProperty(dto, "category").isEmpty());
        }

        @Test
        @DisplayName("长度限制 - 超过20字符不通过")
        void shouldFailWhenCategoryExceeds20() {
            PersonDTO dto = validDTO();
            dto.setCategory("A".repeat(21));
            List<String> violations = getViolations(dto, "category");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("20")));
        }
    }

    @Nested
    @DisplayName("baseQualification 基础资质校验")
    class BaseQualificationValidation {

        @Test
        @DisplayName("正常值 - 合法金额通过")
        void shouldPassWithValidAmount() {
            PersonDTO dto = validDTO();
            assertTrue(validator.validateProperty(dto, "baseQualification").isEmpty());
        }

        @Test
        @DisplayName("正常值 - null通过（非必填）")
        void shouldPassWithNullBaseQualification() {
            PersonDTO dto = validDTO();
            dto.setBaseQualification(null);
            assertTrue(validator.validateProperty(dto, "baseQualification").isEmpty());
        }

        @Test
        @DisplayName("边界值 - 零值通过")
        void shouldPassWithZero() {
            PersonDTO dto = validDTO();
            dto.setBaseQualification(BigDecimal.ZERO);
            assertTrue(validator.validateProperty(dto, "baseQualification").isEmpty());
        }

        @Test
        @DisplayName("范围校验 - 负数不通过")
        void shouldFailWithNegative() {
            PersonDTO dto = validDTO();
            dto.setBaseQualification(new BigDecimal("-1.00"));
            List<String> violations = getViolations(dto, "baseQualification");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("不能为负数")));
        }

        @Test
        @DisplayName("范围校验 - 超过最大值不通过")
        void shouldFailWhenExceedsMax() {
            PersonDTO dto = validDTO();
            dto.setBaseQualification(new BigDecimal("100000000000000.00"));
            List<String> violations = getViolations(dto, "baseQualification");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("不能超过")));
        }

        @Test
        @DisplayName("边界值 - 恰好最大值通过")
        void shouldPassWithMaxValue() {
            PersonDTO dto = validDTO();
            dto.setBaseQualification(new BigDecimal("99999999999999.99"));
            assertTrue(validator.validateProperty(dto, "baseQualification").isEmpty());
        }

        @Test
        @DisplayName("精度校验 - 小数超过2位不通过")
        void shouldFailWithTooManyDecimals() {
            PersonDTO dto = validDTO();
            dto.setBaseQualification(new BigDecimal("100.123"));
            List<String> violations = getViolations(dto, "baseQualification");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("2位小数")));
        }
    }

    @Nested
    @DisplayName("creditMultiplier 测额倍率校验")
    class CreditMultiplierValidation {

        @Test
        @DisplayName("正常值 - 合法倍率通过")
        void shouldPassWithValidMultiplier() {
            PersonDTO dto = validDTO();
            dto.setCreditMultiplier("2倍");
            assertTrue(validator.validateProperty(dto, "creditMultiplier").isEmpty());
        }

        @Test
        @DisplayName("正常值 - null通过（非必填）")
        void shouldPassWithNullMultiplier() {
            PersonDTO dto = validDTO();
            dto.setCreditMultiplier(null);
            assertTrue(validator.validateProperty(dto, "creditMultiplier").isEmpty());
        }

        @Test
        @DisplayName("长度限制 - 超过20字符不通过")
        void shouldFailWhenExceeds20() {
            PersonDTO dto = validDTO();
            dto.setCreditMultiplier("A".repeat(21));
            List<String> violations = getViolations(dto, "creditMultiplier");
            assertFalse(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("expectedRate 期望利率校验")
    class ExpectedRateValidation {

        @Test
        @DisplayName("正常值 - 合法利率通过")
        void shouldPassWithValidRate() {
            PersonDTO dto = validDTO();
            assertTrue(validator.validateProperty(dto, "expectedRate").isEmpty());
        }

        @Test
        @DisplayName("正常值 - null通过（非必填）")
        void shouldPassWithNullRate() {
            PersonDTO dto = validDTO();
            dto.setExpectedRate(null);
            assertTrue(validator.validateProperty(dto, "expectedRate").isEmpty());
        }

        @Test
        @DisplayName("边界值 - 零值通过")
        void shouldPassWithZero() {
            PersonDTO dto = validDTO();
            dto.setExpectedRate(BigDecimal.ZERO);
            assertTrue(validator.validateProperty(dto, "expectedRate").isEmpty());
        }

        @Test
        @DisplayName("范围校验 - 负数不通过")
        void shouldFailWithNegative() {
            PersonDTO dto = validDTO();
            dto.setExpectedRate(new BigDecimal("-0.01"));
            List<String> violations = getViolations(dto, "expectedRate");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("不能为负数")));
        }

        @Test
        @DisplayName("范围校验 - 超过1(100%)不通过")
        void shouldFailWhenExceeds1() {
            PersonDTO dto = validDTO();
            dto.setExpectedRate(new BigDecimal("1.0001"));
            List<String> violations = getViolations(dto, "expectedRate");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("不能超过1")));
        }

        @Test
        @DisplayName("边界值 - 恰好1(100%)通过")
        void shouldPassWithExactly1() {
            PersonDTO dto = validDTO();
            dto.setExpectedRate(new BigDecimal("1.0000"));
            assertTrue(validator.validateProperty(dto, "expectedRate").isEmpty());
        }

        @Test
        @DisplayName("精度校验 - 小数超过4位不通过")
        void shouldFailWithTooManyDecimals() {
            PersonDTO dto = validDTO();
            dto.setExpectedRate(new BigDecimal("0.12345"));
            List<String> violations = getViolations(dto, "expectedRate");
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(m -> m.contains("4位小数")));
        }
    }

    @Nested
    @DisplayName("整体对象校验")
    class FullObjectValidation {

        @Test
        @DisplayName("全合法字段 - 无校验错误")
        void shouldPassWithAllValidFields() {
            PersonDTO dto = validDTO();
            Set<ConstraintViolation<PersonDTO>> violations = validator.validate(dto);
            assertTrue(violations.isEmpty());
        }

        @Test
        @DisplayName("全空必填项 - 应报name一个错误")
        void shouldReportNameBlankError() {
            PersonDTO dto = new PersonDTO();
            List<String> violations = getViolations(dto);
            assertTrue(violations.stream().anyMatch(m -> m.contains("name") && m.contains("不能为空")));
        }

        @Test
        @DisplayName("多字段同时不合规 - 应报告所有错误")
        void shouldReportAllErrorsWhenMultipleInvalid() {
            PersonDTO dto = new PersonDTO();
            dto.setName("");
            dto.setGender("外星人");
            dto.setIdCard("abc");
            dto.setQueryCount("xyz");
            dto.setBaseQualification(new BigDecimal("-100"));
            dto.setExpectedRate(new BigDecimal("2.0"));

            Set<ConstraintViolation<PersonDTO>> violations = validator.validate(dto);
            assertTrue(violations.size() >= 6, "应有至少6个校验错误，实际：" + violations.size());

            Set<String> fields = violations.stream()
                    .map(v -> v.getPropertyPath().toString())
                    .collect(Collectors.toSet());
            assertTrue(fields.contains("name"));
            assertTrue(fields.contains("gender"));
            assertTrue(fields.contains("idCard"));
            assertTrue(fields.contains("queryCount"));
            assertTrue(fields.contains("baseQualification"));
            assertTrue(fields.contains("expectedRate"));
        }
    }
}
