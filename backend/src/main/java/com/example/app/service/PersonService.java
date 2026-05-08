package com.example.app.service;

import com.example.app.dto.PageResponse;
import com.example.app.dto.PersonDTO;
import com.example.app.entity.Person;
import com.example.app.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonService {
    
    private final PersonRepository personRepository;
    
    public PageResponse<PersonDTO> getPersonList(int page, int size, String name, String gender, String category) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Person> personPage = personRepository.findByFilters(name, gender, category, pageable);
        
        List<PersonDTO> dtoList = personPage.getContent().stream()
                .map(this::convertToDTO)
                .toList();
        
        return new PageResponse<>(
                dtoList,
                personPage.getNumber(),
                personPage.getSize(),
                personPage.getTotalElements(),
                personPage.getTotalPages(),
                personPage.isFirst(),
                personPage.isLast()
        );
    }
    
    public PersonDTO getPersonById(Long id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Person not found with id: " + id));
        return convertToDTO(person);
    }
    
    @Transactional
    public PersonDTO createPerson(PersonDTO dto) {
        Person person = convertToEntity(dto);
        person.setId(null);
        Person saved = personRepository.save(person);
        return convertToDTO(saved);
    }
    
    @Transactional
    public PersonDTO updatePerson(Long id, PersonDTO dto) {
        Person existing = personRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Person not found with id: " + id));
        
        existing.setName(dto.getName());
        existing.setGender(dto.getGender());
        existing.setIdCard(dto.getIdCard());
        existing.setQueryCount(dto.getQueryCount());
        existing.setCategory(dto.getCategory());
        existing.setBaseQualification(dto.getBaseQualification());
        existing.setCreditMultiplier(dto.getCreditMultiplier());
        existing.setExpectedRate(dto.getExpectedRate());
        
        Person saved = personRepository.save(existing);
        return convertToDTO(saved);
    }
    
    @Transactional
    public void deletePerson(Long id) {
        if (!personRepository.existsById(id)) {
            throw new RuntimeException("Person not found with id: " + id);
        }
        personRepository.deleteById(id);
    }
    
    public byte[] exportToExcel(String name, String category) throws IOException {
        List<Person> persons;
        if ((name != null && !name.isEmpty()) || (category != null && !category.isEmpty())) {
            persons = personRepository.findByFilters(name, null, category, PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        } else {
            persons = personRepository.findAll();
        }
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("人员信息");
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "姓名", "性别", "身份证号", "查询次数", "种类", "基础资质", "测额倍率", "期望利率"};
            
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Create data rows
            int rowNum = 1;
            for (Person person : persons) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(person.getId() != null ? person.getId() : 0);
                row.createCell(1).setCellValue(person.getName() != null ? person.getName() : "");
                row.createCell(2).setCellValue(person.getGender() != null ? person.getGender() : "");
                row.createCell(3).setCellValue(person.getIdCard() != null ? person.getIdCard() : "");
                row.createCell(4).setCellValue(person.getQueryCount() != null ? person.getQueryCount() : "");
                row.createCell(5).setCellValue(person.getCategory() != null ? person.getCategory() : "");
                row.createCell(6).setCellValue(person.getBaseQualification() != null ? person.getBaseQualification().doubleValue() : 0);
                row.createCell(7).setCellValue(person.getCreditMultiplier() != null ? person.getCreditMultiplier() : "");
                row.createCell(8).setCellValue(person.getExpectedRate() != null ? person.getExpectedRate().doubleValue() : 0);
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
    
    private PersonDTO convertToDTO(Person person) {
        return new PersonDTO(
                person.getId(),
                person.getName(),
                person.getGender(),
                person.getIdCard(),
                person.getQueryCount(),
                person.getCategory(),
                person.getBaseQualification(),
                person.getCreditMultiplier(),
                person.getExpectedRate()
        );
    }
    
    private Person convertToEntity(PersonDTO dto) {
        return new Person(
                dto.getId(),
                dto.getName(),
                dto.getGender(),
                dto.getIdCard(),
                dto.getQueryCount(),
                dto.getCategory(),
                dto.getBaseQualification(),
                dto.getCreditMultiplier(),
                dto.getExpectedRate()
        );
    }
}
