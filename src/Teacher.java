public class Teacher extends Instructor{
    public Teacher(String name, Character gender, Integer age){
        super(name, gender, age);
    }

    @Override
    public boolean canTeach(Subject subject){
        if (subject.getSpecialism() == 1 || subject.getSpecialism() == 2){
            return true;
        } else {
            return false;
        }
    }
}
