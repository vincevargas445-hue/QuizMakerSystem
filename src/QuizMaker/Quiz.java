package QuizMaker;

import java.util.ArrayList;

/** A quiz has a title, a subject, and a list of questions. */
public class Quiz {

    private String title;
    private String subject;
    private ArrayList<Question> questions;

    public Quiz(String title, String subject) {
        this.title = title;
        this.subject = subject;
        this.questions = new ArrayList<Question>();
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public void addQuestion(Question question) {
        questions.add(question);
    }

    public Question getQuestion(int index) {
        return questions.get(index);
    }

    public int getNumberOfQuestions() {
        return questions.size();
    }
}