package QuizMaker;

/** One multiple-choice question with four choices (A, B, C, D).*/
public class Question {

    private String text;
    private String[] choices;
    private int correctIndex;   // 0 = A, 1 = B, 2 = C, 3 = D

    public Question(String text, String[] choices, int correctIndex) {
        this.text = text;
        this.choices = choices;
        this.correctIndex = correctIndex;
    }

    public String getText() {
        return text;
    }

    public String getChoice(int index) {
        return choices[index];
    }

    public boolean isCorrect(int answerIndex) {
        return answerIndex == correctIndex;
    }
    
        public int getCorrectIndex() {
        return correctIndex;
    }
}