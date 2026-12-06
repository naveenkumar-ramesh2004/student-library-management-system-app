package com.naveen.student_library_management_system_app.service;


import com.naveen.student_library_management_system_app.RequestDto.StudentRequestDto;
import com.naveen.student_library_management_system_app.ResponseDto.StudentResponseDto;
import com.naveen.student_library_management_system_app.model.Card;
import com.naveen.student_library_management_system_app.model.Student;
import com.naveen.student_library_management_system_app.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private StudentRepository studentRepository;

    StudentService(StudentRepository studentRepository){
        this.studentRepository=studentRepository;
    }

    public StudentResponseDto addStudent(StudentRequestDto studentRequestDto){
        Student student = new Student();
        student.setName(studentRequestDto.getName());

        Card card= new Card();
        card.setHasActiveBook(false);

        card.setStudent(student);
        student.setCard(card);

        student=studentRepository.save(student);

        StudentResponseDto respond = StudentResponseDto.builder()
                .name(student.getName())
                .cardId(student.getCard().getId())
                .hasActiveBook(student.getCard().getHasActiveBook())
                .expiryDate(student.getCard().getExpiryDate())
                .issueDate(student.getCard().getIssueDate())
                .build();
        return respond;
    }


}
