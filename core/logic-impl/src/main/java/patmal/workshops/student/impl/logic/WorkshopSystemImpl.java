package patmal.workshops.student.impl.logic;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.manager.ExportManager;
import patmal.workshops.student.impl.logic.manager.ImportManager;
import patmal.workshops.student.impl.logic.manager.InstructorManager;
import patmal.workshops.student.impl.logic.manager.StudentManager;
import patmal.workshops.student.impl.logic.manager.TeamManager;
import patmal.workshops.student.impl.logic.manager.WorkshopManager;
import patmal.workshops.student.impl.logic.repository.InMemoryWorkshopRepository;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.io.File;
import java.util.List;

public class WorkshopSystemImpl implements WorkshopSystem
{
    private final InstructorManager instructorManager;
    private final StudentManager studentManager;
    private final WorkshopManager workshopManager;
    private final TeamManager teamManager;
    private final ExportManager exportManager;
    private final ImportManager importManager;

    public WorkshopSystemImpl()
    {
        WorkshopRepository repository = new InMemoryWorkshopRepository();
        instructorManager = new InstructorManager(repository);
        studentManager = new StudentManager(repository);
        workshopManager = new WorkshopManager(repository);
        teamManager = new TeamManager(repository);
        exportManager = new ExportManager(repository);
        importManager = new ImportManager(studentManager);
    }

    @Override
    public Instructor createInstructor(String id, String name, String email)
    {
        return instructorManager.createInstructor(id, name, email);
    }

    @Override
    public Workshop createWorkshop(String name, String description)
    {
        return workshopManager.createWorkshop(name, description);
    }

    @Override
    public void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop)
    {
        InstructorImpl theInstructor = instructorManager.getRegisteredInstructor(instructor);
        WorkshopImpl theWorkshop = workshopManager.getRegisteredWorkshop(workshop, "The workshop is not registered in the system");
        workshopManager.associateWithInstructor(theWorkshop, theInstructor);
    }

    @Override
    public Student createStudent(String id, String name, String email)
    {
        return studentManager.createStudent(id, name, email);
    }

    @Override
    public Team createTeam(String name, Workshop workshop, List<String> members)
    {
        WorkshopImpl theWorkshop = workshopManager.getRegisteredWorkshop(workshop, "The workshop of the team is not registered in the system");
        return teamManager.createTeam(name, theWorkshop, members);
    }

    @Override
    public List<Team> getTeams()
    {
        return teamManager.getTeams();
    }

    // an unknown id is not an error: getX(id) returns null and getStudentsOfX(id) returns an empty list
    @Override
    public Team getTeam(Integer id)
    {
        return teamManager.getTeam(id);
    }

    @Override
    public List<Student> getStudents()
    {
        return studentManager.getStudents();
    }

    @Override
    public Student getStudent(String id)
    {
        return studentManager.getStudent(id);
    }

    @Override
    public List<Workshop> getWorkshops()
    {
        return workshopManager.getWorkshops();
    }

    @Override
    public Workshop getWorkshop(Integer id)
    {
        return workshopManager.getWorkshop(id);
    }

    @Override
    public List<Instructor> getInstructors()
    {
        return instructorManager.getInstructors();
    }

    @Override
    public Instructor getInstructor(String id)
    {
        return instructorManager.getInstructor(id);
    }

    @Override
    public List<Student> getFreeStudents()
    {
        return studentManager.getFreeStudents();
    }

    @Override
    public List<Student> getStudentsOfInstructor(String instructorId)
    {
        return teamManager.getStudentsOfInstructor(instructorId);
    }

    @Override
    public List<Student> getStudentsOfWorkshop(Integer workshopId)
    {
        return teamManager.getStudentsOfWorkshop(workshopId);
    }

    @Override
    public void exportInstructorsDataToJson(File targetFileName)
    {
        exportManager.exportInstructors(targetFileName);
    }

    @Override
    public void exportStudentsDataToJson(File targetFileName)
    {
        exportManager.exportStudents(targetFileName);
    }

    @Override
    public void exportTeamsDataToJson(File targetFileName)
    {
        exportManager.exportTeams(targetFileName);
    }

    @Override
    public List<Student> importStudentDataFromFile(File source)
    {
        return importManager.importStudents(source);
    }
}
