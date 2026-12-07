package com.naveen.student_library_management_system_app.service;


import com.naveen.student_library_management_system_app.RequestDto.StudentRequestDto;
import com.naveen.student_library_management_system_app.ResponseDto.StudentResponseDto;
import com.naveen.student_library_management_system_app.model.Card;
import com.naveen.student_library_management_system_app.model.Student;
import com.naveen.student_library_management_system_app.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    final private StudentRepository studentRepository;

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

         return StudentResponseDto.fromEntity(student);

    }

    public Student deleteStudent(Integer id){
        Student student = studentRepository.findById(id).orElse(null);
        if(student!=null) {
            studentRepository.deleteById(id);
            return student;
        }
        return null;
    }

    public Page<StudentResponseDto> getAllStudentByPage(Pageable pageable){ 
        Page<Student> studentPage = studentRepository.findAll(pageable);
        return studentPage.map(student->StudentResponseDto.fromEntity(student));
    }


}
