public class GUITrainer extends Teacher{
    public GUITrainer(String name, Character gender, Integer age){
        super(name, gender, age);
    }

    @Override
    public boolean canTeach(Subject subject){
        if (subject.getSpecialism() == 1 || subject.getSpecialism() == 2 || subject.getSpecialism() == 4){
            return true;
        } else {
            return false;
        }
    }
}
