package com.issae.library.media;

import com.issae.library.core.Media;
import com.issae.library.statistics.MediaVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an online quiz resource in the library.
 * 
 * Concrete Product in the Factory Method pattern.
 * Online quizzes are interactive assessment resources with questions,
 * time limits, and scoring mechanisms.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class OnlineQuiz extends Media {
    
    private static final long serialVersionUID = 1L;
    
    /** Number of questions in the quiz */
    private int questionCount;
    
    /** Time limit in minutes (0 = no limit) */
    private int timeLimitMinutes;
    
    /** Passing score percentage (0-100) */
    private int passingScore;
    
    /** Maximum number of attempts allowed (0 = unlimited) */
    private int maxAttempts;
    
    /** Indicates if answers are shown after completion */
    private boolean showAnswers;
    
    /** Indicates if the quiz is currently active/available */
    private boolean active;
    
    /** Difficulty level: EASY, MEDIUM, HARD */
    private DifficultyLevel difficulty;
    
    /** List of question IDs (simplified representation) */
    private List<String> questionIds;
    
    /**
     * Difficulty levels for quizzes.
     */
    public enum DifficultyLevel {
        EASY("Easy", 1),
        MEDIUM("Medium", 2),
        HARD("Hard", 3);
        
        private final String displayName;
        private final int weight;
        
        DifficultyLevel(String displayName, int weight) {
            this.displayName = displayName;
            this.weight = weight;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public int getWeight() {
            return weight;
        }
    }
    
    /**
     * Creates a new OnlineQuiz with the specified attributes.
     * 
     * @param title Quiz title
     * @param author Quiz creator
     * @param description Brief description
     * @param questionCount Number of questions
     * @param timeLimitMinutes Time limit in minutes
     */
    public OnlineQuiz(String title, String author, String description,
                      int questionCount, int timeLimitMinutes) {
        super(title, author, description);
        this.questionCount = questionCount;
        this.timeLimitMinutes = timeLimitMinutes;
        this.passingScore = 60;
        this.maxAttempts = 3;
        this.showAnswers = true;
        this.active = true;
        this.difficulty = DifficultyLevel.MEDIUM;
        this.questionIds = new ArrayList<>();
    }
    
    /**
     * Creates an OnlineQuiz with explicit ID (for import/deserialization).
     */
    public OnlineQuiz(String id, String title, String author, String description,
                      int questionCount, int timeLimitMinutes) {
        super(id, title, author, description);
        this.questionCount = questionCount;
        this.timeLimitMinutes = timeLimitMinutes;
        this.passingScore = 60;
        this.maxAttempts = 3;
        this.showAnswers = true;
        this.active = true;
        this.difficulty = DifficultyLevel.MEDIUM;
        this.questionIds = new ArrayList<>();
    }
    
    @Override
    public String getMediaType() {
        return "Online Quiz";
    }
    
    @Override
    public String getTypeSpecificInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Questions: ").append(questionCount).append("\n");
        sb.append("Time Limit: ").append(formatTimeLimit()).append("\n");
        sb.append("Passing Score: ").append(passingScore).append("%\n");
        sb.append("Difficulty: ").append(difficulty.getDisplayName()).append("\n");
        sb.append("Max Attempts: ").append(maxAttempts == 0 ? "Unlimited" : maxAttempts).append("\n");
        sb.append("Show Answers: ").append(showAnswers ? "Yes" : "No").append("\n");
        sb.append("Status: ").append(active ? "Active" : "Inactive").append("\n");
        return sb.toString();
    }
    
    @Override
    public void open() {
        System.out.println("Starting quiz: " + getTitle());
        System.out.println("Questions: " + questionCount + ", Time Limit: " + formatTimeLimit());
        System.out.println("Difficulty: " + difficulty.getDisplayName());
        // In a real implementation, this would open the quiz interface
    }
    
    @Override
    public void accept(MediaVisitor visitor) {
        visitor.visit(this);
    }
    
    /**
     * Formats time limit for display.
     */
    private String formatTimeLimit() {
        if (timeLimitMinutes == 0) return "No limit";
        if (timeLimitMinutes >= 60) {
            int hours = timeLimitMinutes / 60;
            int mins = timeLimitMinutes % 60;
            return mins > 0 ? hours + "h " + mins + "min" : hours + "h";
        }
        return timeLimitMinutes + " minutes";
    }
    
    /**
     * Checks if a score passes the quiz.
     * 
     * @param scorePercent The score percentage (0-100)
     * @return true if the score meets or exceeds the passing score
     */
    public boolean isPassing(int scorePercent) {
        return scorePercent >= passingScore;
    }
    
    /**
     * Adds a question ID to the quiz.
     * 
     * @param questionId The question identifier
     */
    public void addQuestion(String questionId) {
        questionIds.add(questionId);
        questionCount = questionIds.size();
    }
    
    /**
     * Removes a question ID from the quiz.
     * 
     * @param questionId The question identifier
     */
    public void removeQuestion(String questionId) {
        questionIds.remove(questionId);
        questionCount = questionIds.size();
    }
    
    // ==================== Getters and Setters ====================
    
    public int getQuestionCount() {
        return questionCount;
    }
    
    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }
    
    public int getTimeLimitMinutes() {
        return timeLimitMinutes;
    }
    
    public void setTimeLimitMinutes(int timeLimitMinutes) {
        this.timeLimitMinutes = timeLimitMinutes;
    }
    
    public int getPassingScore() {
        return passingScore;
    }
    
    public void setPassingScore(int passingScore) {
        this.passingScore = Math.max(0, Math.min(100, passingScore));
    }
    
    public int getMaxAttempts() {
        return maxAttempts;
    }
    
    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }
    
    public boolean isShowAnswers() {
        return showAnswers;
    }
    
    public void setShowAnswers(boolean showAnswers) {
        this.showAnswers = showAnswers;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public DifficultyLevel getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(DifficultyLevel difficulty) {
        this.difficulty = difficulty;
    }
    
    public List<String> getQuestionIds() {
        return new ArrayList<>(questionIds);
    }
}
