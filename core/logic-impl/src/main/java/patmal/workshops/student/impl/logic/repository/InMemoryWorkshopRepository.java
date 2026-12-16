package patmal.workshops.student.impl.logic.repository;

import jakarta.annotation.PreDestroy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Repository;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class InMemoryWorkshopRepository implements WorkshopRepository
{
    private static final Logger logger = LogManager.getLogger(InMemoryWorkshopRepository.class);

    private final Map<String, InstructorImpl> instructors = new LinkedHashMap<String, InstructorImpl>();
    private final Map<String, StudentImpl> students = new LinkedHashMap<String, StudentImpl>();
    private final Map<Integer, WorkshopImpl> workshops = new LinkedHashMap<Integer, WorkshopImpl>();
    private final Map<Integer, TeamImpl> teams = new LinkedHashMap<Integer, TeamImpl>();

    private int lastWorkshopId = 0;
    private int lastTeamId = 0;

    @Override
    public void saveInstructor(InstructorImpl instructor)
    {
        instructors.put(instructor.getId(), instructor);
    }

    @Override
    public InstructorImpl findInstructor(String id)
    {
        return instructors.get(id);
    }

    @Override
    public List<InstructorImpl> findAllInstructors()
    {
        return new ArrayList<InstructorImpl>(instructors.values());
    }

    @Override
    public void saveStudent(StudentImpl student)
    {
        students.put(student.getId(), student);
    }

    @Override
    public StudentImpl findStudent(String id)
    {
        return students.get(id);
    }

    @Override
    public List<StudentImpl> findAllStudents()
    {
        return new ArrayList<StudentImpl>(students.values());
    }

    @Override
    public int nextWorkshopId()
    {
        lastWorkshopId++;
        return lastWorkshopId;
    }

    @Override
    public void saveWorkshop(WorkshopImpl workshop)
    {
        workshops.put(workshop.getId(), workshop);
    }

    @Override
    public WorkshopImpl findWorkshop(Integer id)
    {
        return workshops.get(id);
    }

    @Override
    public List<WorkshopImpl> findAllWorkshops()
    {
        return new ArrayList<WorkshopImpl>(workshops.values());
    }

    @Override
    public int nextTeamId()
    {
        lastTeamId++;
        return lastTeamId;
    }

    @Override
    public void saveTeam(TeamImpl team)
    {
        teams.put(team.getId(), team);
    }

    @Override
    public TeamImpl findTeam(Integer id)
    {
        return teams.get(id);
    }

    @Override
    public List<TeamImpl> findAllTeams()
    {
        return new ArrayList<TeamImpl>(teams.values());
    }

    @PreDestroy
    public void logContentOnClose()
    {
        logger.info("The container is closing. The system holds {} students, {} teams and {} workshops",
                students.size(), teams.size(), workshops.size());
    }
}
