public class Person {
    private String name = null;
    private Character gender = null;
    private Integer age = null;

    public Person(String name, Character gender, Integer age){
        this.name = name;
        this.gender = gender;
        this.age = age;
    }

    public String getName(){
        return this.name;
    }

    public Character getGender(){
        return this.gender;
    }

    public void setAge(int age){
        this.age = age;
    }

    public Integer getAge(){
        return this.age;
    }
}
