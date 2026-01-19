package com.ultra4kflags.cubaflag;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTasks, editTextDeadlines;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTasks = findViewById(R.id.editTextTasks);
        editTextDeadlines = findViewById(R.id.editTextDeadlines);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateOrderedList();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void generateOrderedList() {
        String tasksRaw = editTextTasks.getText().toString().trim();
        String deadlinesRaw = editTextDeadlines.getText().toString().trim();

        if (tasksRaw.isEmpty() || deadlinesRaw.isEmpty()) {
            Toast.makeText(this, "Enter both tasks and deadlines.", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] tasks = tasksRaw.split("\\r?\\n");
        String[] deadlines = deadlinesRaw.split("\\r?\\n");

        if (tasks.length != deadlines.length) {
            resultText = "Each task must have a matching deadline.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        class Task {
            String title;
            Date deadline;
            String deadlineStr;

            Task(String t, Date d, String s) {
                title = t; deadline = d; deadlineStr = s;
            }
        }

        List<Task> items = new ArrayList<>();

        for (int i = 0; i < tasks.length; i++) {
            String task = tasks[i].trim();
            String deadline = deadlines[i].trim();

            if (task.isEmpty() || deadline.isEmpty()) {
                resultText = "No empty tasks or deadlines allowed.";
                textResult.setText(resultText);
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
                return;
            }

            try {
                Date d = sdf.parse(deadline);
                if (d == null) throw new ParseException("", 0);
                items.add(new Task(task, d, deadline));
            } catch (ParseException e) {
                resultText = "Invalid date format: " + deadline + ". Use YYYY-MM-DD.";
                textResult.setText(resultText);
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
                return;
            }
        }

        Collections.sort(items, new Comparator<Task>() {
            public int compare(Task t1, Task t2) {
                return t1.deadline.compareTo(t2.deadline);
            }
        });

        StringBuilder sb = new StringBuilder();
        sb.append("Ordered Task List:\n");
        for (int i = 0; i < items.size(); i++) {
            sb.append((i+1)).append(". ").append(items.get(i).title)
                    .append(" (").append(items.get(i).deadlineStr).append(")\n");
        }

        resultText = sb.toString().trim();
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FocusOrder Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextTasks.setText("");
        editTextDeadlines.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}