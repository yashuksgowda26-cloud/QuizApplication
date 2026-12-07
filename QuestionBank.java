import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Question bank for the Quiz Master application.
 * Each question has four options and a zero-based correct-answer index.
 */
public class QuestionBank {
    public static final int QUESTIONS_PER_QUIZ = 10;

    public static class Question {
        public final String text;
        public final String[] options;
        public final int correctAnswer;

        public Question(String text, String[] options, int correctAnswer) {
            this.text = text;
            this.options = options;
            this.correctAnswer = correctAnswer;
        }
    }

    private static final List<Question> QUESTIONS = createQuestions();

    private static List<Question> createQuestions() {
        List<Question> questions = new ArrayList<>();
        questions.add(new Question("What is Java?", new String[] {"Programming Language", "Operating System", "Web Browser", "Database"}, 0));
        questions.add(new Question("Who developed Java?", new String[] {"Dennis Ritchie", "James Gosling", "Guido van Rossum", "Bjarne Stroustrup"}, 1));
        questions.add(new Question("In which year was Java officially released?", new String[] {"1990", "1992", "1995", "2000"}, 2));
        questions.add(new Question("Which company originally developed Java?", new String[] {"Microsoft", "Sun Microsystems", "Google", "IBM"}, 1));
        questions.add(new Question("What is the extension of a Java source file?", new String[] {".class", ".java", ".py", ".txt"}, 1));
        questions.add(new Question("What is the extension of compiled Java bytecode files?", new String[] {".java", ".exe", ".class", ".obj"}, 2));
        questions.add(new Question("Which method is the entry point of a standard Java application?", new String[] {"start()", "run()", "main()", "execute()"}, 2));
        questions.add(new Question("Which keyword is used to create an object in Java?", new String[] {"class", "new", "object", "create"}, 1));
        questions.add(new Question("Which symbol is used to terminate a statement in Java?", new String[] {":", ",", ";", "."}, 2));
        questions.add(new Question("Java is primarily a ______ language.", new String[] {"Platform-dependent", "Platform-independent", "Machine-only", "Assembly"}, 1));
        questions.add(new Question("What is JVM?", new String[] {"Java Variable Method", "Java Virtual Machine", "Java Visual Machine", "Java Verified Method"}, 1));
        questions.add(new Question("What is JDK?", new String[] {"Java Development Kit", "Java Design Kit", "Java Data Kernel", "Java Debug Kernel"}, 0));
        questions.add(new Question("What is JRE?", new String[] {"Java Runtime Environment", "Java Run Executor", "Java Read Environment", "Java Runtime Engine"}, 0));
        questions.add(new Question("Which component executes Java bytecode?", new String[] {"Compiler", "JVM", "Editor", "Browser"}, 1));
        questions.add(new Question("Which command compiles a Java program?", new String[] {"java", "javac", "compile", "run"}, 1));
        questions.add(new Question("Which command runs a compiled Java program?", new String[] {"javac", "java", "execute", "start"}, 1));
        questions.add(new Question("What does JIT stand for?", new String[] {"Java Internal Tool", "Just In Time", "Java Integration Technology", "Just Internal Translation"}, 1));
        questions.add(new Question("Which of these is included in the JDK?", new String[] {"Development tools", "Only games", "Only database", "Only browser"}, 0));
        questions.add(new Question("What is the main purpose of the JVM?", new String[] {"Write source code", "Execute bytecode", "Design websites", "Store files"}, 1));
        questions.add(new Question("Which tool generates Java bytecode?", new String[] {"JVM", "JRE", "Java compiler", "Operating system"}, 2));
        questions.add(new Question("How many primitive data types are available in Java?", new String[] {"6", "7", "8", "9"}, 2));
        questions.add(new Question("Which data type is commonly used to store whole numbers?", new String[] {"float", "int", "double", "char"}, 1));
        questions.add(new Question("Which data type stores a single character?", new String[] {"String", "int", "char", "boolean"}, 2));
        questions.add(new Question("Which data type stores true or false values?", new String[] {"int", "boolean", "char", "float"}, 1));
        questions.add(new Question("What is the size of an int in Java?", new String[] {"8 bits", "16 bits", "32 bits", "64 bits"}, 2));
        questions.add(new Question("Which operator is used to find the remainder?", new String[] {"/", "%", "*", "//"}, 1));
        questions.add(new Question("Which operator checks equality?", new String[] {"=", "==", "!=", ">="}, 1));
        questions.add(new Question("What is the result of 10 + 5 * 2?", new String[] {"30", "20", "25", "15"}, 1));
        questions.add(new Question("Which keyword declares a constant variable?", new String[] {"static", "const", "final", "fixed"}, 2));
        questions.add(new Question("Which operator represents logical AND?", new String[] {"||", "&&", "!", "<"}, 1));
        questions.add(new Question("What does OOP stand for?", new String[] {"Object-Oriented Programming", "Open Operating Program", "Object Operating Process", "Online Object Programming"}, 0));
        questions.add(new Question("Which keyword is used to define a class?", new String[] {"object", "class", "define", "structure"}, 1));
        questions.add(new Question("What is an object?", new String[] {"Blueprint of a class", "Instance of a class", "Method", "Variable only"}, 1));
        questions.add(new Question("How many main pillars of OOP are commonly recognized?", new String[] {"2", "3", "4", "5"}, 2));
        questions.add(new Question("Which concept hides implementation details and exposes essential features?", new String[] {"Inheritance", "Abstraction", "Compilation", "Looping"}, 1));
        questions.add(new Question("Which concept allows one class to acquire properties and behavior from another class?", new String[] {"Encapsulation", "Inheritance", "Abstraction", "Compilation"}, 1));
        questions.add(new Question("Which keyword is used for class inheritance in Java?", new String[] {"implements", "extends", "inherits", "super"}, 1));
        questions.add(new Question("What is polymorphism?", new String[] {"One name, many forms", "One class only", "Data hiding", "Code deletion"}, 0));
        questions.add(new Question("Which keyword refers to the current object?", new String[] {"super", "this", "self", "current"}, 1));
        questions.add(new Question("Which keyword prevents a class from being extended?", new String[] {"static", "final", "private", "abstract"}, 1));
        questions.add(new Question("Which keyword declares a method that does not return a value?", new String[] {"null", "void", "static", "empty"}, 1));
        questions.add(new Question("What is a constructor primarily used for?", new String[] {"Initializing a new object", "Repeating a loop", "Declaring a package", "Handling an exception"}, 0));
        questions.add(new Question("Can constructors be overloaded in Java?", new String[] {"Yes", "No", "Only in abstract classes", "Only in interfaces"}, 0));
        questions.add(new Question("Which reference type can refer to an object of its subclass?", new String[] {"A superclass type", "A primitive type", "A package name", "A constructor"}, 0));
        questions.add(new Question("Which keywords are used together to handle an exception?", new String[] {"try and catch", "class and new", "if and else", "break and continue"}, 0));
        questions.add(new Question("Which block is commonly used for cleanup code that should run whether an exception occurs or not?", new String[] {"try", "catch", "finally", "throw"}, 2));
        questions.add(new Question("Which keyword explicitly throws an exception?", new String[] {"throws", "throw", "catch", "try"}, 1));
        questions.add(new Question("Which package is automatically imported in every Java source file?", new String[] {"java.util", "java.io", "java.lang", "java.net"}, 2));
        questions.add(new Question("Which collection can grow or shrink dynamically?", new String[] {"ArrayList", "int", "char", "boolean"}, 0));
        questions.add(new Question("Which keyword is used when a class implements an interface?", new String[] {"extends", "implements", "interface", "import"}, 1));
        return questions;
    }

    /** Returns a shuffled batch of 10 questions without duplicates in that batch. */
    public static List<Question> getRandomBatch() {
        List<Question> shuffled = new ArrayList<>(QUESTIONS);
        Collections.shuffle(shuffled);
        return new ArrayList<>(shuffled.subList(0, Math.min(QUESTIONS_PER_QUIZ, shuffled.size())));
    }

    /** Returns the total number of questions in the question bank. */
    public static int getTotalQuestions() {
        return QUESTIONS.size();
    }
}
