package game;

import model.Player;
import model.Question;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class QuizEngine {

    // Submission result constants
    public static final int INVALID_SUBMISSION = -1;
    public static final int ALREADY_ANSWERED = -2;
    public static final int CORRECT_ANSWER = 100;
    public static final int WRONG_ANSWER = 0;

    private List<Question> questions;
    private Map<Player, Integer> scores;
    private Set<Player> answeredPlayers;

    private int currentQuestionIndex;
    private boolean started;
    private boolean finished;

    // Constructor
    public QuizEngine() {
        questions = new ArrayList<>();
        scores = new LinkedHashMap<>();
        answeredPlayers = new HashSet<>();

        currentQuestionIndex = 0;
        started = false;
        finished = false;
    }

    // Add a question
    public synchronized void addQuestion(Question question) {

        if (started) {
            System.out.println("Cannot add questions after starting!");
            return;
        }

        if (question != null) {
            questions.add(question);
        }
    }

    // Register players
    public synchronized void registerPlayer(Player player) {

        if (started) {
            System.out.println("Quiz has already started!");
            return;
        }

        if (player != null) {
            scores.putIfAbsent(player, 0);
        }
    }

    // Start the quiz
    public synchronized boolean startQuiz() {

        if (questions.isEmpty() || scores.size() < 2) {
            System.out.println(
                "At least 1 question and 2 players are required!"
            );
            return false;
        }

        started = true;
        System.out.println("Quiz Started!");

        return true;
    }

    // Get current question
    public synchronized Question getCurrentQuestion() {

        if (!started || finished) {
            return null;
        }

        return questions.get(currentQuestionIndex);
    }

    // Submit an answer
    public synchronized int submitAnswer(
            Player player, String answer) {

        if (!started || finished || player == null
                || !scores.containsKey(player) || answer == null) {
            return INVALID_SUBMISSION;
        }

        if (answeredPlayers.contains(player)) {
            return ALREADY_ANSWERED;
        }

        answeredPlayers.add(player);

        Question question = questions.get(currentQuestionIndex);

        if (question.checkAnswer(answer)) {

            scores.put(player, scores.get(player) + 100);

            return CORRECT_ANSWER;
        }

        return WRONG_ANSWER;
    }

    // Check whether every player has answered
    public synchronized boolean allPlayersAnswered() {

        return !scores.isEmpty()
                && answeredPlayers.size() == scores.size();
    }

    // Move to the next question
    public synchronized boolean nextQuestion() {

        if (!started || finished || !allPlayersAnswered()) {
            return false;
        }

        if (currentQuestionIndex + 1 >= questions.size()) {
            finished = true;
            System.out.println("Quiz Completed!");
            return false;
        }

        currentQuestionIndex++;
        answeredPlayers.clear();

        return true;
    }

    // Get player scores
    public synchronized Map<Player, Integer> getScores() {
        return new LinkedHashMap<>(scores);
    }

    public synchronized boolean isStarted() {
        return started;
    }

    public synchronized boolean isFinished() {
        return finished;
    }

    public synchronized int getCurrentQuestionNumber() {
        return currentQuestionIndex + 1;
    }

    public synchronized int getTotalQuestions() {
        return questions.size();
    }
}