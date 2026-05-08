package com.example.app.controller;

import com.example.app.dto.ApiResponse;
import com.example.app.dto.PageResponse;
import com.example.app.dto.PersonDTO;
import com.example.app.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/persons")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PersonController {
    
    private final PersonService personService;
    
    /**
     * 分页查询人员列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PersonDTO>>> getPersonList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String category) {
        PageResponse<PersonDTO> response = personService.getPersonList(page, size, name, gender, category);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * 根据ID查询人员
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PersonDTO>> getPersonById(@PathVariable Long id) {
        PersonDTO person = personService.getPersonById(id);
        return ResponseEntity.ok(ApiResponse.success(person));
    }
    
    /**
     * 创建新人员
     */
    @PostMapping
    public ResponseEntity<ApiResponse<PersonDTO>> createPerson(@Valid @RequestBody PersonDTO dto) {
        PersonDTO created = personService.createPerson(dto);
        return ResponseEntity.ok(ApiResponse.success("创建成功", created));
    }
    
    /**
     * 更新人员信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PersonDTO>> updatePerson(@PathVariable Long id, @Valid @RequestBody PersonDTO dto) {
        PersonDTO updated = personService.updatePerson(id, dto);
        return ResponseEntity.ok(ApiResponse.success("更新成功", updated));
    }
    
    /**
     * 删除人员
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePerson(@PathVariable Long id) {
        personService.deletePerson(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
    
    /**
     * 导出Excel
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportToExcel(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category) throws IOException {
        byte[] excelData = personService.exportToExcel(name, category);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "persons.xlsx");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }
}
