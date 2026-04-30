public abstract class Instructor extends Person{
    private Course assignedCourse = null;

    public Instructor(String name, Character gender, Integer age){
        super(name, gender, age);
    }

    public void assignCourse(Course course){
        this.assignedCourse = course;
    }

    public void unassignCourse(){
        this.assignedCourse = null;
    }

    public Course getAssignedCourse(){
        return this.assignedCourse;
    }

    @Override
    public String toString() {
        return getName() + " (" + getGender() + ", " + getAge() + ")";
    }

    abstract boolean canTeach(Subject subject);
}
