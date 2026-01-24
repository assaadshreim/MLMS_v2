package com.issae.library.media;

import com.issae.library.core.Media;
import com.issae.library.media.OnlineQuiz.DifficultyLevel;

/**
 * Concrete Factory for creating OnlineQuiz objects.
 * 
 * Concrete Creator in the Factory Method pattern.
 * Encapsulates the creation logic specific to OnlineQuiz media.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class OnlineQuizFactory extends MediaFactory {
    
    /** Default question count */
    private static final int DEFAULT_QUESTION_COUNT = 10;
    
    /** Default time limit in minutes */
    private static final int DEFAULT_TIME_LIMIT = 30;
    
    @Override
    public Media createMedia(String title, String author, String description) {
        return new OnlineQuiz(title, author, description, DEFAULT_QUESTION_COUNT, DEFAULT_TIME_LIMIT);
    }
    
    @Override
    public Media createMedia(String title, String author, String description, 
                             Object... additionalParams) {
        int questionCount = DEFAULT_QUESTION_COUNT;
        int timeLimit = DEFAULT_TIME_LIMIT;
        
        // Parse additional parameters if provided
        if (additionalParams.length >= 1 && additionalParams[0] instanceof Integer) {
            questionCount = (Integer) additionalParams[0];
        }
        if (additionalParams.length >= 2 && additionalParams[1] instanceof Integer) {
            timeLimit = (Integer) additionalParams[1];
        }
        
        OnlineQuiz quiz = new OnlineQuiz(title, author, description, questionCount, timeLimit);
        
        // Handle optional passing score
        if (additionalParams.length >= 3 && additionalParams[2] instanceof Integer) {
            quiz.setPassingScore((Integer) additionalParams[2]);
        }
        
        // Handle optional difficulty level
        if (additionalParams.length >= 4 && additionalParams[3] instanceof DifficultyLevel) {
            quiz.setDifficulty((DifficultyLevel) additionalParams[3]);
        }
        
        // Handle optional max attempts
        if (additionalParams.length >= 5 && additionalParams[4] instanceof Integer) {
            quiz.setMaxAttempts((Integer) additionalParams[4]);
        }
        
        return quiz;
    }
    
    /**
     * Convenience method to create an OnlineQuiz with specific parameters.
     * 
     * @param title Quiz title
     * @param author Quiz creator
     * @param description Brief description
     * @param questionCount Number of questions
     * @param timeLimitMinutes Time limit in minutes
     * @return A new OnlineQuiz instance
     */
    public OnlineQuiz createQuiz(String title, String author, String description,
                                  int questionCount, int timeLimitMinutes) {
        return new OnlineQuiz(title, author, description, questionCount, timeLimitMinutes);
    }
    
    /**
     * Creates an easy quiz with relaxed settings.
     * 
     * @param title Quiz title
     * @param author Quiz creator
     * @param description Brief description
     * @param questionCount Number of questions
     * @return A new easy OnlineQuiz instance
     */
    public OnlineQuiz createEasyQuiz(String title, String author, String description,
                                      int questionCount) {
        OnlineQuiz quiz = new OnlineQuiz(title, author, description, questionCount, 0);
        quiz.setDifficulty(DifficultyLevel.EASY);
        quiz.setPassingScore(50);
        quiz.setMaxAttempts(0); // Unlimited
        quiz.setShowAnswers(true);
        return quiz;
    }
    
    /**
     * Creates a hard/exam-style quiz with strict settings.
     * 
     * @param title Quiz title
     * @param author Quiz creator
     * @param description Brief description
     * @param questionCount Number of questions
     * @param timeLimitMinutes Time limit in minutes
     * @return A new hard OnlineQuiz instance
     */
    public OnlineQuiz createExamQuiz(String title, String author, String description,
                                      int questionCount, int timeLimitMinutes) {
        OnlineQuiz quiz = new OnlineQuiz(title, author, description, questionCount, timeLimitMinutes);
        quiz.setDifficulty(DifficultyLevel.HARD);
        quiz.setPassingScore(70);
        quiz.setMaxAttempts(1);
        quiz.setShowAnswers(false);
        return quiz;
    }
    
    /**
     * Creates an OnlineQuiz with full configuration.
     * 
     * @param title Quiz title
     * @param author Quiz creator
     * @param description Brief description
     * @param questionCount Number of questions
     * @param timeLimitMinutes Time limit in minutes
     * @param passingScore Passing score percentage
     * @param difficulty Difficulty level
     * @param maxAttempts Maximum attempts allowed
     * @param showAnswers Whether to show answers after completion
     * @return A fully configured OnlineQuiz instance
     */
    public OnlineQuiz createFullQuiz(String title, String author, String description,
                                      int questionCount, int timeLimitMinutes,
                                      int passingScore, DifficultyLevel difficulty,
                                      int maxAttempts, boolean showAnswers) {
        OnlineQuiz quiz = new OnlineQuiz(title, author, description, questionCount, timeLimitMinutes);
        quiz.setPassingScore(passingScore);
        quiz.setDifficulty(difficulty);
        quiz.setMaxAttempts(maxAttempts);
        quiz.setShowAnswers(showAnswers);
        return quiz;
    }
    
    @Override
    public String getMediaType() {
        return "OnlineQuiz";
    }
    
    @Override
    public String getMediaTypeDescription() {
        return "Interactive assessment quizzes for testing student knowledge";
    }
    
    @Override
    protected void beforeCreation(String title, String author) {
        System.out.println("[OnlineQuizFactory] Creating quiz: " + title);
    }
    
    @Override
    protected void afterCreation(Media media) {
        System.out.println("[OnlineQuizFactory] Quiz created successfully: " + media.getId());
    }
}
