public class OOTrainer extends Teacher{
    public OOTrainer(String name, Character gender, Integer age){
        super(name, gender, age);
    }

    @Override
    public boolean canTeach(Subject subject){
        if (subject.getSpecialism() == 1 || subject.getSpecialism() == 2 || subject.getSpecialism() == 3){
            return true;
        } else {
            return false;
        }
    }
}
