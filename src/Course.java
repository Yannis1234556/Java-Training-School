import java.util.ArrayList;

public class Course {
    private Subject subject = null;
    private Integer daysUntilStarts = null;
    private Integer daysToRun = null;

    public Course(Subject subject, Integer daysUntilStarts){
        this.subject = subject;
        this.daysUntilStarts = daysUntilStarts;
        this.daysToRun = subject.getDuration();
    }

    /*Allow to set the variable daysToRun, help with loading the simulation of .save.txt*/
    public void setDaysToRun(int days){
        this.daysToRun = days;
    }

    public Subject getSubject(){
        return this.subject;
    }

    /*Getting the variable daysUntilStarts, help with saving the simulation (case course)*/
    public Integer getDaysUntilStarts(){
        return this.daysUntilStarts;
    }

    /*Getting the variable daysToRun, help with saving the simulation (case course)*/
    public Integer getDaysToRun(){
        return this.daysToRun;
    }

    public Integer getStatus(){
        if (daysToRun == 0){
            return 0;
        } else if (daysUntilStarts > 0){
            return (-daysUntilStarts);
        } else {
            return daysToRun;
        }
    }

    private boolean cancelled = false;

    public void aDayPasses(){
        if (this.cancelled){
            return;
        }

        if (daysUntilStarts > 0){
            daysUntilStarts -= 1;
            if (this.daysUntilStarts == 0){
                if (this.enrollment.size() == 0 || this.instructor == null){
                    if (this.instructor != null){
                        this.instructor.unassignCourse();
                        this.instructor = null;
                    }

                    this.enrollment.clear();

                    this.cancelled = true;
                }
            }
        } else if (daysToRun > 0){
            daysToRun -= 1;
            if (daysToRun == 0) {
                System.out.println("This course is finished");
                for (Integer n = 0; n < this.enrollment.size(); n++) {
                    Student s = this.enrollment.get(n);
                    s.graduate(this.subject);
                    s.removeCurrentCourse();
                }
                if (this.instructor != null){
                    this.instructor.unassignCourse();
                    this.instructor = null;
                }
                this.enrollment.clear();
            }
        }
    }

    ArrayList<Student> enrollment = new ArrayList<>();

    public boolean enrolStudent(Student student){
        if (this.cancelled || daysUntilStarts <= 0 || enrollment.size() == 3 || student.getCurrentCourse() != null){
            if (student.getCurrentCourse() != null){
                throw new IllegalStateException("Cannot enrol student: the student is currently enrolled in another course");
            }

            if (this.cancelled){
                throw new IllegalStateException("Cannot enrol student: the course is cancelled");
            }

            if (daysUntilStarts == 0){
                throw new IllegalStateException("Cannot enrol student: the course has already started");
            }

            if (enrollment.size() == 3){
                throw new IllegalStateException("Cannot enrol student: the course is full");
            }

            throw new IllegalStateException("Cannot enrol student");
        } else {
            this.enrollment.add(student);
            student.setCurrentCourse(this);
            return true;
        }
    }

    /*Enrol Student without any condition, help with loading the configuration of .save.txt files*/
    public void reEnrolStudent(Student student){
        this.enrollment.add(student);
        student.setCurrentCourse(this);
    }

    public void removeStudent(Student student){
        this.enrollment.remove(student);
        student.removeCurrentCourse();
    }

    public Integer getSize(){
        return this.enrollment.size();
    }

    public ArrayList<Student> getStudents(){
        return this.enrollment;
    }

    private Instructor instructor = null;

    public boolean setInstructor(Instructor instructor){
        if (instructor.canTeach(this.subject)){
            this.instructor = instructor;
            instructor.assignCourse(this);
            return true;
        } else {
            throw new IllegalStateException("Instructor cannot teach this subject");
        }
    }

    public void removeInstructor(){
        this.instructor = null;
    }

    public boolean hasInstructor(){
        if (this.instructor != null){
            return true;
        } else {
            return false;
        }
    }

    public boolean isCancelled(){
        return this.cancelled;
    }

    @Override
    public String toString() {
        return "Course on " + subject.getDescription() + " (ID " + subject.getID() + ")";
    }
}
