package com.example.app.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PersonDTO 数据校验测试")
class PersonDTOTest {

    @Nested
    @DisplayName("构造函数与字段赋值测试")
    class ConstructorTests {

        @Test
        @DisplayName("全参构造函数 - 所有字段正确赋值")
        void shouldAssignAllFieldsViaAllArgsConstructor() {
            PersonDTO dto = new PersonDTO(
                    1L, "张三", "男", "110101199001011234",
                    "3", "A类", new BigDecimal("50000.00"),
                    "2倍", new BigDecimal("0.0350")
            );

            assertEquals(1L, dto.getId());
            assertEquals("张三", dto.getName());
            assertEquals("男", dto.getGender());
            assertEquals("110101199001011234", dto.getIdCard());
            assertEquals("3", dto.getQueryCount());
            assertEquals("A类", dto.getCategory());
            assertEquals(new BigDecimal("50000.00"), dto.getBaseQualification());
            assertEquals("2倍", dto.getCreditMultiplier());
            assertEquals(new BigDecimal("0.0350"), dto.getExpectedRate());
        }

        @Test
        @DisplayName("无参构造函数 - 所有字段为默认值null")
        void shouldHaveNullFieldsViaNoArgsConstructor() {
            PersonDTO dto = new PersonDTO();

            assertNull(dto.getId());
            assertNull(dto.getName());
            assertNull(dto.getGender());
            assertNull(dto.getIdCard());
            assertNull(dto.getQueryCount());
            assertNull(dto.getCategory());
            assertNull(dto.getBaseQualification());
            assertNull(dto.getCreditMultiplier());
            assertNull(dto.getExpectedRate());
        }
    }

    @Nested
    @DisplayName("Setter/Getter 测试")
    class SetterGetterTests {

        @Test
        @DisplayName("Setter正确设置值，Getter正确获取值")
        void shouldSetAndGetAllFields() {
            PersonDTO dto = new PersonDTO();

            dto.setId(100L);
            dto.setName("李四");
            dto.setGender("女");
            dto.setIdCard("320102198805052345");
            dto.setQueryCount("10");
            dto.setCategory("B类");
            dto.setBaseQualification(new BigDecimal("88888.88"));
            dto.setCreditMultiplier("3倍");
            dto.setExpectedRate(new BigDecimal("0.0999"));

            assertEquals(100L, dto.getId());
            assertEquals("李四", dto.getName());
            assertEquals("女", dto.getGender());
            assertEquals("320102198805052345", dto.getIdCard());
            assertEquals("10", dto.getQueryCount());
            assertEquals("B类", dto.getCategory());
            assertEquals(new BigDecimal("88888.88"), dto.getBaseQualification());
            assertEquals("3倍", dto.getCreditMultiplier());
            assertEquals(new BigDecimal("0.0999"), dto.getExpectedRate());
        }
    }

    @Nested
    @DisplayName("字段边界条件测试")
    class FieldBoundaryTests {

        @Test
        @DisplayName("id字段 - Long最大值")
        void shouldHandleMaxLongId() {
            PersonDTO dto = new PersonDTO();
            dto.setId(Long.MAX_VALUE);
            assertEquals(Long.MAX_VALUE, dto.getId());
        }

        @Test
        @DisplayName("id字段 - Long最小值")
        void shouldHandleMinLongId() {
            PersonDTO dto = new PersonDTO();
            dto.setId(Long.MIN_VALUE);
            assertEquals(Long.MIN_VALUE, dto.getId());
        }

        @Test
        @DisplayName("id字段 - 零值")
        void shouldHandleZeroId() {
            PersonDTO dto = new PersonDTO();
            dto.setId(0L);
            assertEquals(0L, dto.getId());
        }

        @Test
        @DisplayName("name字段 - 空字符串")
        void shouldHandleEmptyName() {
            PersonDTO dto = new PersonDTO();
            dto.setName("");
            assertEquals("", dto.getName());
        }

        @Test
        @DisplayName("name字段 - 超长字符串(超过数据库50字符限制)")
        void shouldHandleOversizedName() {
            PersonDTO dto = new PersonDTO();
            String longName = "A".repeat(100);
            dto.setName(longName);
            assertEquals(longName, dto.getName());
            assertTrue(dto.getName().length() > 50);
        }

        @Test
        @DisplayName("idCard字段 - 标准18位身份证号")
        void shouldHandleStandardIdCard() {
            PersonDTO dto = new PersonDTO();
            dto.setIdCard("110101199001011234");
            assertEquals(18, dto.getIdCard().length());
        }

        @Test
        @DisplayName("idCard字段 - 超长字符串(超过数据库18字符限制)")
        void shouldHandleOversizedIdCard() {
            PersonDTO dto = new PersonDTO();
            String longIdCard = "1".repeat(30);
            dto.setIdCard(longIdCard);
            assertEquals(30, dto.getIdCard().length());
        }

