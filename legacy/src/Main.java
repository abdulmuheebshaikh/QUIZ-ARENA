
import model.*;
import game.QuizEngine;
import game.Leaderboard;
import java.util.Arrays;

public class Main {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("       QUIZ ARENA");
        System.out.println("================================");

        // Create players
        Player player1 = new Player(
            "Muheeb", "muheeb@gmail.com", "12345"
        );

        Player player2 = new Player(
            "Player2", "player2@gmail.com", "67890"
        );

        // Create Quiz Engine
        QuizEngine quiz = new QuizEngine();

        // Register players
        quiz.registerPlayer(player1);
        quiz.registerPlayer(player2);

        // Add Question 1
        quiz.addQuestion(new Question(
            1,
            "Which keyword is used for inheritance in Java?",
            Arrays.asList("implements", "extends", "import", "super"),
            "extends",
            "Java",
            "Easy"
        ));

        // Add Question 2
        quiz.addQuestion(new Question(
            2,
            "Which data structure follows FIFO?",
            Arrays.asList("Stack", "Queue", "Tree", "Graph"),
            "Queue",
            "DSA",
            "Easy"
        ));

        // Start Quiz
        quiz.startQuiz();

        // Question 1
        System.out.println("\nQuestion 1:");

        System.out.println(
            quiz.getCurrentQuestion().getQuestionText()
        );

        System.out.println("Muheeb: "
            + quiz.submitAnswer(player1, "extends"));

        System.out.println("Player2: "
            + quiz.submitAnswer(player2, "Stack"));

        quiz.nextQuestion();

        // Question 2
        System.out.println("\nQuestion 2:");

        System.out.println(
            quiz.getCurrentQuestion().getQuestionText()
        );

        System.out.println("Muheeb: "
            + quiz.submitAnswer(player1, "Queue"));

        System.out.println("Player2: "
            + quiz.submitAnswer(player2, "Queue"));

        quiz.nextQuestion();

        // Generate Leaderboard
        Leaderboard leaderboard = new Leaderboard();

        leaderboard.generateLeaderboard(quiz.getScores());

        // Display Leaderboard
        leaderboard.displayLeaderboard();

        System.out.println("\nQuiz Finished: " + quiz.isFinished());

        System.out.println("\n================================");
        System.out.println("       THANK YOU FOR PLAYING");
        System.out.println("================================");
    }
}
