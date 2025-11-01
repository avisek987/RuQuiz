package com.example.ruquiz;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ruquiz.databinding.ActivityQuizBinding;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;

public class QuizActivity extends AppCompatActivity {

    ActivityQuizBinding binding;
    ArrayList<Question> questions;
    int index = 0;
    Question question;
    CountDownTimer timer;
    FirebaseFirestore database;
    int correctAnswers = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Add click listeners
        binding.nextBtn.setOnClickListener(this::onClick);
        binding.quitBtn.setOnClickListener(this::onClick);
        binding.option1.setOnClickListener(this::onClick);
        binding.option2.setOnClickListener(this::onClick);
        binding.option3.setOnClickListener(this::onClick);
        binding.option4.setOnClickListener(this::onClick);

        questions = new ArrayList<>();
        database = FirebaseFirestore.getInstance();

        String catId = getIntent().getStringExtra("catId");

        // Fetch all questions for that category
        database.collection("categories").document(catId)
                .collection("questions")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        questions.clear();
                        for (DocumentSnapshot snapshot : queryDocumentSnapshots.getDocuments()) {
                            Question q = snapshot.toObject(Question.class);
                            if (q != null) {
                                questions.add(q);
                            }
                        }

                        // Shuffle all questions to randomize
                        Collections.shuffle(questions);

                        // Take only first 5 questions to avoid repetition
                        if (questions.size() > 5) {
                            questions = new ArrayList<>(questions.subList(0, 5));
                        }

                        // Start quiz
                        index = 0;
                        setNextQuestion();
                    }
                });

        resetTimer();
    }

    void resetTimer() {
        timer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                binding.timer.setText(String.valueOf(millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                // When timer finishes, move to next question automatically (optional)
                if (index < questions.size() - 1) {
                    index++;
                    setNextQuestion();
                } else {
                    finishQuiz();
                }
            }
        };
    }

    void showAnswer() {
        if (question.getAnswer().equals(binding.option1.getText().toString()))
            binding.option1.setBackground(getResources().getDrawable(R.drawable.option_right));
        if (question.getAnswer().equals(binding.option2.getText().toString()))
            binding.option2.setBackground(getResources().getDrawable(R.drawable.option_right));
        if (question.getAnswer().equals(binding.option3.getText().toString()))
            binding.option3.setBackground(getResources().getDrawable(R.drawable.option_right));
        if (question.getAnswer().equals(binding.option4.getText().toString()))
            binding.option4.setBackground(getResources().getDrawable(R.drawable.option_right));
    }

    void setNextQuestion() {
        if (timer != null)
            timer.cancel();
        timer.start();

        if (index < questions.size()) {
            question = questions.get(index);
            binding.questionCounter.setText(String.format("%d/%d", index + 1, questions.size()));
            binding.question.setText(question.getQuestion());
            binding.option1.setText(question.getOption1());
            binding.option2.setText(question.getOption2());
            binding.option3.setText(question.getOption3());
            binding.option4.setText(question.getOption4());
        }
    }

    void checkAnswer(TextView textView) {
        String selectedAnswer = textView.getText().toString();
        if (selectedAnswer.equals(question.getAnswer())) {
            correctAnswers++;
            textView.setBackground(getResources().getDrawable(R.drawable.option_right));
            Toast.makeText(this, "Correct Answer!", Toast.LENGTH_SHORT).show();
        } else {
            showAnswer();
            textView.setBackground(getResources().getDrawable(R.drawable.option_wrong));
            Toast.makeText(this, "Incorrect! Correct answer: " + question.getAnswer(), Toast.LENGTH_SHORT).show();
        }
    }

    void reset() {
        binding.option1.setBackground(getResources().getDrawable(R.drawable.option_unselected));
        binding.option2.setBackground(getResources().getDrawable(R.drawable.option_unselected));
        binding.option3.setBackground(getResources().getDrawable(R.drawable.option_unselected));
        binding.option4.setBackground(getResources().getDrawable(R.drawable.option_unselected));
    }

    void finishQuiz() {
        Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
        intent.putExtra("correct", correctAnswers);
        intent.putExtra("total", questions.size());
        startActivity(intent);
        finish();
    }

    public void onClick(View view) {
        int id = view.getId();

        if (id == R.id.option_1 || id == R.id.option_2 || id == R.id.option_3 || id == R.id.option_4) {
            if (timer != null)
                timer.cancel();
            checkAnswer((TextView) view);

        } else if (id == R.id.nextBtn) {
            reset();
            if (index < questions.size() - 1) {
                index++;
                setNextQuestion();
            } else {
                finishQuiz();
            }

        } else if (id == R.id.quitBtn) {
            finish();
        }
    }
}
