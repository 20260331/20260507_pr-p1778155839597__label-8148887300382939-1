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
    
    @NotBlank(message = "性别不能为空")
    @Pattern(regexp = "^(男|女|其他|Male|Female|Other)$", message = "性别只能是男、女或其他")
    private String gender;
    
    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$", 
             message = "身份证号格式不正确")
    private String idCard;
    
    @NotBlank(message = "查询次数不能为空")
    @Pattern(regexp = "^\\d+$", message = "查询次数必须是正整数")
    private String queryCount;
    
    @NotBlank(message = "种类不能为空")
    @Size(max = 20, message = "种类长度不能超过20个字符")
    private String category;
    
    @NotNull(message = "基础资质不能为空")
    @DecimalMin(value = "0.00", inclusive = false, message = "基础资质必须大于0")
    @Digits(integer = 16, fraction = 2, message = "基础资资格式不正确，最多16位整数和2位小数")
    private BigDecimal baseQualification;
    
    @NotBlank(message = "测额倍率不能为空")
    @Pattern(regexp = "^\\d+(\\.\\d{1,2})?$", message = "测额倍率格式不正确，最多2位小数")
    private String creditMultiplier;
    
    @NotNull(message = "期望利率不能为空")
    @DecimalMin(value = "0.0000", inclusive = false, message = "期望利率必须大于0")
    @DecimalMax(value = "100.0000", message = "期望利率不能超过100%")
    @Digits(integer = 6, fraction = 4, message = "期望利率格式不正确，最多6位整数和4位小数")
    private BigDecimal expectedRate;
}
