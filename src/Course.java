import java.util.ArrayList;
import java.util.Collections;

public class Course {
    private String name;
    private ArrayList<Double> categoryWeights;
    private ArrayList<String> categories;
    private ArrayList<Assignment> assignments;
    private ArrayList<String> letterGrades;
    private ArrayList<Double> cutoffs;

    public Course(String name) {
        this.name = name;
        this.categoryWeights = new ArrayList<>();
        this.categories = new ArrayList<>();
        this.assignments = new ArrayList<>();
        this.letterGrades = new ArrayList<>();
        this.cutoffs = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    // No upper limit to account for extra credit

    public boolean addCutoff(String letterGrade, double cutoff) {
        if (cutoff >= 0.0) {
            this.cutoffs.add(cutoff);
            this.letterGrades.add(letterGrade);
            return true;
        } else {
            return false;
        }
    }

    // Makes a method that returns the total so that the user can break out of the loop in main

    public double getTotal() {
        double total = 0.0;
        for (double w : categoryWeights) {
            total += w;
        }
        return total;
    }


    // Makes a boolean so user knows when cannot add a weight

    public boolean addCategory(String category, double weight) {
        if (weight > 0.0 && weight + getTotal() <= 100.0) {
            this.categoryWeights.add(weight);
            this.categories.add(category);
            return true;
        } else {
            return false;
        }
    }

    // Makes a boolean to add assignment so user knows if the assignment was successfully created
    public boolean addAssignment(Assignment assignment) {
        if (categories.contains(assignment.getCategory())) {
            this.assignments.add(assignment);
            return true;
        } else {
            return false;
        }
    }

    public double getCategoryGrade(String category) {
        boolean categoryHasAssignments = false;
        double totalScore = 0.0;
        double totalWorth = 0.0;
        if (categories.contains(category)) {
            for (Assignment assignment : assignments) {
                if (assignment.getCategory().equals(category)){
                    categoryHasAssignments = true;
                    totalScore += assignment.getScore();
                    totalWorth += assignment.getWorth();
                }
            }
            if (!categoryHasAssignments){
                return -1;
            }
        } else {
            return -1;
        }
        return totalScore /  totalWorth * 100;
    }

    public double getTotalGrade(){
        boolean courseHasGrades = false;
        double totalGrade = 0.0;
        double totalWeight = 0.0;
        for (int i = 0; i < categories.size(); i++){
            if (getCategoryGrade(categories.get(i)) >= 0){
                courseHasGrades = true;
                totalGrade += getCategoryGrade(categories.get(i)) * categoryWeights.get(i);
                totalWeight += categoryWeights.get(i);
            }
        }
        if (!courseHasGrades){
            return -1.0;
        }

        return totalGrade /  totalWeight;
    }

    public String getLetterGrade(){
        double grade = getTotalGrade();
        String letter = "";
        ArrayList<Double> cutoffsBelowGrade = new ArrayList<>();
        if (grade == -1) {
            return "The course has no graded assignments";
        }
        for (int i = 0; i < cutoffs.size(); i++){
            if (grade >= cutoffs.get(i)){
                cutoffsBelowGrade.add(cutoffs.get(i));
            }
        }
        if (cutoffsBelowGrade.isEmpty()){
            return "Your grade is below all cutoffs";
        }
        double highestCutoff = Collections.max(cutoffsBelowGrade);
        for  (int i = 0; i < letterGrades.size(); i++){
            if (cutoffs.get(i) == highestCutoff){
                letter = letterGrades.get(i);
            }
        }
        return letter;
    }

    // Returns cutoff for certain Letter Grade. If it isn't found, returns -1

    public double getCutoff(String letterGrade) {
        double gradeCutoff = -1;

        for (int i = 0; i < letterGrades.size(); i++) {
            if (letterGrade.equals(letterGrades.get(i))) {
                gradeCutoff = cutoffs.get(i);
            }
        }
        return gradeCutoff;
    }

    // Returns the total weight of categories with grades so to calculate current grade out of total
    public double getGradedWeight() {
        double totalWeight = 0.0;
        for (int i = 0; i < categories.size(); i++){
            if (getCategoryGrade(categories.get(i)) >= 0){
                totalWeight += categoryWeights.get(i);
            }
        }
        return totalWeight;
    }

    public double getPointsEarned() {
        // With nothing graded, getTotalGrade returns -1, which isn't a real grade
        if (getGradedWeight() == 0) {
            return 0;
        }
        return getTotalGrade() * getGradedWeight() / 100.0;
    }

    public double getPointsNeeded(String target) {
        return getCutoff(target) - getPointsEarned();
    }

    // Assumes zero on all ungraded categories
    public double getWorstCaseGrade() {
        return getPointsEarned();
    }

    // Assumes full marks, without extra credit, on all ungraded categories
    public double getBestCaseGrade() {
        return getPointsEarned() + (100 - getGradedWeight());
    }

    public String getCourseInfo() {
        String description = "";
        description += "COURSE," + name + "\n";
        description += "CATEGORIES,";

        for (int i = 0; i < categories.size(); i++){
            if (i != 0){
                description += ",";
            }
            description += categories.get(i) + ",";
            description += categoryWeights.get(i);
        }

        description += "\n";
        description += "CUTOFF,";

        for (int i = 0; i < letterGrades.size(); i++){
            if (i != 0){
                description += ",";
            }
            description += letterGrades.get(i) + ",";
            description += cutoffs.get(i);
        }

        description += "\n";

        for (Assignment assignment : assignments) {
            description += "ASSIGNMENT,";
            description += assignment.getName() + ",";
            description += assignment.getCategory() + ",";
            description +=  assignment.getScore()  + ",";
            description +=  assignment.getWorth();
            description += "\n";
        }


        return description;
    }
}

