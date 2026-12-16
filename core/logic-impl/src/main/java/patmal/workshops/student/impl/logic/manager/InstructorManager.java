package patmal.workshops.student.impl.logic.manager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.InstructorImpl;

import java.util.ArrayList;
import java.util.List;

@Component
public class InstructorManager
{
    private static final Logger logger = LogManager.getLogger(InstructorManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public InstructorManager(WorkshopRepository repository)
    {
        this.repository = repository;
    }

    public InstructorImpl createInstructor(String id, String name, String email)
    {
        InputValidator.checkId(id, "instructor");
        InputValidator.checkEmail(email, "instructor");
        if (repository.findInstructor(id) != null)
        {
            throw reject("An instructor with the id '" + id + "' already exists");
        }

        InstructorImpl instructor = new InstructorImpl(id, name, email);
        repository.saveInstructor(instructor);
        logger.info("Instructor created: {}", instructor);
        return instructor;
    }

    public InstructorImpl getInstructor(String id)
    {
        return repository.findInstructor(id);
    }

    public InstructorImpl getRegisteredInstructor(Instructor instructor)
    {
        if (instructor == null || repository.findInstructor(instructor.getId()) == null)
        {
            throw reject("The instructor is not registered in the system");
        }
        return repository.findInstructor(instructor.getId());
    }

    public List<Instructor> getInstructors()
    {
        return new ArrayList<Instructor>(repository.findAllInstructors());
    }

    private IllegalArgumentException reject(String message)
    {
        logger.warn("Rejected: {}", message);
        return new IllegalArgumentException(message);
    }
}
