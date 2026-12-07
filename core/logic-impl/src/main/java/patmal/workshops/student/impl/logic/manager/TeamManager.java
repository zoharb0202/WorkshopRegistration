package patmal.workshops.student.impl.logic.manager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.ArrayList;
import java.util.List;

public class TeamManager
{
    private static final Logger logger = LogManager.getLogger(TeamManager.class);

    private final WorkshopRepository repository;

    public TeamManager(WorkshopRepository repository)
    {
        this.repository = repository;
    }

    public TeamImpl createTeam(String name, WorkshopImpl workshop, List<String> members)
    {
        if (members == null || members.isEmpty())
        {
            throw reject("A team must have at least one student");
        }

        List<Student> teamStudents = new ArrayList<Student>();
        for (String studentId : members)
        {
            StudentImpl student = repository.findStudent(studentId);
            if (student == null)
            {
                throw reject("There is no student with the id '" + studentId + "'");
            }
            if (teamStudents.contains(student))
            {
                throw reject("The student '" + studentId + "' appears more than once in the team");
            }
            if (!student.isFree())
            {
                throw reject("The student '" + studentId + "' is already in the team " + student.getTeamName());
            }
            teamStudents.add(student);
        }

        TeamImpl team = new TeamImpl(repository.nextTeamId(), name, workshop, teamStudents);
        for (Student student : teamStudents)
        {
            ((StudentImpl) student).setTeam(team);
        }
        repository.saveTeam(team);
        logger.info("Team created: {} in workshop {} with students {}", team, workshop, teamStudents);
        return team;
    }

    public TeamImpl getTeam(Integer id)
    {
        return repository.findTeam(id);
    }

    public List<Team> getTeams()
    {
        return new ArrayList<Team>(repository.findAllTeams());
    }

    public List<Student> getStudentsOfWorkshop(Integer workshopId)
    {
        List<Student> result = new ArrayList<Student>();
        WorkshopImpl workshop = repository.findWorkshop(workshopId);
        if (workshop == null)
        {
            return result;
        }

        for (TeamImpl team : repository.findAllTeams())
        {
            if (team.getWorkshop() == workshop)
            {
                result.addAll(team.getStudents());
            }
        }
        return result;
    }

    public List<Student> getStudentsOfInstructor(String instructorId)
    {
        List<Student> result = new ArrayList<Student>();
        InstructorImpl instructor = repository.findInstructor(instructorId);
        if (instructor == null)
        {
            return result;
        }

        for (Workshop workshop : instructor.getWorkshops())
        {
            for (Student student : getStudentsOfWorkshop(workshop.getId()))
            {
                if (!result.contains(student))
                {
                    result.add(student);
                }
            }
        }
        return result;
    }

    private IllegalArgumentException reject(String message)
    {
        logger.warn("Rejected: {}", message);
        return new IllegalArgumentException(message);
    }
}
