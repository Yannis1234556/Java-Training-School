import java.util.ArrayList;
import java.util.List;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Random;
import java.io.FileWriter;
import java.io.PrintWriter;

public class Administrator {
    private Integer savedDays = null;
    private boolean savedFileBool = false;
    private Integer totalRunDay;

    public static void main(String[] args){

        if (args.length < 2) {
            System.out.println("Usage: java Administrator <configFile> <days>");
            return;
        }

        String configFile = args[0];
        int days = Integer.parseInt(args[1]);

        Administrator admin = new Administrator();
        if (configFile.endsWith(".save.txt")){
            admin.loadSavedSimulation(configFile);
        } else {
            admin.loadConfiguration(configFile);
        }

        admin.run(days);

        String baseFilename = configFile;
        if (configFile.endsWith(".save.txt")){
            baseFilename = configFile.substring(0, configFile.length() - 9);
            admin.saveSimulation(baseFilename);
        } else {
            baseFilename = configFile.substring(0, configFile.length() - 4);
            admin.saveSimulation(baseFilename);
        }
    }

    private School school;

    /*loading a .save.txt simulation, configurating more cases (e.g. course, enrol, assign, day, etc)*/
    public void loadSavedSimulation(String filename){
        this.savedFileBool = true;

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))){
            String line;
            while ((line = reader.readLine()) != null){
                line = line.trim();
                if (line.isEmpty()){
                    System.out.println("Error from reading the line (empty line): " + line);
                    continue;
                }

                String[] parts = line.split(":", 2);
                if (parts.length < 2) {
                    throw new IllegalArgumentException("Malformed line: " + line);
                }

                String type = parts[0].trim();
                String data = parts[1].trim();

                switch (type.toLowerCase()){
                    case "school":
                        if (data == null || data.trim().isEmpty()) {
                            throw new IllegalArgumentException("Invalid school name: " + line);
                        }
                        school = new School(data);
                        break;

                    case "subject":
                        String[] subParts = data.split(",");
                        if (subParts.length != 4){
                            System.out.println("Invalid subject format: " + line);
                            continue;
                        }
                        String description = subParts[0].trim();
                        try {
                            int subjectID = Integer.parseInt(subParts[1].trim());
                            int specialismID = Integer.parseInt(subParts[2].trim());
                            int duration = Integer.parseInt(subParts[3].trim());
                            Subject subject = new Subject(subjectID, specialismID, duration, description);
                            school.add(subject);
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }
                        break;

                    case "student":
                        String[] stuParts = data.split(",");
                        if (stuParts.length != 3){
                            System.out.println("Invalid student format: " + line);
                            continue;
                        }
                        String stuName = stuParts[0].trim();
                        char stuGender = stuParts[1].trim().charAt(0);
                        try {
                            int stuAge = Integer.parseInt(stuParts[2].trim());
                            Student student = new Student(stuName, stuGender, stuAge);
                            school.add(student);
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }
                        break;

                    case "teacher":
                    case "demonstrator":
                    case "ootrainer":
                    case "guitrainer":
                        String[] insParts = data.split(",");
                        if (insParts.length != 3){
                            System.out.println("Invalid instructor format: " + line);
                            continue;
                        }
                        String insName = insParts[0].trim();
                        char insGender = insParts[1].trim().charAt(0);
                        try{
                            int insAge = Integer.parseInt(insParts[2].trim());
                            Instructor instructor = null;
                            switch (type.toLowerCase()){
                                case "teacher":
                                    instructor = new Teacher(insName, insGender, insAge);
                                    break;
                                case "demonstrator":
                                    instructor = new Demonstrator(insName, insGender, insAge);
                                    break;
                                case "ootrainer":
                                    instructor = new OOTrainer(insName, insGender, insAge);
                                    break;
                                case "guitrainer":
                                    instructor = new GUITrainer(insName, insGender, insAge);
                                    break;
                                default:
                                    throw new IllegalArgumentException("Unknown instructor type: " + type);
                            }
                            if (instructor != null){
                                school.add(instructor);
                                break;
                            }
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }

                    case "course":
                        String[] crParts = data.split(",");
                        if (crParts.length != 3){
                            System.out.println("Invalid course format: " + line);
                            continue;
                        }
                        try{
                            int crID = Integer.parseInt(crParts[0].trim());
                            int crUntilStart = Integer.parseInt(crParts[1].trim());
                            int crToRun = Integer.parseInt(crParts[2].trim());
                            for (Subject subj : school.getSubjects()){
                                if (crID == subj.getID()){
                                    Course c = new Course(subj, crUntilStart);
                                    c.setDaysToRun(crToRun);
                                    school.add(c);
                                }
                            }
                            break;
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }

                    case "enrol":
                        String[] enrolParts = data.split(",");
                        if (enrolParts.length != 4){
                            System.out.println("Invalid enrolment format: " + line);
                            continue;
                        }
                        String enrolName = enrolParts[0].trim();
                        char enrolGender = enrolParts[1].trim().charAt(0);
                        try {
                            int enrolAge = Integer.parseInt(enrolParts[2].trim());
                            int enrolID = Integer.parseInt(enrolParts[3].trim());
                            for (Course c : school.getCourses()){
                                if (enrolID == c.getSubject().getID()){
                                    for (Student s : school.getStudents()){
                                        if (s.getName().equals(enrolName) && s.getGender() == enrolGender && s.getAge() == enrolAge){
                                            c.reEnrolStudent(s);
                                        }
                                    }
                                }
                            }
                            break;
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }

                    case "assign":
                        String[] assignParts = data.split(",");
                        if (assignParts.length != 4){
                            System.out.println("Invalid assignment format: " + line);
                            continue;
                        }
                        String assignName = assignParts[0].trim();
                        char assignGender = assignParts[1].trim().charAt(0);
                        try{
                            int assignAge = Integer.parseInt(assignParts[2].trim());
                            int assignID = Integer.parseInt(assignParts[3].trim());
                            for (Course c : school.getCourses()){
                                if (assignID == c.getSubject().getID()){
                                    for (Instructor i : school.getInstructors()){
                                        if (i.getName().equals(assignName) && i.getGender() == assignGender && i.getAge() == assignAge){
                                            c.setInstructor(i);
                                        }
                                    }
                                }
                            }
                            break;
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }

                    case "certificate":
                        String[] certificateParts = data.split(",");
                        if (certificateParts.length != 4){
                            System.out.println("Invalid certificate format: " + line);
                            continue;
                        }
                        String certificateName = certificateParts[0].trim();
                        char certificateGender = certificateParts[1].trim().charAt(0);
                        try {
                            int certificateAge = Integer.parseInt(certificateParts[2].trim());
                            int certificateID = Integer.parseInt(certificateParts[3].trim());
                            for (Student s : school.getStudents()){
                                if (s.getName().equals(certificateName) && s.getGender() == certificateGender && s.getAge() == certificateAge){
                                    for (Subject subj : school.getSubjects()){
                                        if (certificateID == subj.getID()){
                                            s.graduate(subj);
                                        }
                                    }
                                }
                            }
                            break;
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }

                    case "day":
                        try{
                            int days = Integer.parseInt(data.trim());
                            this.savedDays = days;
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }

                    default:
                        System.out.println("Unknown type in configuration: " + type);
                        break;
                }
            }
        } catch (Exception e) {
            System.out.println("Error from loading the configuration file...: " + e.getMessage());
        }
    }

    public void loadConfiguration(String filename){
        this.savedFileBool = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))){
            String line;
            while ((line = reader.readLine()) != null){
                line = line.trim();
                if (line.isEmpty()){
                    System.out.println("Error from reading the line (empty line): " + line);
                    continue;
                }

                String[] parts = line.split(":", 2);
                if (parts.length < 2) {
                    throw new IllegalArgumentException("Malformed line: " + line);
                }

                String type = parts[0].trim();
                String data = parts[1].trim();

                switch (type.toLowerCase()){
                    case "school":
                        if (data == null || data.trim().isEmpty()) {
                            throw new IllegalArgumentException("Invalid school name: " + line);
                        }
                        school = new School(data);
                        break;

                    case "subject":
                        String[] subParts = data.split(",");
                        if (subParts.length != 4){
                            System.out.println("Invalid subject format: " + line);
                            continue;
                        }
                        String description = subParts[0].trim();
                        try {
                            int subjectID = Integer.parseInt(subParts[1].trim());
                            int specialismID = Integer.parseInt(subParts[2].trim());
                            int duration = Integer.parseInt(subParts[3].trim());
                            Subject subject = new Subject(subjectID, specialismID, duration, description);
                            school.add(subject);
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }
                        break;

                    case "student":
                        String[] stuParts = data.split(",");
                        if (stuParts.length != 3){
                            System.out.println("Invalid student format: " + line);
                            continue;
                        }
                        String stuName = stuParts[0].trim();
                        char stuGender = stuParts[1].trim().charAt(0);
                        try {
                            int stuAge = Integer.parseInt(stuParts[2].trim());
                            Student student = new Student(stuName, stuGender, stuAge);
                            school.add(student);
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }
                        break;

                    case "teacher":
                    case "demonstrator":
                    case "ootrainer":
                    case "guitrainer":
                        String[] insParts = data.split(",");
                        if (insParts.length != 3){
                            System.out.println("Invalid instructor format: " + line);
                            continue;
                        }
                        String insName = insParts[0].trim();
                        char insGender = insParts[1].trim().charAt(0);
                        try {
                            int insAge = Integer.parseInt(insParts[2].trim());
                            Instructor instructor = null;
                            switch (type.toLowerCase()){
                                case "teacher":
                                    instructor = new Teacher(insName, insGender, insAge);
                                    break;
                                case "demonstrator":
                                    instructor = new Demonstrator(insName, insGender, insAge);
                                    break;
                                case "ootrainer":
                                    instructor = new OOTrainer(insName, insGender, insAge);
                                    break;
                                case "guitrainer":
                                    instructor = new GUITrainer(insName, insGender, insAge);
                                    break;
                                default:
                                    throw new IllegalArgumentException("Unknown instructor type: " + type);
                            }
                            if (instructor != null){
                                school.add(instructor);
                                break;
                            }
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid number in line: " + line);
                        }
                        break;

                    default:
                        System.out.println("Unknown type in configuration: " + type);
                        break;
                }
            }
        } catch (Exception e) {
            System.out.println("There is an error from loading the configuration file...: " + e.getMessage());
        }
    }

    public void run(){
        int newStudents = (int)(Math.random() * 3);
        Random rand = new Random();
        String[] names = {"Jo", "Morgan", "Ari", "Rowan", "Kai", "Noa", "Marley", "Ren", "Avery", "Jamie", "Taylor", "Lee", "Sam", "Eli", "Charlie"};

        for (int i = 0; i < newStudents; i++){
            String randomName = names[rand.nextInt(names.length)];
            char randomGender = rand.nextBoolean() ? 'M' : 'F';
            int randomAge = 1 + rand.nextInt(100);
            Student s = new Student(randomName, randomGender, randomAge);
            school.add(s);
        }

        if (Math.random() < 0.20){
            String randomName = names[rand.nextInt(names.length)];
            char randomGender = rand.nextBoolean() ? 'M' : 'F';
            int randomAge = 1 + rand.nextInt(100);
            school.add(new Teacher(randomName, randomGender, randomAge));
        }

        if (Math.random() < 0.10){
            String randomName = names[rand.nextInt(names.length)];
            char randomGender = rand.nextBoolean() ? 'M' : 'F';
            int randomAge = 1 + rand.nextInt(100);
            school.add(new Demonstrator(randomName, randomGender, randomAge));
        }

        if (Math.random() < 0.05){
            String randomName = names[rand.nextInt(names.length)];
            char randomGender = rand.nextBoolean() ? 'M' : 'F';
            int randomAge = 1 + rand.nextInt(100);
            school.add(new OOTrainer(randomName, randomGender, randomAge));
        }

        if (Math.random() < 0.05){
            String randomName = names[rand.nextInt(names.length)];
            char randomGender = rand.nextBoolean() ? 'M' : 'F';
            int randomAge = 1 + rand.nextInt(100);
            school.add(new GUITrainer(randomName, randomGender, randomAge));
        }

        school.aDayAtSchool();

        List<Instructor> instructorsToRemove = new ArrayList<>();

        for (Instructor i : school.getInstructors()){
            if (i.getAssignedCourse() == null){
                if (Math.random() < 0.20){
                    instructorsToRemove.add(i);
                }
            }
        }

        for (Instructor i : instructorsToRemove){
            if (i.getAssignedCourse() != null){
                i.getAssignedCourse().removeInstructor();
                i.unassignCourse();
            }
            school.remove(i);
        }

        List<Student> studentsToRemove = new ArrayList<>();
        boolean hasAllCertificates = true;

        for (Student s : school.getStudents()) {
            hasAllCertificates = true;
            for (Subject subj : school.getSubjects()) {
                if (!s.hasCertificate(subj)) {
                    hasAllCertificates = false;
                    break;
                }
            }

            if (hasAllCertificates) {
                studentsToRemove.add(s);
            } else {
                if (Math.random() < 0.05) {
                    studentsToRemove.add(s);
                }
            }

        }
        for (Student s : studentsToRemove){
            if (s.getCurrentCourse() != null){
                s.getCurrentCourse().removeStudent(s);
            }

            school.remove(s);
        }
    }

    public void run(int days){
        if (this.savedFileBool){
            for (int n = 0; n<days; n++){
                run();

                System.out.println("Day " + (this.savedDays+n+1));

                System.out.println("Courses: ");
                for (Course c : school.getCourses()){
                    System.out.println(c + ": ");
                    System.out.println("Status: " + c.getStatus());
                    System.out.println("Enrolled Students: " + c.getStudents());
                }

                System.out.println("Students: ");
                for (Student s : school.getStudents()) {
                    System.out.println(s + ": ");
                    System.out.println("Certificates: " + s.getCertificates());
                    for (Course c : school.getCourses()){
                        if (c.getStudents().contains(s)){
                            System.out.println("Enrolled Course: " + c);
                        }
                    }
                }

                System.out.println("Instructors: ");
                for (Instructor i : school.getInstructors()){
                    System.out.println( i + ": ");
                    System.out.println("Assigned Course: " + i.getAssignedCourse());
                }
            }

            this.totalRunDay = this.savedDays + days;

        } else {
            for (int n = 0; n<days; n++){
                run();

                System.out.println("Day " + (n+1));

                System.out.println("Courses: ");
                for (Course c : school.getCourses()){
                    System.out.println(c + ": ");
                    System.out.println("Status: " + c.getStatus());
                    System.out.println("Enrolled Students: " + c.getStudents());
                }

                System.out.println("Students: ");
                for (Student s : school.getStudents()) {
                    System.out.println(s + ": ");
                    System.out.println("Certificates: " + s.getCertificates());
                    for (Course c : school.getCourses()){
                        if (c.getStudents().contains(s)){
                            System.out.println("Enrolled Course: " + c);
                        }
                    }
                }

                System.out.println("Instructors: ");
                for (Instructor i : school.getInstructors()){
                    System.out.println( i + ": ");
                    System.out.println("Assigned Course: " + i.getAssignedCourse());
                }
            }

            this.totalRunDay = days;
        }
    }

    public void saveSimulation(String filename){
        String saveFile;
        if (filename.endsWith(".save.txt")) {
            saveFile = filename;
        } else if (filename.endsWith(".txt")) {
            saveFile = filename.substring(0, filename.length() - 4) + ".save.txt";
        } else {
            saveFile = filename + ".save.txt";
        }

        try (PrintWriter writer = new PrintWriter (new FileWriter(saveFile))){
            writer.println("School:" + school.getName());

            for (Subject s : school.getSubjects()){
                writer.println("subject:" +
                        s.getDescription() + "," +
                        s.getID() + "," +
                        s.getSpecialism() + "," +
                        s.getDuration());
            }

            for (Student s : school.getStudents()){
                writer.println("student:" +
                        s.getName() + "," +
                        s.getGender() + "," +
                        s.getAge());
            }

            for (Instructor i : school.getInstructors()){
                writer.println(i.getClass().getSimpleName() + ":" +
                        i.getName() + "," +
                        i.getGender() + "," +
                        i.getAge());
            }

            for (Course c : school.getCourses()){
                writer.println("course:" +
                        c.getSubject().getID() + "," +
                        c.getDaysUntilStarts() + "," +
                        c.getDaysToRun());

                for (Student s : c.getStudents()){
                    writer.println("enrol:" +
                            s.getName() + ',' +
                            s.getGender() + "," +
                            s.getAge() + "," +
                            c.getSubject().getID());

                }

                for (Instructor i : school.getInstructors()){
                    if (i.getAssignedCourse() == c){
                        writer.println("assign:" +
                                i.getName() + "," +
                                i.getGender() + "," +
                                i.getAge() + "," +
                                i.getAssignedCourse().getSubject().getID());
                    }
                }
            }

            for (Student s : school.getStudents()){
                for (Integer cert : s.getCertificates()){
                    writer.println("certificate:" +
                            s.getName() + "," +
                            s.getGender() + "," +
                            s.getAge() + "," +
                            cert);
                }
            }

            writer.println("day:" + this.totalRunDay);

            System.out.println("Simulation saved to " + saveFile);
        } catch (Exception e) {
            System.out.println("Error in saving the simulation: " + e.getMessage());
        }
    }
}
