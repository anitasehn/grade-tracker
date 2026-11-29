# Grade Tracker
 
A Java command-line tool that tracks your course grades and shows what you need to reach a target grade.
 
## The Problem

Course grades depend on category weights and cutoffs, so it can be hard to tell where you stand. Grade Tracker keeps your courses in one place and shows your current grade and the average you need on the remaining work, early enough to do something about it.
 
## How It Works
 
1. You add a course with category weights (totaling 100) and letter grade cutoffs.
2. You enter each assignment's category, score, and worth.
3. The program calculates your current weighted grade and letter grade.
4. For a target letter grade, it shows the average you need on the remaining work, or whether the target is already secured or impossible.
5. It also shows your worst case (zero on the remaining work) and best case (full marks, without extra credit).
`GradeTracker` handles the menu, input, saving, and loading. `Course` stores a course's data and does the grade calculations. `Assignment` stores and validates one score.
 
![System diagram](SystemDiagram.png)
 
## Tech Stack
 
- **Language:** Java (JDK 25), command line
- **Libraries:** Java standard library only (`IO`, `ArrayList`, `Collections`, `java.io`)
- **Data storage:** a comma-separated text file, `courses.txt`
- **Tools:** IntelliJ IDEA, Git, GitHub
## Setup
 
You need [JDK 25](https://www.oracle.com/java/technologies/downloads/) and [Git](https://git-scm.com/downloads). In a terminal, run:
 
```
git clone https://github.com/anitasehn/grade-tracker.git
cd grade-tracker
javac -d out src/*.java
java -cp out GradeTracker
```
 
**Saving:** choose `6` (Quit) to save. Closing the program any other way loses the changes from that session. Saved courses load the next time you run the program from the same folder.
 
## Example Run
 
PASTE_REAL_TERMINAL_OUTPUT_HERE
 
## Limitations
 
- A category with at least one score is treated as fully graded in the target and best/worst case results.
- Course names, category names, and letter grades are case-sensitive when you type them again.
- Names cannot contain commas.
- Courses and scores cannot be edited or deleted in the program.

## Roadmap
 
- [x] Add a course with category weights and grade cutoffs
- [x] Enter scores for each assignment
- [x] Calculate the current weighted grade and letter grade
- [x] "What do I need" calculator for a target grade
- [x] Save and load courses from a file
- [x] Best-case and worst-case grade projection (Schedule feature)
- [ ] Edit or delete a score or course
- [ ] Special rules such as "drop the lowest homework"
- [ ] Overview of all courses with a GPA estimate


## Demo
 
Video walkthrough: PASTE_VIDEO_LINK_HERE
 
