public class Subject {
    private Integer id = null;
    private Integer specialism = null;
    private Integer duration = null;
    private String description = null;

    public Subject(Integer id, Integer specialism, Integer duration, String description){
        this.id = id;
        this.specialism = specialism;
        this.duration = duration;
        this.description = description;
    }

    public Integer getID(){
        return this.id;
    }

    public Integer getSpecialism(){
        return this.specialism;
    }

    public Integer getDuration(){
        return this.duration;
    }

    public String getDescription(){
        return this.description;
    }

    public void setDescription(String description){
        this.description = description;
    }
}
