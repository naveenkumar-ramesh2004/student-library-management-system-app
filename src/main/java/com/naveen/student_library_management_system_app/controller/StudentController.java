package com.naveen.student_library_management_system_app.controller;


import com.naveen.student_library_management_system_app.RequestDto.StudentRequestDto;
import com.naveen.student_library_management_system_app.ResponseDto.StudentResponseDto;
import com.naveen.student_library_management_system_app.model.Student;
import com.naveen.student_library_management_system_app.service.StudentService;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private StudentService studentService;

    StudentController(StudentService studentService){
        this.studentService=studentService;
    }

    @PostMapping("/save")
    private ResponseEntity<StudentResponseDto> addStudent(@RequestBody StudentRequestDto studentRequestDto){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(studentService.addStudent(studentRequestDto));
    }
}