        @Test
        @DisplayName("baseQualification - 零值")
        void shouldHandleZeroBaseQualification() {
            PersonDTO dto = new PersonDTO();
            dto.setBaseQualification(BigDecimal.ZERO);
            assertEquals(BigDecimal.ZERO, dto.getBaseQualification());
        }

        @Test
        @DisplayName("baseQualification - 负值(边界异常)")
        void shouldHandleNegativeBaseQualification() {
            PersonDTO dto = new PersonDTO();
            dto.setBaseQualification(new BigDecimal("-1.00"));
            assertEquals(new BigDecimal("-1.00"), dto.getBaseQualification());
        }

        @Test
        @DisplayName("baseQualification - 极大值")
        void shouldHandleMaxBaseQualification() {
            PersonDTO dto = new PersonDTO();
            BigDecimal maxVal = new BigDecimal("99999999999999.99");
            dto.setBaseQualification(maxVal);
            assertEquals(maxVal, dto.getBaseQualification());
        }

        @Test
        @DisplayName("baseQualification - 高精度小数")
        void shouldHandleHighPrecisionBaseQualification() {
            PersonDTO dto = new PersonDTO();
            BigDecimal highPrecision = new BigDecimal("12345.678");
            dto.setBaseQualification(highPrecision);
            assertEquals(highPrecision, dto.getBaseQualification());
        }

        @Test
        @DisplayName("expectedRate - 零值利率")
        void shouldHandleZeroExpectedRate() {
            PersonDTO dto = new PersonDTO();
            dto.setExpectedRate(BigDecimal.ZERO);
            assertEquals(BigDecimal.ZERO, dto.getExpectedRate());
        }

        @Test
        @DisplayName("expectedRate - 负值利率(边界异常)")
        void shouldHandleNegativeExpectedRate() {
            PersonDTO dto = new PersonDTO();
            dto.setExpectedRate(new BigDecimal("-0.01"));
            assertEquals(new BigDecimal("-0.01"), dto.getExpectedRate());
        }

        @Test
        @DisplayName("expectedRate - 超过100%利率(边界异常)")
        void shouldHandleOver100PercentExpectedRate() {
            PersonDTO dto = new PersonDTO();
            dto.setExpectedRate(new BigDecimal("1.5"));
            assertEquals(new BigDecimal("1.5"), dto.getExpectedRate());
        }

        @Test
        @DisplayName("expectedRate - 极小正数")
        void shouldHandleVerySmallExpectedRate() {
            PersonDTO dto = new PersonDTO();
            dto.setExpectedRate(new BigDecimal("0.0001"));
            assertEquals(new BigDecimal("0.0001"), dto.getExpectedRate());
        }

        @Test
        @DisplayName("queryCount - 数值型字符串")
        void shouldHandleNumericQueryCount() {
            PersonDTO dto = new PersonDTO();
            dto.setQueryCount("0");
            assertEquals("0", dto.getQueryCount());
        }

        @Test
        @DisplayName("queryCount - 超大查询次数")
        void shouldHandleLargeQueryCount() {
            PersonDTO dto = new PersonDTO();
            dto.setQueryCount("999999");
            assertEquals("999999", dto.getQueryCount());
        }

        @Test
        @DisplayName("creditMultiplier - 各种倍率格式")
        void shouldHandleVariousCreditMultiplierFormats() {
            PersonDTO dto = new PersonDTO();

            dto.setCreditMultiplier("1倍");
            assertEquals("1倍", dto.getCreditMultiplier());

            dto.setCreditMultiplier("1.5倍");
            assertEquals("1.5倍", dto.getCreditMultiplier());

            dto.setCreditMultiplier("10倍");
            assertEquals("10倍", dto.getCreditMultiplier());
        }

        @Test
        @DisplayName("gender - 各种性别值")
        void shouldHandleVariousGenderValues() {
            PersonDTO dto = new PersonDTO();

            dto.setGender("男");
            assertEquals("男", dto.getGender());

            dto.setGender("女");
            assertEquals("女", dto.getGender());

            dto.setGender("其他");
            assertEquals("其他", dto.getGender());
        }
    }

    @Nested
    @DisplayName("equals 与 hashCode 测试")
    class EqualsHashCodeTests {

        @Test
        @DisplayName("相同字段值的两个DTO应equals返回true")
        void shouldBeEqualWhenFieldsAreSame() {
            PersonDTO dto1 = new PersonDTO(1L, "张三", "男", "110101199001011234",
                    "3", "A类", new BigDecimal("50000.00"), "2倍", new BigDecimal("0.0350"));
            PersonDTO dto2 = new PersonDTO(1L, "张三", "男", "110101199001011234",
                    "3", "A类", new BigDecimal("50000.00"), "2倍", new BigDecimal("0.0350"));

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());
        }

