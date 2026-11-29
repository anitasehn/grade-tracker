import java.io.*;
import java.util.ArrayList;

public class GradeTracker {

    // Asks again so that a typing mistake doesn't crash the program
    public static double readDouble(String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(IO.readln(prompt));
                if (Double.isFinite(value)) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // The message below covers this and non-finite values
            }
            IO.println("Please enter a valid number.");
        }
    }

    public static int readPositiveInt(String prompt) {
        while (true) {
            try {
                int value = Integer.parseInt(IO.readln(prompt).trim());
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // The message below covers this and values below 1
            }
            IO.println("Please enter a whole number above 0.");
        }
    }

    // Commas separate values in courses.txt, so a comma in a name would break loading
    public static String readName(String prompt) {
        while (true) {
            String name = IO.readln(prompt).trim();
            if (!name.isEmpty() && !name.contains(",")) {
                return name;
            }
            IO.println("Please enter a name without commas.");
        }
    }




    // Searches for a course inside a course list

    public static Course courseSearcher(ArrayList<Course> courses) {
        IO.println("Courses Added: ");
        for (int i = 0; i < courses.size(); i++) {
            IO.println(courses.get(i).getName());
        }
        String courseName = IO.readln("Enter course name: ");
        courseName.trim();

        for (Course course : courses) {
            if (courseName.equals(course.getName())) {
                return course;
            }
        }
        return null;
    }

    public static void saveCourses(ArrayList<Course> courses) {
        try (PrintWriter out = new PrintWriter(new FileWriter("courses.txt"))){
            for (Course course : courses) {
                out.print(course.getCourseInfo());
            }
        } catch (IOException e) {
            IO.println("Could not read the file.");
        }
    }

    // First exception is empty to account for first time user

    public static void loadCourses(ArrayList<Course> courses) {
        try (BufferedReader in = new BufferedReader(new FileReader("courses.txt"))) {
            String line;
            Course course = null;

            while ((line = in.readLine()) != null) {
                String[] parts = line.split(",");
                String label = parts[0];
                if (label.equals("COURSE")) {
                    course = new Course(parts[1]);
                    courses.add(course);
                } else if (label.equals("CATEGORIES")) {
                    for (int i = 1; i < parts.length; i+=2) {
                        course.addCategory(parts[i], Double.parseDouble(parts[i+1]));
                    }
                } else if (label.equals("CUTOFF")) {
                    for (int i = 1; i < parts.length; i+=2) {
                        course.addCutoff(parts[i], Double.parseDouble(parts[i+1]));
                    }
                } else if (label.equals("ASSIGNMENT")) {
                    String name = parts[1];
                    String category = parts[2];
                    double worth = Double.parseDouble(parts[4]);
                    double score = Double.parseDouble(parts[3]);
                    Assignment assignment = new Assignment(name, category, score, worth);
                    course.addAssignment(assignment);
                }

            }
        } catch (FileNotFoundException e) {

        }  catch (IOException e) {
            IO.println("Could not read the file.");
        }
    }


    public static void main() {

        IO.println("Hello, student!");


        String command = "0";
        ArrayList<Course> courses = new ArrayList<>();

        loadCourses(courses);


        while (!(command.equals("6"))) {
            IO.println("Menu:");
            IO.println("1. Add course");
            IO.println("2. Add assignment");
            IO.println("3. Calculate current grade");
            IO.println("4. What do I need to achieve target grade?");
            IO.println("5. Best and worst case projection");
            IO.println("6. Quit");
            command = IO.readln("Select a number: ");
            command = command.trim();

            if (command.equals("1")) {
                String courseName = readName("Enter a course name: ");
                Course course = new Course(courseName);

                // Uses a while loop because total weight needs to be 100;
                // Adds the categories to the course;

                while ((Math.abs(100 - course.getTotal())) > 0.00001) {
                    String categoryName = IO.readln("Enter category name: ");
                    double categoryWeight = readDouble("Enter category weight: ");
                    boolean add = course.addCategory(categoryName, categoryWeight);

                    if (!add) {
                        IO.println("Invalid weight.");
                    } else {
                        IO.println("The category has been added.");
                    }
                }

                // Adds the grades cutoffs
                // Used a for loop with a predetermined number of letter grades; If cutoff is rejected, i--
                // ignores the try

                int quant = readPositiveInt("How many letter grades are there? ");
                for (int i = 0; i < quant; i++) {
                    String grade = IO.readln("Enter a letter grade: ");
                    double gradeCutoff = readDouble("Enter the letter grade cutoff: ");
                    if (course.addCutoff(grade, gradeCutoff)) {
                        IO.println("The grade has been added.");
                    } else {
                        IO.println("The cutoff is not valid.");
                        i--;
                    }
                }
                courses.add(course);
                IO.println("The course has been added");

            } else if (command.equals("2")) {
                Course course = courseSearcher(courses);
                if (!(course == null)) {
                    String assignmentName = readName("Enter assignment name: ");
                    double assignmentWorth = readDouble("Enter assignment worth: ");
                    String assignmentCategory = readName("Enter category name: ");
                    double assignmentGrade = readDouble("Enter assignment grade: ");
                    try {
                        Assignment assignment = new Assignment(assignmentName, assignmentCategory, assignmentGrade, assignmentWorth);
                        if (course.addAssignment(assignment)) {
                            IO.println("The assignment has been added.");
                        } else {
                            IO.println("This category does not exist.");
                        }
                    } catch (IllegalArgumentException e) {
                        IO.println("Invalid assignment.");
                    }
                } else {
                    IO.println("The course does not exist.");
                }
            } else if (command.equals("3")) {
                Course course = courseSearcher(courses);
                if (!(course == null)) {
                    double grade = course.getTotalGrade();
                    String letterGrade = course.getLetterGrade();
                    if (grade != -1) {
                        IO.println("Your current score is " + String.format("%.2f", grade) + "%.");
                        IO.println("Letter grade: " + letterGrade + ".");
                    } else {
                        IO.println("This course has no graded assignments.");
                    }
                } else {
                    IO.println("The course does not exist.");
                }
            } else if (command.equals("4")) {
                Course course = courseSearcher(courses);
                if (!(course == null)) {
                    String targetGrade = IO.readln("Enter target grade: ");
                    targetGrade = targetGrade.trim();
                    if (course.getCutoff(targetGrade) == -1) {
                        IO.println("Invalid target grade.");
                    } else {
                        double needed = course.getPointsNeeded(targetGrade);
                        double avgPercentageNeeded = needed * 100 / (100 - course.getGradedWeight());
                        if (needed <= 0) {
                            IO.println("Congrats! The target grade has already been reached.");
                        } else if (avgPercentageNeeded > 100) {
                            IO.println("The target grade is impossible.");
                        } else {
                            IO.println("You need " + String.format("%.2f", avgPercentageNeeded) + "% average on remaining " +
                                    "work to reach target grade.");
                        }
                    }
                } else {
                    IO.println("The course does not exist.");
                }

            } else if (command.equals("5")) {
                Course course = courseSearcher(courses);
                if (course != null) {
                    IO.println("Worst case: " + String.format("%.2f", course.getWorstCaseGrade()) + "%");
                    IO.println("Best case: " + String.format("%.2f", course.getBestCaseGrade()) + "%");
                } else {
                    IO.println("The course does not exist.");
                }
            }else if (command.equals("6")) {
                saveCourses(courses);
            } else {
                IO.println("Invalid command.");
            }
        }


    }
}



