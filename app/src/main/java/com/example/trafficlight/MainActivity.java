package com.example.trafficlight;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private ConstraintLayout myConstraintLayout;
    private TextView myTextView;
    private TextView timerTextView;

    private Button redButton;
    private Button yellowButton;
    private Button greenButton;
    private Button autoButton;

    private CountDownTimer countDownTimer;
    private boolean isAutoRunning = false;
    private int currentLightIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        myConstraintLayout = findViewById(R.id.root_layout);
        myTextView = findViewById(R.id.textView);
        timerTextView = findViewById(R.id.textViewTimer);

        redButton = findViewById(R.id.button_red);
        yellowButton = findViewById(R.id.button_yellow);
        greenButton = findViewById(R.id.button_green);
        autoButton = findViewById(R.id.button_auto);

        // кнопка "Красный" (setOnClickListener)
        redButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                myTextView.setText(R.string.red);
                myConstraintLayout.setBackgroundColor(
                        ContextCompat.getColor(MainActivity.this, R.color.redColor)
                );
            }
        });

        // кнопка "Зеленый" (setOnClickListener)
        greenButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                myTextView.setText(R.string.green);
                myConstraintLayout.setBackgroundColor(
                        ContextCompat.getColor(MainActivity.this, R.color.greenColor)
                );
            }
        });

        // кнопка "Авто" (setOnClickListener)
        autoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isAutoRunning) {
                    startAutoMode();
                } else {
                    stopAutoMode();
                }
            }
        });
    }

    // кнопка "Желтый" (android:onClick)
    public void onYellowButtonClick(View view) {
        myTextView.setText(R.string.yellow);
        myConstraintLayout.setBackgroundColor(
                ContextCompat.getColor(this, R.color.yellowColor)
        );
    }

    // включение авторежима
    private void startAutoMode() {
        isAutoRunning = true;
        currentLightIndex = 0;
        autoButton.setText(R.string.auto_stop);
        setManualButtonsEnabled(false); // блокируем кнопки красный зеленый и желтый
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.grayColor)); // цвет фона серый
        applyColor();
        startTimer();
    }

    // остановка авторежима
    private void stopAutoMode() {
        isAutoRunning = false;
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        autoButton.setText(R.string.auto_start);
        timerTextView.setText(R.string.timer_default);
        setManualButtonsEnabled(true);
        resetButtonsColor();
        myTextView.setText(R.string.red);
        myConstraintLayout.setBackgroundColor(
                ContextCompat.getColor(this, R.color.redColor)
        );
    }

    // Таймер
    private void startTimer() {
        int duration = getResources().getInteger(R.integer.timer_duration_ms);
        int tick = getResources().getInteger(R.integer.timer_tick_ms);

        countDownTimer = new CountDownTimer(duration, tick) {
            @Override
            public void onTick(long millisUntilFinished) {
                long secondsLeft = (millisUntilFinished / 1000) + 1;
                // Каждую секунду обновляем TextView строкой из ресурсов
                timerTextView.setText(getString(R.string.timer_format, secondsLeft));
            }

            @Override
            public void onFinish() {
                currentLightIndex = (currentLightIndex + 1) % 3;
                applyColor();

                // И запускаем таймер на 1 минуту заново
                if (isAutoRunning) {
                    startTimer();
                }
            }
        }.start();
    }

    // переключение цветов
    private void applyColor() {
        resetButtonsColor();

        if (currentLightIndex == 0) {
            setButtonTint(redButton, R.color.redColor);
            myTextView.setText(R.string.red);
        } else if (currentLightIndex == 1) {
            setButtonTint(yellowButton, R.color.yellowColor);
            myTextView.setText(R.string.yellow);
        } else if (currentLightIndex == 2) {
            setButtonTint(greenButton, R.color.greenColor);
            myTextView.setText(R.string.green);
        }
    }

    // сброс цвета
    private void resetButtonsColor() {
        int defaultBg = ContextCompat.getColor(this, R.color.defaultButtonColor);
        int whiteText = ContextCompat.getColor(this, R.color.white);

        redButton.setBackgroundTintList(ColorStateList.valueOf(defaultBg));
        redButton.setTextColor(whiteText);

        yellowButton.setBackgroundTintList(ColorStateList.valueOf(defaultBg));
        yellowButton.setTextColor(whiteText);

        greenButton.setBackgroundTintList(ColorStateList.valueOf(defaultBg));
        greenButton.setTextColor(whiteText);
    }

    // окрашивание активной кнопки
    private void setButtonTint(Button button, int colorResId) {
        int bgColor = ContextCompat.getColor(this, colorResId);
        button.setBackgroundTintList(ColorStateList.valueOf(bgColor));

        if (colorResId == R.color.yellowColor || colorResId == R.color.greenColor) {
            button.setTextColor(ContextCompat.getColor(this, R.color.black));
        } else {
            button.setTextColor(ContextCompat.getColor(this, R.color.white));
        }
    }

    // блокировка ручных кнопок
    private void setManualButtonsEnabled(boolean enabled) {
        redButton.setClickable(enabled);
        yellowButton.setClickable(enabled);
        greenButton.setClickable(enabled);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}