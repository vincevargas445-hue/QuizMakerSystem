package QuizMaker;

import java.io.*;
import java.util.Collections;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;


public class Home extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Home.class.getName());
    
    private ArrayList<Quiz> quizzes = new ArrayList<Quiz>();
    private ArrayList<Question> draftQuestions = new ArrayList<Question>();
    // Mark Angelo - Added the Total Scores feature.
    private ArrayList<Object[]> scoreHistory = new ArrayList<Object[]>();
    private ButtonGroup correctGroup = new ButtonGroup();
    private ButtonGroup takeGroup = new ButtonGroup();

    //  Taking a quiz 
    private Quiz currentQuiz;
    private ArrayList<Question> activeQuestions = new ArrayList<Question>();// quiz being taken, null when none
    private int currentQuestion;   // index of the question on screen
    private int[] answers;         // answers[i] = choice picked for question i, -1 = none yet
    private static final String FILE_NAME = "quizzes.txt";

       
    public Home() {
        initComponents();
        
        numberofquestionsjSpinner1.setModel(new SpinnerNumberModel(1, 1, 100, 1));
        numberofquestionsjSpinner1.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                updateQuestionHeader();
            }
        });
        correctGroup.add(ARadioButton1);
        correctGroup.add(BjRadioButton2);
        correctGroup.add(CRadioButton3);
        correctGroup.add(DjRadioButton4);
        correctGroup.clearSelection();
        correctanswertxtField.setEditable(false);
        updateQuestionHeader();

        // Take Quiz setup 
        takeGroup.add(AjRadioButton5);
        takeGroup.add(BjRadioButton6);
        takeGroup.add(CjRadioButton7);
        takeGroup.add(DjRadioButton8);

        jButton2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startQuiz();
            }
        });
        next1BTN.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                nextQuestion();
            }
        });
        back1BTN.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                backQuestion();
            }
        });
        backhomejButton12.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jTabbedPane2.setSelectedIndex(0);
            }
        });

        jPanel16.setVisible(false);
        questionjLabel29.setText("Pick a quiz and click Start Quiz.");
        setTakeButtonsEnabled(false);
        loadQuizzesFromFile();
        refreshQuizList();
        updateHomeDashboard();
        refreshScoreTable(); // Mark Angelo - Initialize the Total Scores table.
        
        
    }

    //  CREATE QUIZ
       private void addQuestion() {
        int target = (Integer) numberofquestionsjSpinner1.getValue();
        if (draftQuestions.size() >= target) {
            warn("You already added " + target + " questions. Save the quiz now.");
            return;
        }

        String text = questionjTextField3.getText();
        String[] choices = new String[4];
        choices[0] = choicejTextField10.getText();   // A
        choices[1] = choicejTextField6.getText();    // B
        choices[2] = choicejTextField7.getText();    // C
        choices[3] = choicejTextField8.getText();    // D
        int correct = getSelectedCorrect();

        if (text.equals("")) {
            warn("Please type the question.");
            return;
        }
        String letters = "ABCD";
        for (int i = 0; i < 4; i++) {
            if (choices[i].equals("")) {
                warn("Choice " + letters.charAt(i) + " is empty.");
                return;
            }
        }
        String duplicateWarning = findDuplicateChoice(choices);
        if (duplicateWarning != null) {
            warn(duplicateWarning);
            return;
        }
        if (correct == -1) {
            warn("Please select the correct answer.");
            return;
        }

        draftQuestions.add(new Question(text, choices, correct));
        clearQuestionForm();
        updateQuestionHeader();
    }
       
           // Returns a warning message if two choices have the same answer
    private String findDuplicateChoice(String[] choices) {
        String letters = "ABCD";
        for (int i = 0; i < choices.length; i++) {
            for (int j = i + 1; j < choices.length; j++) {
                if (choices[i].trim().equalsIgnoreCase(choices[j].trim())) {
                    return "Choice " + letters.charAt(i) + " and choice " + letters.charAt(j)
                            + " have the same answer.\nPlease make each choice different. The question was not added.";
                }
            }
        }
        return null;
    }
    
    private void saveQuiz() {
        String title = quiztitlejTextField2.getText();
        String subject = subjectjTextField4.getText();

        if (title.equals("")) {
            warn("Please enter a quiz title.");
            return;
        }
        if (subject.equals("")) {
            warn("Please enter a subject.");
            return;
        }
        if (draftQuestions.size() == 0) {
            warn("Add at least one question first.");
            return;
        }

        for (int i = 0; i < quizzes.size(); i++) {
            if (quizzes.get(i).getTitle().equalsIgnoreCase(title)) {
                warn("A quiz named \"" + title + "\" already exists.");
                return;
            }
        }

        int target = (Integer) numberofquestionsjSpinner1.getValue();
        if (draftQuestions.size() < target) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "You set " + target + " questions but added " + draftQuestions.size() + ".\nSave anyway?",
                    "Incomplete quiz", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        Quiz quiz = new Quiz(title, subject);
        for (int i = 0; i < draftQuestions.size(); i++) {
            quiz.addQuestion(draftQuestions.get(i));
        }
        quizzes.add(quiz);
        saveQuizzesToFile();
        
        JOptionPane.showMessageDialog(this, "Quiz \"" + title + "\" saved.");

        clearCreateForm();
        refreshQuizList();
        updateHomeDashboard();
    }

    private void clearCreateForm() {
        draftQuestions.clear();
        quiztitlejTextField2.setText("");
        subjectjTextField4.setText("");
        numberofquestionsjSpinner1.setValue(1);
        clearQuestionForm();
        updateQuestionHeader();
    }

    private void clearQuestionForm() {
        questionjTextField3.setText("");
        choicejTextField10.setText("");
        choicejTextField6.setText("");
        choicejTextField7.setText("");
        choicejTextField8.setText("");
        correctGroup.clearSelection();
        correctanswertxtField.setText("");
    }

    private void updateQuestionHeader() {
        int target = (Integer) numberofquestionsjSpinner1.getValue();
        int added = draftQuestions.size();
        if (added < target) {
            question1LBL.setText("Question " + (added + 1) + " of " + target + ":");
        } else {
            question1LBL.setText("All " + target + " questions added:");
        }
    }

    private int getSelectedCorrect() {
        if (ARadioButton1.isSelected()) return 0;
        if (BjRadioButton2.isSelected()) return 1;
        if (CRadioButton3.isSelected()) return 2;
        if (DjRadioButton4.isSelected()) return 3;
        return -1;
    }

    private void refreshQuizList() {
        String[] titles = new String[quizzes.size()];
        for (int i = 0; i < quizzes.size(); i++) {
            titles[i] = quizzes.get(i).getTitle();
        }
        quizPickerCombo.setModel(new DefaultComboBoxModel<String>(titles));
    }
       
    // Mark Angelo - Update the dashboard statistics for the Total Scores feature.
    private void updateHomeDashboard() {
        int totalQuestions = 0;
        for (Quiz quiz : quizzes) {
            totalQuestions += quiz.getNumberOfQuestions();
        }

        jLabel13.setText(String.valueOf(quizzes.size())); // Created Quizzes
        jLabel15.setText(String.valueOf(totalQuestions)); // Questions
        jLabel14.setText(String.valueOf(scoreHistory.size())); // Mark Angelo - Display total quiz attempts.

        if (scoreHistory.isEmpty()) {
            jLabel16.setText("0");
        } else {
            Object[] latest = scoreHistory.get(scoreHistory.size() - 1); // Mark Angelo - Get the latest quiz score.
            int latestCorrect = (Integer) latest[3];
            jLabel16.setText(String.valueOf(latestCorrect)); // Mark Angelo - Display only the latest points earned.
        }
    }

    // Mark Angelo - Refresh the View Score table using completed quiz attempts.
    private void refreshScoreTable() {
        // Mark Angelo - Get the table model for the Total Scores page.
        javax.swing.table.DefaultTableModel model =
                (javax.swing.table.DefaultTableModel) jTable2.getModel();
        model.setRowCount(0); // Mark Angelo - Clear old score rows before updating.

        for (Object[] score : scoreHistory) { // Mark Angelo - Add each completed quiz attempt.
            model.addRow(score);
        }
    }

    //  TAKE QUIZ
   //  TAKE QUIZ
    private void startQuiz() {
        if (quizzes.size() == 0) {
            warn("There are no quizzes yet. Create one first.");
            return;
        }

        int index = quizPickerCombo.getSelectedIndex();
        if (index < 0) {
            index = 0;
        }
        currentQuiz = quizzes.get(index);

        activeQuestions.clear();
        for (int i = 0; i < currentQuiz.getNumberOfQuestions(); i++) {
            activeQuestions.add(currentQuiz.getQuestion(i));
        }
        Collections.shuffle(activeQuestions);

        int total = activeQuestions.size();
        answers = new int[total];
        for (int i = 0; i < total; i++) {
            answers[i] = -1;
        }
        currentQuestion = 0;
        jPanel16.setVisible(false);
        jPanel15.setVisible(true);
        showQuestion();
    }

    private void showQuestion() {
        Question q = activeQuestions.get(currentQuestion);
        int total = activeQuestions.size();

        jLabel28.setText("Question " + (currentQuestion + 1) + " of " + total);
        questiontrackjProgressBar1.setMaximum(total);
        questiontrackjProgressBar1.setValue(currentQuestion + 1);
        questionjLabel29.setText(q.getText());
        choicejLabel30.setText(q.getChoice(0));
        choicejLabel31.setText(q.getChoice(1));
        choicejLabel32.setText(q.getChoice(2));
        choicejLabel33.setText(q.getChoice(3));

        // Show the answer the user already picked for this question
        takeGroup.clearSelection();
        if (answers[currentQuestion] == 0) AjRadioButton5.setSelected(true);
        if (answers[currentQuestion] == 1) BjRadioButton6.setSelected(true);
        if (answers[currentQuestion] == 2) CjRadioButton7.setSelected(true);
        if (answers[currentQuestion] == 3) DjRadioButton8.setSelected(true);

        setTakeButtonsEnabled(true);
        back1BTN.setEnabled(currentQuestion > 0);
        if (currentQuestion == total - 1) {
            next1BTN.setText("Finish");
        } else {
            next1BTN.setText("Next");
        }
    }

    private void nextQuestion() {
        saveCurrentAnswer();
        if (answers[currentQuestion] == -1) {
            warn("Please choose an answer before continuing.");
            return;
        }
        if (currentQuestion == activeQuestions.size() - 1) {
            showResults();
        } else {
            currentQuestion++;
            showQuestion();
        }
    }

    private void backQuestion() {
        if (currentQuestion > 0) {
            saveCurrentAnswer();
            currentQuestion--;
            showQuestion();
        }
    }

    private void saveCurrentAnswer() {
        int picked = getSelectedTakeAnswer();
        if (picked != -1) {
            answers[currentQuestion] = picked;
        }
    }

    private int getSelectedTakeAnswer() {
        if (AjRadioButton5.isSelected()) return 0;
        if (BjRadioButton6.isSelected()) return 1;
        if (CjRadioButton7.isSelected()) return 2;
        if (DjRadioButton8.isSelected()) return 3;
        return -1;
    }

   private void showResults() {
        int total = activeQuestions.size();
        int correct = 0;
        for (int i = 0; i < total; i++) {
            if (activeQuestions.get(i).isCorrect(answers[i])) {
                correct++;
            }
        }
        int wrong = total - correct;
        int percent = (total > 0) ? (correct * 100) / total : 0;

        // Mark Angelo - Record the completed attempt for the View Score page.
        scoreHistory.add(new Object[] { // Mark Angelo - Save this quiz attempt and its total score.
            currentQuiz.getTitle(), currentQuiz.getSubject(), total,
            correct, wrong, correct + "/" + total + " (" + percent + "%)"
        });
        refreshScoreTable(); // Mark Angelo - Update the Total Scores table after the quiz.
        updateHomeDashboard(); // Mark Angelo - Update the dashboard score statistics.

        jLabel40.setText(currentQuiz.getTitle());
        numberofquestionsjLabel41.setText("" + total);
        numbercorrectanswerjLabel42.setText("" + correct);
        numberwronganswersjLabel43.setText("" + wrong);
        scoreresultsjLabel45.setText(correct + "/" + total);
        scorepercentresultjLabel46.setText(percent + "%");

        setTakeButtonsEnabled(false);
        jPanel15.setVisible(false);
        // Move the results panel up to where the question panel was
        jPanel5.add(jPanel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 85, -1, -1));
        jPanel16.setVisible(true);
        jPanel5.revalidate();
        jPanel5.repaint();
    }

    private void setTakeButtonsEnabled(boolean on) {
        AjRadioButton5.setEnabled(on);
        BjRadioButton6.setEnabled(on);
        CjRadioButton7.setEnabled(on);
        DjRadioButton8.setEnabled(on);
        next1BTN.setEnabled(on);
        back1BTN.setEnabled(on);
    }
    
   private void warn(String string) {
        JOptionPane.showMessageDialog(this, string, "Please check", JOptionPane.WARNING_MESSAGE);
    }
        //  FILE HANDLING
    private void saveQuizzesToFile() {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (int i = 0; i < quizzes.size(); i++) {
                Quiz quiz = quizzes.get(i);
                out.println("QUIZ");
                out.println(quiz.getTitle());
                out.println(quiz.getSubject());
                out.println(quiz.getNumberOfQuestions());

                for (int q = 0; q < quiz.getNumberOfQuestions(); q++) {
                    Question question = quiz.getQuestion(q);
                    out.println(question.getText());
                    for (int c = 0; c < 4; c++) {
                        out.println(question.getChoice(c));
                    }
                    out.println(question.getCorrectIndex());
                }
            }
        } catch (IOException e) {
            warn("Could not save quizzes: " + e.getMessage());
        }
    }

    private void loadQuizzesFromFile() {
        try (BufferedReader in = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.equals("QUIZ")) {
                    String title = in.readLine();
                    String subject = in.readLine();
                    int total = Integer.parseInt(in.readLine());

                    Quiz quiz = new Quiz(title, subject);
                    for (int q = 0; q < total; q++) {
                        String text = in.readLine();
                        String[] choices = new String[4];
                        for (int c = 0; c < 4; c++) {
                            choices[c] = in.readLine();
                        }
                        int correct = Integer.parseInt(in.readLine());
                        quiz.addQuestion(new Question(text, choices, correct));
                    }
                    quizzes.add(quiz);
                }
            }
        } catch (FileNotFoundException e) {
            // No file yet (first run), so there is nothing to load
        } catch (IOException | NumberFormatException e) {
            warn("Could not load quizzes: " + e.getMessage());
        }
    }
    
    
        
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane2 = new javax.swing.JTabbedPane();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        quiztitlejTextField2 = new javax.swing.JTextField();
        quiztitlejLabel19 = new javax.swing.JLabel();
        subjectjLabel20 = new javax.swing.JLabel();
        numberofquestionsjLabel21 = new javax.swing.JLabel();
        subjectjTextField4 = new javax.swing.JTextField();
        numberofquestionsjSpinner1 = new javax.swing.JSpinner();
        jLabel18 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        jLabel22 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        question1LBL = new javax.swing.JLabel();
        questionjTextField3 = new javax.swing.JTextField();
        ARadioButton1 = new javax.swing.JRadioButton();
        BjRadioButton2 = new javax.swing.JRadioButton();
        CRadioButton3 = new javax.swing.JRadioButton();
        DjRadioButton4 = new javax.swing.JRadioButton();
        choicejTextField6 = new javax.swing.JTextField();
        choicejTextField7 = new javax.swing.JTextField();
        choicejTextField8 = new javax.swing.JTextField();
        correctanswerLBL = new javax.swing.JLabel();
        correctanswertxtField = new javax.swing.JTextField();
        addquestion1BTN = new javax.swing.JButton();
        savequiz1BTN = new javax.swing.JButton();
        choicejTextField10 = new javax.swing.JTextField();
        jLabel25 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        questiontrackjProgressBar1 = new javax.swing.JProgressBar();
        jLabel28 = new javax.swing.JLabel();
        questionjLabel29 = new javax.swing.JLabel();
        AjRadioButton5 = new javax.swing.JRadioButton();
        BjRadioButton6 = new javax.swing.JRadioButton();
        CjRadioButton7 = new javax.swing.JRadioButton();
        DjRadioButton8 = new javax.swing.JRadioButton();
        choicejLabel30 = new javax.swing.JLabel();
        choicejLabel31 = new javax.swing.JLabel();
        choicejLabel32 = new javax.swing.JLabel();
        choicejLabel33 = new javax.swing.JLabel();
        back1BTN = new javax.swing.JButton();
        next1BTN = new javax.swing.JButton();
        jPanel16 = new javax.swing.JPanel();
        scoreresultsjLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        quizresultjLabel36 = new javax.swing.JLabel();
        questionresultjLabel37 = new javax.swing.JLabel();
        correctanswerresultjLabel38 = new javax.swing.JLabel();
        wronganwswerresultjLabel39 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        numberofquestionsjLabel41 = new javax.swing.JLabel();
        numbercorrectanswerjLabel42 = new javax.swing.JLabel();
        numberwronganswersjLabel43 = new javax.swing.JLabel();
        jPanel17 = new javax.swing.JPanel();
        jLabel44 = new javax.swing.JLabel();
        scoreresultsjLabel45 = new javax.swing.JLabel();
        scorepercentresultjLabel46 = new javax.swing.JLabel();
        backhomejButton12 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        quizPickerCombo = new javax.swing.JComboBox<>();
        jPanel10 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel47 = new javax.swing.JLabel();
        jPanel22 = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        jLabel49 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel19 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        CreateQuizBTN = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel4.setBackground(new java.awt.Color(236, 240, 246));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 3, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(38, 54, 105));
        jLabel1.setText("Quiz Maker Sytem");
        jPanel4.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(27, 17, -1, 41));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(38, 54, 105));
        jLabel3.setText("Create ");
        jPanel4.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(33, 64, 50, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(38, 54, 105));
        jLabel4.setText("Manage");
        jPanel4.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(84, 64, 60, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(38, 54, 105));
        jLabel5.setText("Take");
        jPanel4.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(147, 64, 39, -1));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(38, 54, 105));
        jLabel6.setText("View");
        jPanel4.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(192, 64, 51, -1));

        jPanel3.setBackground(new java.awt.Color(232, 236, 242));
        jPanel3.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jPanel6.setBackground(new java.awt.Color(248, 250, 252));
        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(38, 54, 105));
        jLabel9.setText("Created Quizzes");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 40)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(38, 54, 105));
        jLabel13.setText("0");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jLabel9)))
                .addContainerGap(323, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel13)
                .addContainerGap(83, Short.MAX_VALUE))
        );

        jPanel9.setBackground(new java.awt.Color(248, 250, 252));
        jPanel9.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(38, 54, 105));
        jLabel10.setText("Attempts");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 40)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(38, 54, 105));
        jLabel14.setText("0");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel11.setBackground(new java.awt.Color(248, 250, 252));
        jPanel11.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(38, 54, 105));
        jLabel12.setText("Latest Score");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 40)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(38, 54, 105));
        jLabel16.setText("0");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, 368, Short.MAX_VALUE)
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(98, Short.MAX_VALUE))
        );

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(38, 54, 105));
        jLabel7.setText("Welcome!");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(38, 54, 105));
        jLabel8.setText("Easily create and manage quizzes.");

        jPanel7.setBackground(new java.awt.Color(248, 250, 252));
        jPanel7.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(38, 54, 105));
        jLabel11.setText("Questions");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 40)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(38, 54, 105));
        jLabel15.setText("0");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel15)
                .addContainerGap(83, Short.MAX_VALUE))
        );

        jButton5.setBackground(new java.awt.Color(38, 54, 105));
        jButton5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton5.setForeground(new java.awt.Color(255, 255, 255));
        jButton5.setText("Create a Quiz");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(88, 88, 88)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(74, 74, 74)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(83, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(31, 31, 31)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(33, Short.MAX_VALUE))
        );

        jPanel4.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 100, -1, -1));

        jTabbedPane2.addTab("Home", jPanel4);

        jPanel1.setBackground(new java.awt.Color(236, 240, 246));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel12.setBackground(new java.awt.Color(248, 250, 252));
        jPanel12.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        quiztitlejTextField2.setBackground(new java.awt.Color(255, 255, 255));
        quiztitlejTextField2.addActionListener(this::quiztitlejTextField2ActionPerformed);

        quiztitlejLabel19.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        quiztitlejLabel19.setForeground(new java.awt.Color(38, 54, 105));
        quiztitlejLabel19.setText("Quiz Title");

        subjectjLabel20.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        subjectjLabel20.setForeground(new java.awt.Color(38, 54, 105));
        subjectjLabel20.setText("Subject");

        numberofquestionsjLabel21.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        numberofquestionsjLabel21.setForeground(new java.awt.Color(38, 54, 105));
        numberofquestionsjLabel21.setText("Number of Questions");

        subjectjTextField4.setBackground(new java.awt.Color(255, 255, 255));
        subjectjTextField4.setForeground(new java.awt.Color(0, 0, 0));
        subjectjTextField4.addActionListener(this::subjectjTextField4ActionPerformed);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel12Layout.createSequentialGroup()
                        .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(quiztitlejLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(subjectjLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(53, 53, 53)
                        .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(subjectjTextField4)
                            .addComponent(quiztitlejTextField2)))
                    .addGroup(jPanel12Layout.createSequentialGroup()
                        .addComponent(numberofquestionsjLabel21)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(numberofquestionsjSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, 988, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(15, 15, 15))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(quiztitlejTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(quiztitlejLabel19))
                .addGap(18, 18, 18)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(subjectjLabel20)
                    .addComponent(subjectjTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(numberofquestionsjLabel21)
                    .addComponent(numberofquestionsjSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(47, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 90, 1180, -1));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 3, 33)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(38, 54, 105));
        jLabel18.setText("Create Quiz");
        jPanel1.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 10, 240, 34));

        jPanel13.setBackground(new java.awt.Color(248, 250, 252));
        jPanel13.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(38, 54, 105));
        jLabel22.setText("Add Question");

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(1023, Short.MAX_VALUE))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel22)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 300, 1178, 50));

        jPanel14.setBackground(new java.awt.Color(248, 250, 252));
        jPanel14.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        question1LBL.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        question1LBL.setForeground(new java.awt.Color(38, 54, 105));
        question1LBL.setText("Question 1: ");

        questionjTextField3.setBackground(new java.awt.Color(255, 255, 255));
        questionjTextField3.addActionListener(this::questionjTextField3ActionPerformed);

        ARadioButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        ARadioButton1.setForeground(new java.awt.Color(38, 54, 105));
        ARadioButton1.setText("A");
        ARadioButton1.addActionListener(this::ARadioButton1ActionPerformed);

        BjRadioButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        BjRadioButton2.setForeground(new java.awt.Color(38, 54, 105));
        BjRadioButton2.setSelected(true);
        BjRadioButton2.setText("B");
        BjRadioButton2.addActionListener(this::BjRadioButton2ActionPerformed);

        CRadioButton3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        CRadioButton3.setForeground(new java.awt.Color(0, 0, 0));
        CRadioButton3.setText("C");
        CRadioButton3.addActionListener(this::CRadioButton3ActionPerformed);

        DjRadioButton4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        DjRadioButton4.setForeground(new java.awt.Color(0, 0, 0));
        DjRadioButton4.setText("D");
        DjRadioButton4.addActionListener(this::DjRadioButton4ActionPerformed);

        choicejTextField6.setBackground(new java.awt.Color(255, 255, 255));

        choicejTextField7.setBackground(new java.awt.Color(255, 255, 255));
        choicejTextField7.setForeground(new java.awt.Color(0, 0, 0));

        choicejTextField8.setBackground(new java.awt.Color(255, 255, 255));
        choicejTextField8.setForeground(new java.awt.Color(0, 0, 0));
        choicejTextField8.addActionListener(this::choicejTextField8ActionPerformed);

        correctanswerLBL.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        correctanswerLBL.setForeground(new java.awt.Color(38, 54, 105));
        correctanswerLBL.setText("Correct Answer:");

        correctanswertxtField.setBackground(new java.awt.Color(255, 255, 255));
        correctanswertxtField.addActionListener(this::correctanswertxtFieldActionPerformed);

        addquestion1BTN.setBackground(new java.awt.Color(38, 54, 105));
        addquestion1BTN.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        addquestion1BTN.setForeground(new java.awt.Color(255, 255, 255));
        addquestion1BTN.setText("Add Question");
        addquestion1BTN.addActionListener(this::addquestion1BTNActionPerformed);

        savequiz1BTN.setBackground(new java.awt.Color(38, 54, 105));
        savequiz1BTN.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        savequiz1BTN.setForeground(new java.awt.Color(255, 255, 255));
        savequiz1BTN.setText("Save Quiz");
        savequiz1BTN.addActionListener(this::savequiz1BTNActionPerformed);

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(questionjTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 1126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(jPanel14Layout.createSequentialGroup()
                                    .addComponent(BjRadioButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(906, 906, 906))
                                .addGroup(jPanel14Layout.createSequentialGroup()
                                    .addComponent(ARadioButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(10, 10, 10)
                                    .addComponent(choicejTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 862, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(34, 34, 34)))
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(CRadioButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(choicejTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 866, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel14Layout.createSequentialGroup()
                                            .addGap(41, 41, 41)
                                            .addComponent(choicejTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, 866, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGap(26, 26, 26)))
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(correctanswertxtField, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(correctanswerLBL)))
                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel14Layout.createSequentialGroup()
                            .addComponent(DjRadioButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(choicejTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, 866, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel14Layout.createSequentialGroup()
                            .addComponent(addquestion1BTN, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(15, 15, 15)
                            .addComponent(savequiz1BTN, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(question1LBL, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(question1LBL, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(questionjTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGap(1, 1, 1)
                                .addComponent(ARadioButton1))
                            .addComponent(choicejTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addGap(9, 9, 9)
                                        .addComponent(BjRadioButton2))
                                    .addComponent(correctanswertxtField, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(choicejTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(6, 6, 6)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGap(1, 1, 1)
                                .addComponent(CRadioButton3))
                            .addComponent(choicejTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(6, 6, 6)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(DjRadioButton4)
                            .addComponent(choicejTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(28, 28, 28)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(addquestion1BTN, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(savequiz1BTN, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(75, 75, 75)
                        .addComponent(correctanswerLBL))))
        );

        jPanel1.add(jPanel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 360, 1178, 330));

        jLabel25.setFont(new java.awt.Font("Segoe UI", 2, 14)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(38, 54, 105));
        jLabel25.setText("Fill in the details below to create your quiz.");
        jPanel1.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 50, 330, 20));

        jTabbedPane2.addTab("Create Quiz", jPanel1);

        jPanel5.setBackground(new java.awt.Color(236, 240, 246));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel26.setFont(new java.awt.Font("Segoe UI", 3, 30)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(38, 54, 105));
        jLabel26.setText("Take quiz");
        jPanel5.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(33, 16, 141, -1));

        jLabel27.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(38, 54, 105));
        jLabel27.setText("Answer the question and click next.");
        jPanel5.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 60, -1, -1));

        jPanel15.setBackground(new java.awt.Color(232, 236, 242));
        jPanel15.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel15.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        questiontrackjProgressBar1.setForeground(new java.awt.Color(102, 102, 255));
        jPanel15.add(questiontrackjProgressBar1, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 28, 1150, 13));

        jLabel28.setText("Question 1of 5");
        jPanel15.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 10, 96, -1));

        questionjLabel29.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        questionjLabel29.setForeground(new java.awt.Color(0, 0, 0));
        questionjLabel29.setText("What is the capital of Philippines?");
        jPanel15.add(questionjLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 53, -1, -1));

        AjRadioButton5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        AjRadioButton5.setForeground(new java.awt.Color(0, 0, 0));
        AjRadioButton5.setText("A.");
        jPanel15.add(AjRadioButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 81, -1, -1));

        BjRadioButton6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        BjRadioButton6.setForeground(new java.awt.Color(0, 0, 0));
        BjRadioButton6.setText("B.");
        jPanel15.add(BjRadioButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 112, -1, -1));

        CjRadioButton7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        CjRadioButton7.setForeground(new java.awt.Color(0, 0, 0));
        CjRadioButton7.setText("C.");
        CjRadioButton7.addActionListener(this::CjRadioButton7ActionPerformed);
        jPanel15.add(CjRadioButton7, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 143, 40, -1));

        DjRadioButton8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        DjRadioButton8.setForeground(new java.awt.Color(0, 0, 0));
        DjRadioButton8.setText("D.");
        DjRadioButton8.addActionListener(this::DjRadioButton8ActionPerformed);
        jPanel15.add(DjRadioButton8, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 174, -1, -1));

        choicejLabel30.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        choicejLabel30.setForeground(new java.awt.Color(0, 0, 0));
        choicejLabel30.setText("Cebu");
        jPanel15.add(choicejLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(69, 82, 1180, -1));

        choicejLabel31.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        choicejLabel31.setForeground(new java.awt.Color(0, 0, 0));
        choicejLabel31.setText("Manila");
        jPanel15.add(choicejLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(69, 113, 1180, -1));

        choicejLabel32.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        choicejLabel32.setForeground(new java.awt.Color(0, 0, 0));
        choicejLabel32.setText("Davao");
        jPanel15.add(choicejLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(69, 144, 1180, -1));

        choicejLabel33.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        choicejLabel33.setForeground(new java.awt.Color(0, 0, 0));
        choicejLabel33.setText("Baguio");
        jPanel15.add(choicejLabel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(69, 175, 1170, -1));

        back1BTN.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        back1BTN.setText("Back");
        jPanel15.add(back1BTN, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 227, 163, 45));

        next1BTN.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        next1BTN.setText("Next");
        jPanel15.add(next1BTN, new org.netbeans.lib.awtextra.AbsoluteConstraints(215, 227, 163, 45));

        jPanel5.add(jPanel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 90, 1180, 287));

        jPanel16.setBackground(new java.awt.Color(232, 236, 242));
        jPanel16.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        scoreresultsjLabel34.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        scoreresultsjLabel34.setForeground(new java.awt.Color(38, 54, 105));
        scoreresultsjLabel34.setText("Score Results");

        jLabel35.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel35.setForeground(new java.awt.Color(38, 54, 105));
        jLabel35.setText("Your results are ready");

        jPanel18.setBackground(new java.awt.Color(248, 250, 252));
        jPanel18.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        quizresultjLabel36.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        quizresultjLabel36.setForeground(new java.awt.Color(38, 54, 105));
        quizresultjLabel36.setText("Quiz Title");

        questionresultjLabel37.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        questionresultjLabel37.setForeground(new java.awt.Color(38, 54, 105));
        questionresultjLabel37.setText("Total Questions");

        correctanswerresultjLabel38.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        correctanswerresultjLabel38.setForeground(new java.awt.Color(38, 54, 105));
        correctanswerresultjLabel38.setText("Correct Answers");

        wronganwswerresultjLabel39.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        wronganwswerresultjLabel39.setForeground(new java.awt.Color(38, 54, 105));
        wronganwswerresultjLabel39.setText("Wrong Answers");

        jLabel40.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel40.setForeground(new java.awt.Color(38, 54, 105));
        jLabel40.setText("Math Quiz ");

        numberofquestionsjLabel41.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        numberofquestionsjLabel41.setForeground(new java.awt.Color(38, 54, 105));
        numberofquestionsjLabel41.setText("5");

        numbercorrectanswerjLabel42.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        numbercorrectanswerjLabel42.setForeground(new java.awt.Color(38, 54, 105));
        numbercorrectanswerjLabel42.setText("4");

        numberwronganswersjLabel43.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        numberwronganswersjLabel43.setForeground(new java.awt.Color(38, 54, 105));
        numberwronganswersjLabel43.setText("1");

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel18Layout.createSequentialGroup()
                            .addComponent(wronganwswerresultjLabel39)
                            .addGap(62, 62, 62))
                        .addComponent(correctanswerresultjLabel38, javax.swing.GroupLayout.Alignment.LEADING))
                    .addComponent(quizresultjLabel36, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(questionresultjLabel37))
                .addGap(31, 31, 31)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(numberofquestionsjLabel41, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel40)
                    .addComponent(numbercorrectanswerjLabel42, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(numberwronganswersjLabel43, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(212, Short.MAX_VALUE))
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(quizresultjLabel36)
                    .addComponent(jLabel40))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(questionresultjLabel37, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(numberofquestionsjLabel41))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(correctanswerresultjLabel38)
                    .addComponent(numbercorrectanswerjLabel42))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(wronganwswerresultjLabel39)
                    .addComponent(numberwronganswersjLabel43))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel17.setBackground(new java.awt.Color(248, 250, 252));
        jPanel17.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel44.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel44.setForeground(new java.awt.Color(38, 54, 105));
        jLabel44.setText("Your Score");

        scoreresultsjLabel45.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        scoreresultsjLabel45.setForeground(new java.awt.Color(38, 54, 105));
        scoreresultsjLabel45.setText("4/5");

        scorepercentresultjLabel46.setBackground(new java.awt.Color(255, 255, 255));
        scorepercentresultjLabel46.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        scorepercentresultjLabel46.setForeground(new java.awt.Color(38, 54, 105));
        scorepercentresultjLabel46.setText("0%");

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel17Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(scorepercentresultjLabel46)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(jLabel44)
                .addContainerGap(134, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel17Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(scoreresultsjLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(143, 143, 143))
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(scorepercentresultjLabel46)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel44, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scoreresultsjLabel45)
                .addContainerGap(34, Short.MAX_VALUE))
        );

        backhomejButton12.setBackground(new java.awt.Color(102, 0, 255));
        backhomejButton12.setForeground(new java.awt.Color(0, 0, 0));
        backhomejButton12.setText("Back to home");
        backhomejButton12.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        backhomejButton12.setBorderPainted(false);

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGap(75, 75, 75)
                .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(115, 115, 115))
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGap(72, 72, 72)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scoreresultsjLabel34)
                    .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(backhomejButton12, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(457, 457, 457))
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scoreresultsjLabel34)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel18, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 43, Short.MAX_VALUE)
                .addComponent(backhomejButton12, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28))
        );

        jPanel5.add(jPanel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 390, -1, -1));

        jButton2.setBackground(new java.awt.Color(38, 54, 105));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Start Quiz");
        jPanel5.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(1100, 30, 120, 40));

        quizPickerCombo.setBackground(new java.awt.Color(38, 54, 105));
        quizPickerCombo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        quizPickerCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel5.add(quizPickerCombo, new org.netbeans.lib.awtextra.AbsoluteConstraints(970, 30, 120, 40));

        jTabbedPane2.addTab("Take Quiz", jPanel5);

        jPanel8.setBackground(new java.awt.Color(245, 246, 250));

        jLabel47.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel47.setForeground(new java.awt.Color(35, 35, 70));
        jLabel47.setText("Manage Quiz");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(jLabel47)
                .addContainerGap(1052, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel47)
                .addContainerGap(694, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("Manage quiz", jPanel10);

        jPanel19.setBackground(new java.awt.Color(236, 240, 246));

        jLabel49.setFont(new java.awt.Font("Segoe UI", 3, 35)); // NOI18N
        jLabel49.setForeground(new java.awt.Color(38, 54, 105));
        jLabel49.setText("History");

        jTable2.setBackground(new java.awt.Color(232, 236, 242));
        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Quiz Title", "Subject", "Total Questions", "Correct Answers", "Wrong Answers", "Total Score"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable2.setFillsViewportHeight(true);
        jTable2.setGridColor(new java.awt.Color(0, 0, 0));
        jTable2.setRowHeight(34);
        jTable2.setShowHorizontalLines(true);
        jTable2.setShowVerticalLines(true);
        jScrollPane2.setViewportView(jTable2);

        jLabel19.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(38, 54, 105));
        jLabel19.setText("View your quiz history here.");

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel49)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 1200, Short.MAX_VALUE))
                        .addGap(40, 40, 40))))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel49)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel19)
                .addGap(21, 21, 21)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(121, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel22Layout = new javax.swing.GroupLayout(jPanel22);
        jPanel22.setLayout(jPanel22Layout);
        jPanel22Layout.setHorizontalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel22Layout.createSequentialGroup()
                .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 70, Short.MAX_VALUE))
        );
        jPanel22Layout.setVerticalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("History", jPanel22);

        getContentPane().add(jTabbedPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 0, 1350, 790));

        jPanel2.setBackground(new java.awt.Color(26, 42, 85));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 1, 50)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("QuizMaker");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 230, 60));

        jButton1.setBackground(new java.awt.Color(38, 54, 105));
        jButton1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Home");
        jButton1.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 15, 20, 15));
        jButton1.addActionListener(this::jButton1ActionPerformed);
        jPanel2.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 180, 140, 60));

        CreateQuizBTN.setBackground(new java.awt.Color(38, 54, 105));
        CreateQuizBTN.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        CreateQuizBTN.setForeground(new java.awt.Color(255, 255, 255));
        CreateQuizBTN.setText("Create Quiz");
        CreateQuizBTN.addActionListener(this::CreateQuizBTNActionPerformed);
        jPanel2.add(CreateQuizBTN, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 250, 140, 60));

        jButton3.setBackground(new java.awt.Color(38, 54, 105));
        jButton3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Log Out");
        jButton3.addActionListener(this::jButton3ActionPerformed);
        jPanel2.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 710, 140, 60));

        jButton4.setBackground(new java.awt.Color(38, 54, 105));
        jButton4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButton4.setForeground(new java.awt.Color(255, 255, 255));
        jButton4.setText("Take Quiz");
        jButton4.addActionListener(this::jButton4ActionPerformed);
        jPanel2.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 320, 140, 60));

        jButton6.setBackground(new java.awt.Color(38, 54, 105));
        jButton6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButton6.setForeground(new java.awt.Color(255, 255, 255));
        jButton6.setText("History");
        jButton6.addActionListener(this::jButton6ActionPerformed);
        jPanel2.add(jButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 460, 140, 60));

        jButton7.setBackground(new java.awt.Color(38, 54, 105));
        jButton7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButton7.setForeground(new java.awt.Color(255, 255, 255));
        jButton7.setText("Manage Quizzes");
        jButton7.addActionListener(this::jButton7ActionPerformed);
        jPanel2.add(jButton7, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 390, 140, 60));

        jLabel17.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 1, 46)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(255, 255, 255));
        jLabel17.setText("System");
        jPanel2.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, -1, -1));

        jSeparator1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.add(jSeparator1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 140, 260, 20));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 280, 800));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
    int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to log out?",
            "Log Out", JOptionPane.YES_NO_OPTION);
    if (choice == JOptionPane.YES_OPTION) {
        System.exit(0);  
    }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void CreateQuizBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CreateQuizBTNActionPerformed
         jTabbedPane2.setSelectedIndex(1);
    }//GEN-LAST:event_CreateQuizBTNActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        updateHomeDashboard();
        jTabbedPane2.setSelectedIndex(0);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
            jTabbedPane2.setSelectedIndex(2);
    }//GEN-LAST:event_jButton4ActionPerformed

    private void quiztitlejTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_quiztitlejTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_quiztitlejTextField2ActionPerformed

    private void subjectjTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_subjectjTextField4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_subjectjTextField4ActionPerformed

    private void questionjTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_questionjTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_questionjTextField3ActionPerformed

    private void ARadioButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ARadioButton1ActionPerformed
         correctanswertxtField.setText("A");
    }//GEN-LAST:event_ARadioButton1ActionPerformed

    private void BjRadioButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BjRadioButton2ActionPerformed
         correctanswertxtField.setText("B");
    }//GEN-LAST:event_BjRadioButton2ActionPerformed

    private void CRadioButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CRadioButton3ActionPerformed
         correctanswertxtField.setText("C");
    }//GEN-LAST:event_CRadioButton3ActionPerformed

    private void DjRadioButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DjRadioButton4ActionPerformed
         correctanswertxtField.setText("D");
    }//GEN-LAST:event_DjRadioButton4ActionPerformed

    private void correctanswertxtFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_correctanswertxtFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_correctanswertxtFieldActionPerformed

    private void addquestion1BTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addquestion1BTNActionPerformed
        addQuestion(); 
    }//GEN-LAST:event_addquestion1BTNActionPerformed

    private void savequiz1BTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_savequiz1BTNActionPerformed
         saveQuiz();
    }//GEN-LAST:event_savequiz1BTNActionPerformed

    private void choicejTextField8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_choicejTextField8ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_choicejTextField8ActionPerformed

    private void CjRadioButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CjRadioButton7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CjRadioButton7ActionPerformed

    private void DjRadioButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DjRadioButton8ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_DjRadioButton8ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        jTabbedPane2.setSelectedIndex(4);
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
       jTabbedPane2.setSelectedIndex(3);
    }//GEN-LAST:event_jButton7ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Home().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JRadioButton ARadioButton1;
    private javax.swing.JRadioButton AjRadioButton5;
    private javax.swing.JRadioButton BjRadioButton2;
    private javax.swing.JRadioButton BjRadioButton6;
    private javax.swing.JRadioButton CRadioButton3;
    private javax.swing.JRadioButton CjRadioButton7;
    private javax.swing.JButton CreateQuizBTN;
    private javax.swing.JRadioButton DjRadioButton4;
    private javax.swing.JRadioButton DjRadioButton8;
    private javax.swing.JButton addquestion1BTN;
    private javax.swing.JButton back1BTN;
    private javax.swing.JButton backhomejButton12;
    private javax.swing.JLabel choicejLabel30;
    private javax.swing.JLabel choicejLabel31;
    private javax.swing.JLabel choicejLabel32;
    private javax.swing.JLabel choicejLabel33;
    private javax.swing.JTextField choicejTextField10;
    private javax.swing.JTextField choicejTextField6;
    private javax.swing.JTextField choicejTextField7;
    private javax.swing.JTextField choicejTextField8;
    private javax.swing.JLabel correctanswerLBL;
    private javax.swing.JLabel correctanswerresultjLabel38;
    private javax.swing.JTextField correctanswertxtField;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JTable jTable2;
    private javax.swing.JButton next1BTN;
    private javax.swing.JLabel numbercorrectanswerjLabel42;
    private javax.swing.JLabel numberofquestionsjLabel21;
    private javax.swing.JLabel numberofquestionsjLabel41;
    private javax.swing.JSpinner numberofquestionsjSpinner1;
    private javax.swing.JLabel numberwronganswersjLabel43;
    private javax.swing.JLabel question1LBL;
    private javax.swing.JLabel questionjLabel29;
    private javax.swing.JTextField questionjTextField3;
    private javax.swing.JLabel questionresultjLabel37;
    private javax.swing.JProgressBar questiontrackjProgressBar1;
    private javax.swing.JComboBox<String> quizPickerCombo;
    private javax.swing.JLabel quizresultjLabel36;
    private javax.swing.JLabel quiztitlejLabel19;
    private javax.swing.JTextField quiztitlejTextField2;
    private javax.swing.JButton savequiz1BTN;
    private javax.swing.JLabel scorepercentresultjLabel46;
    private javax.swing.JLabel scoreresultsjLabel34;
    private javax.swing.JLabel scoreresultsjLabel45;
    private javax.swing.JLabel subjectjLabel20;
    private javax.swing.JTextField subjectjTextField4;
    private javax.swing.JLabel wronganwswerresultjLabel39;
    // End of variables declaration//GEN-END:variables
}
