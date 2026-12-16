package patmal.workshops.student.impl.logic.manager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.StudentImpl;

import java.util.ArrayList;
import java.util.List;

@Component
public class StudentManager
{
    private static final Logger logger = LogManager.getLogger(StudentManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public StudentManager(WorkshopRepository repository)
    {
        this.repository = repository;
    }

    public StudentImpl createStudent(String id, String name, String email)
    {
        InputValidator.checkId(id, "student");
        InputValidator.checkEmail(email, "student");
        if (repository.findStudent(id) != null)
        {
            throw reject("A student with the id '" + id + "' already exists");
        }

        StudentImpl student = new StudentImpl(id, name, email);
        repository.saveStudent(student);
        logger.info("Student created: {}", student);
        return student;
    }

    public StudentImpl getStudent(String id)
    {
        return repository.findStudent(id);
    }

    public List<Student> getStudents()
    {
        return new ArrayList<Student>(repository.findAllStudents());
    }

    public List<Student> getFreeStudents()
    {
        List<Student> freeStudents = new ArrayList<Student>();
        for (StudentImpl student : repository.findAllStudents())
        {
            if (student.isFree())
            {
                freeStudents.add(student);
            }
        }
        return freeStudents;
    }

    private IllegalArgumentException reject(String message)
    {
        logger.warn("Rejected: {}", message);
        return new IllegalArgumentException(message);
    }
}
