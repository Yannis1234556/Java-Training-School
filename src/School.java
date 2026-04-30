import java.util.*;

public class School {
    private String name = null;
    private ArrayList<Student> students;
    private ArrayList<Instructor> instructors;
    private ArrayList<Subject> subjects;
    private ArrayList<Course> courses;

    public School(String name) {
        this.name = name;
        this.students = new ArrayList<>();
        this.instructors = new ArrayList<>();
        this.subjects = new ArrayList<>();
        this.courses = new ArrayList<>();
    }

    public String getName() {
        return this.name;
    }

    public void add(Student student) {
        this.students.add(student);
    }

    public void add(Instructor instructor) {
        this.instructors.add(instructor);
    }

    public void add(Subject subject) {
        this.subjects.add(subject);
    }

    public void add(Course course) {
        this.courses.add(course);
    }

    public void remove(Student student) {
        this.students.remove(student);
    }

    public void remove(Instructor instructor) {
        this.instructors.remove(instructor);
    }

    public void remove(Subject subject) {
        this.subjects.remove(subject);
    }

    public void remove(Course course) {
        this.courses.remove(course);
    }

    public ArrayList<Student> getStudents() {
        return this.students;
    }

    public ArrayList<Instructor> getInstructors() {
        return this.instructors;
    }

    public ArrayList<Subject> getSubjects() {
        return this.subjects;
    }

    public ArrayList<Course> getCourses() {
        return this.courses;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("School: ").append(name).append("\n\n");
        sb.append("Number of Students: ").append(students.size()).append("\n");
        sb.append("Number of Instructors: ").append(instructors.size()).append("\n\n");

        sb.append("Subjects:\n");
        for (Subject s : subjects) {
            sb.append("\n  ").append(s).append(":\n");
            for (Course c : courses) {
                if (c.getSubject().equals(s)) {
                    sb.append("    Course: ").append(c).append("\n");
                    for (Instructor i : instructors) {
                        if (i.getAssignedCourse().equals(c)) {
                            sb.append("      Instructor: ").append(i).append("\n");
                            break;
                        }
                    }
                    sb.append("      Students:\n");
                    for (Student stu : c.getStudents()) {
                        sb.append("           - ").append(stu).append("\n");
                    }
                    sb.append("\n");
                }
            }
        }
        return sb.toString();
    }

    public void aDayAtSchool() {
        for (Subject s : subjects) {
            boolean hasCourse = false;

            for (Course c : courses) {
                if (c.getSubject() == s && !c.isCancelled()) {
                    hasCourse = true;
                    break;
                }
            }

            if (!hasCourse) {
                courses.add(new Course(s, 2));
            }
        }

        for (Course c : courses) {
            if (!c.hasInstructor()) {
                for (Instructor i : instructors) {
                    if (i.getAssignedCourse() == null && i.canTeach(c.getSubject())) {
                        c.setInstructor(i);
                        break;
                    }
                }
            }
        }

        for (Student s : students) {
            if (s.getCurrentCourse() == null) {
                for (Course c : courses) {
                    if (!s.hasCertificate(c.getSubject())) {
                        if (c.enrolStudent(s)) {
                            break;
                        }
                    }
                }
            }
        }

        for (Course c : courses) {
            c.aDayPasses();
        }

        Iterator<Course> it = courses.iterator();
        while (it.hasNext()) {
            Course c = it.next();

            if (c.isCancelled() || c.getStatus() == 0) {
                it.remove();
            }
        }
    }
}
