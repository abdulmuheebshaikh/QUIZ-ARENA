
package model;

import java.util.ArrayList;
import java.util.List;

public class Question {

    private int questionId;
    private String questionText;
    private List<String> options;
    private String correctAnswer;
    private String category;
    private String difficulty;

    public Question(int questionId, String questionText,
                    List<String> options, String correctAnswer,
                    String category, String difficulty) {

        if (options == null || options.size() != 4) {
            throw new IllegalArgumentException(
                "A question must have exactly 4 options."
            );
        }

        if (!options.contains(correctAnswer)) {
            throw new IllegalArgumentException(
                "Correct answer must be one of the options."
            );
        }

        this.questionId = questionId;
        this.questionText = questionText;
        this.options = new ArrayList<>(options);
        this.correctAnswer = correctAnswer;
        this.category = category;
        this.difficulty = difficulty;
    }

    public int getQuestionId() {
        return questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public List<String> getOptions() {
        return new ArrayList<>(options);
    }

    public String getCategory() {
        return category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public boolean checkAnswer(String answer) {
        return correctAnswer.equalsIgnoreCase(answer);
    }
}
