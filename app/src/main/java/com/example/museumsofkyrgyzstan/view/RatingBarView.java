package com.example.museumsofkyrgyzstan.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.example.museumsofkyrgyzstan.R;

public class RatingBarView extends LinearLayout {
    private ImageView star1, star2, star3, star4, star5;
    private int currentRating = 0;
    private OnRatingChangedListener listener;

    public interface OnRatingChangedListener {
        void onRatingChanged(int rating);
    }

    public RatingBarView(Context context) {
        super(context);
        init(context);
    }

    public RatingBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.rating_bar, this, true);

        star1 = view.findViewById(R.id.star1);
        star2 = view.findViewById(R.id.star2);
        star3 = view.findViewById(R.id.star3);
        star4 = view.findViewById(R.id.star4);
        star5 = view.findViewById(R.id.star5);

        setupStarClickListeners();
    }

    private void setupStarClickListeners() {
        View.OnClickListener starClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int rating = 0;
                if (v.getId() == R.id.star1) rating = 1;
                else if (v.getId() == R.id.star2) rating = 2;
                else if (v.getId() == R.id.star3) rating = 3;
                else if (v.getId() == R.id.star4) rating = 4;
                else if (v.getId() == R.id.star5) rating = 5;

                setRating(rating);
            }
        };

        star1.setOnClickListener(starClickListener);
        star2.setOnClickListener(starClickListener);
        star3.setOnClickListener(starClickListener);
        star4.setOnClickListener(starClickListener);
        star5.setOnClickListener(starClickListener);
    }

    public void setRating(int rating) {
        if (rating < 0 || rating > 5) return;

        currentRating = rating;
        updateStars();

        if (listener != null) {
            listener.onRatingChanged(rating);
        }
    }

    public int getRating() {
        return currentRating;
    }

    private void updateStars() {
        // Получаем ресурсы
        int starFilled = R.drawable.ic_star_filled;   // Желтая заполненная
        int starBorder = R.drawable.ic_star_border;   // Серая пустая

        // Обновляем все звезды в зависимости от рейтинга
        star1.setImageResource(currentRating >= 1 ? starFilled : starBorder);
        star2.setImageResource(currentRating >= 2 ? starFilled : starBorder);
        star3.setImageResource(currentRating >= 3 ? starFilled : starBorder);
        star4.setImageResource(currentRating >= 4 ? starFilled : starBorder);
        star5.setImageResource(currentRating >= 5 ? starFilled : starBorder);

        // Добавляем анимацию при изменении
        if (currentRating > 0) {
            animateStars();
        }
    }

    // Метод для анимации звезд
    private void animateStars() {
        // Простая анимация масштабирования
        View[] stars = {star1, star2, star3, star4, star5};

        for (int i = 0; i < currentRating; i++) {
            final View star = stars[i];
            star.animate()
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(200)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            star.animate()
                                    .scaleX(1.0f)
                                    .scaleY(1.0f)
                                    .setDuration(200)
                                    .start();
                        }
                    })
                    .start();
        }
    }

    public void setOnRatingChangedListener(OnRatingChangedListener listener) {
        this.listener = listener;
    }

    // ЕДИНСТВЕННЫЙ метод setEditable - объединяем всю логику здесь
    public void setEditable(boolean editable) {
        // Делаем звезды кликабельными или нет
        star1.setClickable(editable);
        star2.setClickable(editable);
        star3.setClickable(editable);
        star4.setClickable(editable);
        star5.setClickable(editable);

        // Визуальная обратная связь - прозрачность
        float alpha = editable ? 1.0f : 0.7f;
        star1.setAlpha(alpha);
        star2.setAlpha(alpha);
        star3.setAlpha(alpha);
        star4.setAlpha(alpha);
        star5.setAlpha(alpha);

        // Эффекты наведения только для кликабельных звезд
        if (editable) {
            setupHoverEffects();
        } else {
            removeHoverEffects();
        }
    }

    private void setupHoverEffects() {
        // Эффект при наведении на звезду
        View.OnTouchListener touchListener = new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                switch (event.getAction()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        v.setScaleX(1.1f);
                        v.setScaleY(1.1f);
                        break;
                    case android.view.MotionEvent.ACTION_UP:
                    case android.view.MotionEvent.ACTION_CANCEL:
                        v.setScaleX(1.0f);
                        v.setScaleY(1.0f);
                        break;
                }
                return false;
            }
        };

        star1.setOnTouchListener(touchListener);
        star2.setOnTouchListener(touchListener);
        star3.setOnTouchListener(touchListener);
        star4.setOnTouchListener(touchListener);
        star5.setOnTouchListener(touchListener);
    }

    private void removeHoverEffects() {
        star1.setOnTouchListener(null);
        star2.setOnTouchListener(null);
        star3.setOnTouchListener(null);
        star4.setOnTouchListener(null);
        star5.setOnTouchListener(null);

        // Возвращаем нормальный размер
        star1.setScaleX(1.0f);
        star1.setScaleY(1.0f);
        star2.setScaleX(1.0f);
        star2.setScaleY(1.0f);
        star3.setScaleX(1.0f);
        star3.setScaleY(1.0f);
        star4.setScaleX(1.0f);
        star4.setScaleY(1.0f);
        star5.setScaleX(1.0f);
        star5.setScaleY(1.0f);
    }
}