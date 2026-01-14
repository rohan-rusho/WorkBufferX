package com.aashriyatech.apptechpayscustomer;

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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class MainActivity extends AppCompatActivity {

    private EditText editTextDeadline, editTextBufferDays;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textWorkBufferXResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDeadline = findViewById(R.id.editTextDeadline);
        editTextBufferDays = findViewById(R.id.editTextBufferDays);
        btnCalculate = findViewById(R.id.btnCalculateWorkBufferX);
        btnCopy = findViewById(R.id.btnCopyWorkBufferX);
        btnShare = findViewById(R.id.btnShareWorkBufferX);
        btnReset = findViewById(R.id.btnResetWorkBufferX);
        resultCard = findViewById(R.id.resultCardWorkBufferX);
        textWorkBufferXResult = findViewById(R.id.textWorkBufferXResult);

        resultCard.setVisibility(View.VISIBLE);
        textWorkBufferXResult.setText("Safe completion date will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateWorkBufferX());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateWorkBufferX() {
        String deadlineStr = editTextDeadline.getText().toString().trim();
        String bufferStr = editTextBufferDays.getText().toString().trim();

        if (deadlineStr.isEmpty() || bufferStr.isEmpty()) {
            Toast.makeText(this, "Enter both deadline and buffer days.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false);
            Date deadline = sdf.parse(deadlineStr);

            int bufferDays = Integer.parseInt(bufferStr);
            if (bufferDays < 0) {
                resultText = "Buffer days must be 0 or more.";
            } else {
                Calendar cal = Calendar.getInstance();
                cal.setTime(deadline);
                cal.add(Calendar.DAY_OF_YEAR, -bufferDays);
                Date safeDate = cal.getTime();
                String safeDateStr = sdf.format(safeDate);

                resultText = "Safe Completion Date: " + safeDateStr;
            }
            textWorkBufferXResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Safe Completion Date:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Safe Completion Date:") ? View.VISIBLE : View.GONE);

        } catch (Exception e) {
            resultText = "Enter deadline as YYYY-MM-DD (e.g. 2024-06-25)";
            textWorkBufferXResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Safe Completion Date:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WorkBufferX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Safe Completion Date:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextDeadline.setText("");
        editTextBufferDays.setText("");
        resultText = "";
        textWorkBufferXResult.setText("Safe completion date will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}