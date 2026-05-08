package com.example.app.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonDTO {
    
    private Long id;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过50个字符")
    private String name;

    @Size(max = 10, message = "性别长度不能超过10个字符")
    @Pattern(regexp = "^(男|女|其他)?$", message = "性别只能为：男、女、其他")
    private String gender;

    @Size(max = 18, message = "身份证号长度不能超过18个字符")
    @Pattern(regexp = "^\\d{17}[\\dXx]?$", message = "身份证号格式不正确，应为17位数字+1位数字或X")
    private String idCard;

    @Size(max = 20, message = "查询次数长度不能超过20个字符")
    @Pattern(regexp = "^\\d{0,20}$", message = "查询次数只能为数字")
    private String queryCount;

    @Size(max = 20, message = "种类长度不能超过20个字符")
    private String category;

    @DecimalMin(value = "0", message = "基础资质不能为负数")
    @DecimalMax(value = "99999999999999.99", message = "基础资质不能超过99999999999999.99")
    @Digits(integer = 16, fraction = 2, message = "基础资质格式不正确，最多16位整数和2位小数")
    private BigDecimal baseQualification;

    @Size(max = 20, message = "测额倍率长度不能超过20个字符")
    private String creditMultiplier;

    @DecimalMin(value = "0", message = "期望利率不能为负数")
    @DecimalMax(value = "1", message = "期望利率不能超过1（100%）")
    @Digits(integer = 6, fraction = 4, message = "期望利率格式不正确，最多6位整数和4位小数")
    private BigDecimal expectedRate;
}