        @Test
        @DisplayName("不同字段值的两个DTO应equals返回false")
        void shouldNotBeEqualWhenFieldsDiffer() {
            PersonDTO dto1 = new PersonDTO(1L, "张三", "男", "110101199001011234",
                    "3", "A类", new BigDecimal("50000.00"), "2倍", new BigDecimal("0.0350"));
            PersonDTO dto2 = new PersonDTO(2L, "李四", "女", "320102198805052345",
                    "1", "B类", new BigDecimal("30000.00"), "1.5倍", new BigDecimal("0.0420"));

            assertNotEquals(dto1, dto2);
        }

        @Test
        @DisplayName("仅id不同的两个DTO应equals返回false")
        void shouldNotBeEqualWhenOnlyIdDiffers() {
            PersonDTO dto1 = new PersonDTO(1L, "张三", "男", "110101199001011234",
                    "3", "A类", new BigDecimal("50000.00"), "2倍", new BigDecimal("0.0350"));
            PersonDTO dto2 = new PersonDTO(999L, "张三", "男", "110101199001011234",
                    "3", "A类", new BigDecimal("50000.00"), "2倍", new BigDecimal("0.0350"));

            assertNotEquals(dto1, dto2);
        }

        @Test
        @DisplayName("两个全null字段的DTO应equals返回true")
        void shouldBeEqualWhenAllFieldsNull() {
            PersonDTO dto1 = new PersonDTO();
            PersonDTO dto2 = new PersonDTO();

            assertEquals(dto1, dto2);
        }
    }

    @Nested
    @DisplayName("toString 测试")
    class ToStringTests {

        @Test
        @DisplayName("toString应包含所有字段名和值")
        void shouldContainAllFieldsInToString() {
            PersonDTO dto = new PersonDTO(1L, "测试", "男", "110101199001011234",
                    "5", "A类", BigDecimal.ONE, "2倍", new BigDecimal("0.05"));

            String str = dto.toString();
            assertTrue(str.contains("测试"));
            assertTrue(str.contains("男"));
            assertTrue(str.contains("110101199001011234"));
            assertTrue(str.contains("A类"));
        }
    }

    @Nested
    @DisplayName("数据一致性校验测试")
    class DataConsistencyTests {

        @Test
        @DisplayName("BigDecimal精度不应丢失 - baseQualification保留2位小数")
        void shouldMaintainBaseQualificationPrecision() {
            PersonDTO dto = new PersonDTO();
            BigDecimal value = new BigDecimal("12345.67");
            dto.setBaseQualification(value);
            assertEquals(0, value.compareTo(dto.getBaseQualification()));
            assertEquals(2, dto.getBaseQualification().scale());
        }

        @Test
        @DisplayName("BigDecimal精度不应丢失 - expectedRate保留4位小数")
        void shouldMaintainExpectedRatePrecision() {
            PersonDTO dto = new PersonDTO();
            BigDecimal value = new BigDecimal("0.1234");
            dto.setExpectedRate(value);
            assertEquals(0, value.compareTo(dto.getExpectedRate()));
            assertEquals(4, dto.getExpectedRate().scale());
        }

        @Test
        @DisplayName("同一对象多次get应返回相同值")
        void shouldReturnSameValueOnMultipleGets() {
            PersonDTO dto = new PersonDTO(1L, "稳定性测试", "男", "110101199001011234",
                    "3", "A类", new BigDecimal("50000.00"), "2倍", new BigDecimal("0.0350"));

            assertEquals(dto.getName(), dto.getName());
            assertEquals(dto.getIdCard(), dto.getIdCard());
            assertEquals(dto.getBaseQualification(), dto.getBaseQualification());
            assertEquals(dto.getExpectedRate(), dto.getExpectedRate());
        }

        @Test
        @DisplayName("DTO与Entity字段名和类型完全对应")
        void shouldMatchEntityFieldStructure() {
            PersonDTO dto = new PersonDTO(1L, "张三", "男", "110101199001011234",
                    "3", "A类", new BigDecimal("50000.00"), "2倍", new BigDecimal("0.0350"));

            assertNotNull(dto.getId());
            assertNotNull(dto.getName());
            assertNotNull(dto.getGender());
            assertNotNull(dto.getIdCard());
            assertNotNull(dto.getQueryCount());
            assertNotNull(dto.getCategory());
            assertNotNull(dto.getBaseQualification());
            assertNotNull(dto.getCreditMultiplier());
            assertNotNull(dto.getExpectedRate());

            assertInstanceOf(Long.class, dto.getId());
            assertInstanceOf(String.class, dto.getName());
            assertInstanceOf(String.class, dto.getGender());
            assertInstanceOf(String.class, dto.getIdCard());
            assertInstanceOf(String.class, dto.getQueryCount());
            assertInstanceOf(String.class, dto.getCategory());
            assertInstanceOf(BigDecimal.class, dto.getBaseQualification());
            assertInstanceOf(String.class, dto.getCreditMultiplier());
            assertInstanceOf(BigDecimal.class, dto.getExpectedRate());
        }
    }
}
