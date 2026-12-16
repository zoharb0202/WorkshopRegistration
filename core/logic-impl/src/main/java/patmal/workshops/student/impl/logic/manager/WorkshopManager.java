package patmal.workshops.student.impl.logic.manager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.ArrayList;
import java.util.List;

@Component
public class WorkshopManager
{
    private static final Logger logger = LogManager.getLogger(WorkshopManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public WorkshopManager(WorkshopRepository repository)
    {
        this.repository = repository;
    }

    public WorkshopImpl createWorkshop(String name, String description)
    {
        WorkshopImpl workshop = new WorkshopImpl(repository.nextWorkshopId(), name, description);
        repository.saveWorkshop(workshop);
        logger.info("Workshop created: {}", workshop);
        return workshop;
    }

    public WorkshopImpl getWorkshop(Integer id)
    {
        return repository.findWorkshop(id);
    }

    public WorkshopImpl getRegisteredWorkshop(Workshop workshop, String errorMessage)
    {
        if (workshop == null || repository.findWorkshop(workshop.getId()) == null)
        {
            throw reject(errorMessage);
        }
        return repository.findWorkshop(workshop.getId());
    }

    public List<Workshop> getWorkshops()
    {
        return new ArrayList<Workshop>(repository.findAllWorkshops());
    }

    public void associateWithInstructor(WorkshopImpl workshop, InstructorImpl newInstructor)
    {
        InstructorImpl oldInstructor = (InstructorImpl) workshop.getInstructor();
        if (oldInstructor != null && oldInstructor != newInstructor)
        {
            oldInstructor.removeWorkshop(workshop);
        }

        workshop.setInstructor(newInstructor);
        newInstructor.addWorkshop(workshop);
        logger.info("Workshop {} is taught by {}", workshop, newInstructor);
    }

    private IllegalArgumentException reject(String message)
    {
        logger.warn("Rejected: {}", message);
        return new IllegalArgumentException(message);
    }
}
