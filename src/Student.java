import java.util.ArrayList;

public class Student extends Person{
    ArrayList<Integer> certificates = new ArrayList<>();
    Course currentCourse = null; //Variable used to track the student current enrolled course

    public Student(String name, Character gender, Integer age){
        super(name, gender, age);
    }

    public void graduate(Subject subject){
        this.certificates.add(subject.getID());
    }

    public ArrayList<Integer> getCertificates(){
        return this.certificates;
    }

    public boolean hasCertificate(Subject subject){
        if (certificates.contains(subject.getID())){
            return true;
        } else {
            return false;
        }
    }

    /*Update variable currentCourse, setting the variable to a course*/
    public void setCurrentCourse(Course course){
        this.currentCourse = course;
    }

    /*Update variable currentCourse, unassigning the course from the student*/
    public void removeCurrentCourse(){
        this.currentCourse = null;
    }

    /*Used to check whether the student is currently enrolled in a course*/
    public Course getCurrentCourse(){
        return this.currentCourse;
    }

    @Override
    public String toString() {
        return getName() + " (" + getGender() + ", " + getAge() + ")";
    }
}
