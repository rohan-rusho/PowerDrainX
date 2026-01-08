package com.dopital.pro;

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

public class MainActivity extends AppCompatActivity {

    private EditText editTextBatteryPercent, editTextUsageRate;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textPowerDrainResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBatteryPercent = findViewById(R.id.editTextBatteryPercent);
        editTextUsageRate = findViewById(R.id.editTextUsageRate);
        btnCalculate = findViewById(R.id.btnCalculateTimeLeft);
        btnCopy = findViewById(R.id.btnCopyPowerDrain);
        btnShare = findViewById(R.id.btnSharePowerDrain);
        btnReset = findViewById(R.id.btnResetPowerDrain);
        resultCard = findViewById(R.id.resultCardPowerDrainX);
        textPowerDrainResult = findViewById(R.id.textPowerDrainXResult);

        resultCard.setVisibility(View.VISIBLE);
        textPowerDrainResult.setText("Time remaining will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateTimeRemaining());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateTimeRemaining() {
        String percentStr = editTextBatteryPercent.getText().toString().trim();
        String usageStr = editTextUsageRate.getText().toString().trim();

        if (percentStr.isEmpty() || usageStr.isEmpty()) {
            Toast.makeText(this, "Enter both battery % and usage rate.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float percent = Float.parseFloat(percentStr);
            float usage = Float.parseFloat(usageStr);

            if (percent < 0 || percent > 100 || usage <= 0) {
                resultText = "Enter valid % (0-100) and usage rate > 0.";
            } else {
                float hoursLeft = percent / usage;
                int hours = (int) hoursLeft;
                int minutes = (int) ((hoursLeft - hours) * 60);
                String hrStr = hours > 0 ? hours + " hr " : "";
                String minStr = minutes > 0 ? minutes + " min" : "";
                String sep = (!hrStr.isEmpty() && !minStr.isEmpty()) ? " " : "";
                String both = hrStr + sep + minStr;
                if (both.isEmpty()) both = "less than 1 min";
                resultText = "Time Remaining: " + both;
            }

            textPowerDrainResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Time Remaining:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Time Remaining:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textPowerDrainResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Time Remaining:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PowerDrainX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Time Remaining:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextBatteryPercent.setText("");
        editTextUsageRate.setText("");
        resultText = "";
        textPowerDrainResult.setText("Time remaining will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}