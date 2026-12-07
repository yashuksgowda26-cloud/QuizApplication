import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Question bank for the Quiz Master application.
 * Each question has four options, a zero-based correct-answer index, and an explanation.
 */
public class QuestionBank {
    public static final int QUESTIONS_PER_QUIZ = 10;

    public static class Question {
        public final String text;
        public final String[] options;
        public final int correctAnswer;
        public final String explanation;

        public Question(String text, String[] options, int correctAnswer, String explanation) {
            this.text = text;
            this.options = options;
            this.correctAnswer = correctAnswer;
            this.explanation = explanation;
        }
    }

    private static final List<Question> QUESTIONS = createQuestions();

    private static List<Question> createQuestions() {
        List<Question> questions = new ArrayList<>();
        questions.add(new Question("What is Java?",
                new String[] {"Programming Language", "Operating System", "Web Browser", "Database"}, 0,
                "Java is a high-level, class-based, object-oriented programming language."));
        questions.add(new Question("Who developed Java?",
                new String[] {"Dennis Ritchie", "James Gosling", "Guido van Rossum", "Bjarne Stroustrup"}, 1,
                "James Gosling led the team at Sun Microsystems that created Java."));
        questions.add(new Question("In which year was Java officially released?",
                new String[] {"1990", "1992", "1995", "2000"}, 2,
                "Sun Microsystems officially released Java 1.0 in 1995."));
        questions.add(new Question("Which company originally developed Java?",
                new String[] {"Microsoft", "Sun Microsystems", "Google", "IBM"}, 1,
                "Sun Microsystems developed Java before Oracle acquired Sun in 2010."));
        questions.add(new Question("What is the extension of a Java source file?",
                new String[] {".class", ".java", ".py", ".txt"}, 1,
                "Human-readable Java source code is always saved with a .java extension."));
        questions.add(new Question("What is the extension of compiled Java bytecode files?",
                new String[] {".java", ".exe", ".class", ".obj"}, 2,
                "Compiling a .java file produces platform-neutral bytecode in a .class file."));
        questions.add(new Question("Which method is the entry point of a standard Java application?",
                new String[] {"start()", "run()", "main()", "execute()"}, 2,
                "The JVM looks for public static void main(String[] args) to begin execution."));
        questions.add(new Question("Which keyword is used to create an object in Java?",
                new String[] {"class", "new", "object", "create"}, 1,
                "The 'new' keyword allocates memory on the heap and invokes a constructor."));
        questions.add(new Question("Which symbol is used to terminate a statement in Java?",
                new String[] {":", ",", ";", "."}, 2,
                "Every simple statement in Java must end with a semicolon (;)."));
        questions.add(new Question("Java is primarily a ______ language.",
                new String[] {"Platform-dependent", "Platform-independent", "Machine-only", "Assembly"}, 1,
                "Compiled bytecode runs on any OS that has a JVM ('Write Once, Run Anywhere')."));
        questions.add(new Question("What is JVM?",
                new String[] {"Java Variable Method", "Java Virtual Machine", "Java Visual Machine", "Java Verified Method"}, 1,
                "The Java Virtual Machine executes compiled Java bytecode on the host machine."));
        questions.add(new Question("What is JDK?",
                new String[] {"Java Development Kit", "Java Design Kit", "Java Data Kernel", "Java Debug Kernel"}, 0,
                "The JDK bundles the JRE along with compilers and tools needed to build Java apps."));
        questions.add(new Question("What is JRE?",
                new String[] {"Java Runtime Environment", "Java Run Executor", "Java Read Environment", "Java Runtime Engine"}, 0,
                "The JRE provides the JVM and core libraries required to run Java programs."));
        questions.add(new Question("Which component executes Java bytecode?",
                new String[] {"Compiler", "JVM", "Editor", "Browser"}, 1,
                "The JVM interprets or JIT-compiles bytecode into native machine instructions."));
        questions.add(new Question("Which command compiles a Java program?",
                new String[] {"java", "javac", "compile", "run"}, 1,
                "'javac' invokes the Java compiler to turn .java source files into .class files."));
        questions.add(new Question("Which command runs a compiled Java program?",
                new String[] {"javac", "java", "execute", "start"}, 1,
                "The 'java' launcher starts the JVM and loads the specified class."));
        questions.add(new Question("What does JIT stand for?",
                new String[] {"Java Internal Tool", "Just In Time", "Java Integration Technology", "Just Internal Translation"}, 1,
                "The Just-In-Time compiler converts hot bytecode into native machine code at runtime."));
        questions.add(new Question("Which of these is included in the JDK?",
                new String[] {"Development tools", "Only games", "Only database", "Only browser"}, 0,
                "The JDK includes javac, javadoc, jar, debuggers, and the full JRE."));
        questions.add(new Question("What is the main purpose of the JVM?",
                new String[] {"Write source code", "Execute bytecode", "Design websites", "Store files"}, 1,
                "The JVM loads, verifies, and executes compiled Java bytecode."));
        questions.add(new Question("Which tool generates Java bytecode?",
                new String[] {"JVM", "JRE", "Java compiler", "Operating system"}, 2,
                "The Java compiler (javac) translates source code into JVM bytecode."));
        questions.add(new Question("How many primitive data types are available in Java?",
                new String[] {"6", "7", "8", "9"}, 2,
                "Java has 8 primitives: byte, short, int, long, float, double, boolean, and char."));
        questions.add(new Question("Which data type is commonly used to store whole numbers?",
                new String[] {"float", "int", "double", "char"}, 1,
                "'int' is the default 32-bit signed integer type for whole numbers."));
        questions.add(new Question("Which data type stores a single character?",
                new String[] {"String", "int", "char", "boolean"}, 2,
                "'char' stores a single 16-bit Unicode character in single quotes."));
        questions.add(new Question("Which data type stores true or false values?",
                new String[] {"int", "boolean", "char", "float"}, 1,
                "'boolean' represents logical truth values and accepts only true or false."));
        questions.add(new Question("What is the size of an int in Java?",
                new String[] {"8 bits", "16 bits", "32 bits", "64 bits"}, 2,
                "An int is always 32 bits (4 bytes) in Java, regardless of the underlying OS."));
        questions.add(new Question("Which operator is used to find the remainder?",
                new String[] {"/", "%", "*", "//"}, 1,
                "The modulus operator (%) returns the remainder of integer or floating-point division."));
        questions.add(new Question("Which operator checks equality?",
                new String[] {"=", "==", "!=", ">="}, 1,
                "'==' compares values/references for equality, whereas '=' performs assignment."));
        questions.add(new Question("What is the result of 10 + 5 * 2?",
                new String[] {"30", "20", "25", "15"}, 1,
                "Multiplication has higher precedence than addition, so 5 * 2 = 10, then 10 + 10 = 20."));
        questions.add(new Question("Which keyword declares a constant variable?",
                new String[] {"static", "const", "final", "fixed"}, 2,
                "A 'final' variable can only be assigned once; 'const' is reserved but unused."));
        questions.add(new Question("Which operator represents logical AND?",
                new String[] {"||", "&&", "!", "<"}, 1,
                "'&&' is short-circuit logical AND; it returns true only if both operands are true."));
        questions.add(new Question("What does OOP stand for?",
                new String[] {"Object-Oriented Programming", "Open Operating Program", "Object Operating Process", "Online Object Programming"}, 0,
                "OOP organizes software around objects that combine state (fields) and behavior (methods)."));
        questions.add(new Question("Which keyword is used to define a class?",
                new String[] {"object", "class", "define", "structure"}, 1,
                "The 'class' keyword introduces a class blueprint declaration."));
        questions.add(new Question("What is an object?",
                new String[] {"Blueprint of a class", "Instance of a class", "Method", "Variable only"}, 1,
                "A class is the blueprint, while an object is a concrete runtime instance of it."));
        questions.add(new Question("How many main pillars of OOP are commonly recognized?",
                new String[] {"2", "3", "4", "5"}, 2,
                "The four pillars are Encapsulation, Abstraction, Inheritance, and Polymorphism."));
        questions.add(new Question("Which concept hides implementation details and exposes essential features?",
                new String[] {"Inheritance", "Abstraction", "Compilation", "Looping"}, 1,
                "Abstraction focuses on what an object does rather than how it does it."));
        questions.add(new Question("Which concept allows one class to acquire properties and behavior from another class?",
                new String[] {"Encapsulation", "Inheritance", "Abstraction", "Compilation"}, 1,
                "Inheritance lets a subclass reuse and extend fields and methods of a superclass."));
        questions.add(new Question("Which keyword is used for class inheritance in Java?",
                new String[] {"implements", "extends", "inherits", "super"}, 1,
                "A class uses 'extends' to inherit from a superclass (and 'implements' for interfaces)."));
        questions.add(new Question("What is polymorphism?",
                new String[] {"One name, many forms", "One class only", "Data hiding", "Code deletion"}, 0,
                "Polymorphism allows the same method or reference type to behave differently across types."));
        questions.add(new Question("Which keyword refers to the current object?",
                new String[] {"super", "this", "self", "current"}, 1,
                "'this' references the current instance, resolving shadowing or passing itself."));
        questions.add(new Question("Which keyword prevents a class from being extended?",
                new String[] {"static", "final", "private", "abstract"}, 1,
                "Marking a class 'final' (like String) stops any other class from subclassing it."));
        questions.add(new Question("Which keyword declares a method that does not return a value?",
                new String[] {"null", "void", "static", "empty"}, 1,
                "'void' specifies that a method performs work without returning a value."));
        questions.add(new Question("What is a constructor primarily used for?",
                new String[] {"Initializing a new object", "Repeating a loop", "Declaring a package", "Handling an exception"}, 0,
                "Constructors run when an object is instantiated to set up its initial state."));
        questions.add(new Question("Can constructors be overloaded in Java?",
                new String[] {"Yes", "No", "Only in abstract classes", "Only in interfaces"}, 0,
                "A class can define multiple constructors as long as their parameter lists differ."));
        questions.add(new Question("Which reference type can refer to an object of its subclass?",
                new String[] {"A superclass type", "A primitive type", "A package name", "A constructor"}, 0,
                "Upcasting allows a superclass variable to hold a reference to any subclass instance."));
        questions.add(new Question("Which keywords are used together to handle an exception?",
                new String[] {"try and catch", "class and new", "if and else", "break and continue"}, 0,
                "Risky code goes inside 'try', and matching exceptions are handled in 'catch'."));
        questions.add(new Question("Which block is commonly used for cleanup code that should run whether an exception occurs or not?",
                new String[] {"try", "catch", "finally", "throw"}, 2,
                "The 'finally' block always runs after try/catch, even when an exception is thrown."));
        questions.add(new Question("Which keyword explicitly throws an exception?",
                new String[] {"throws", "throw", "catch", "try"}, 1,
                "'throw' throws an exception instance; 'throws' declares exceptions in a method signature."));
        questions.add(new Question("Which package is automatically imported in every Java source file?",
                new String[] {"java.util", "java.io", "java.lang", "java.net"}, 2,
                "Core classes like String, Math, and Object live in java.lang and need no import."));
        questions.add(new Question("Which collection can grow or shrink dynamically?",
                new String[] {"ArrayList", "int", "char", "boolean"}, 0,
                "Unlike fixed-size arrays, ArrayList resizes automatically as elements are added or removed."));
        questions.add(new Question("Which keyword is used when a class implements an interface?",
                new String[] {"extends", "implements", "interface", "import"}, 1,
                "A class uses 'implements' to fulfill the contract defined by an interface."));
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