package com.example.memoryflip;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;

public class CardView extends FrameLayout {

    private TextView tvFront;
    private TextView tvBack;
    private boolean flipped = false;
    private boolean matched = false;
    private String value;
    private int index;

    public CardView(Context context, int index, String value) {
        super(context);
        this.index = index;
        this.value = value;
        init(context);
    }

    private void init(Context context) {
        setBackground(ContextCompat.getDrawable(context, R.drawable.card_back_bg));
        setElevation(6f);

        // Back face (shown by default - question mark)
        tvBack = new TextView(context);
        tvBack.setText("?");
        tvBack.setTextSize(30f);
        tvBack.setTextColor(Color.WHITE);
        tvBack.setGravity(Gravity.CENTER);
        LayoutParams backParams = new LayoutParams(
            LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        tvBack.setLayoutParams(backParams);

        // Front face (emoji)
        tvFront = new TextView(context);
        tvFront.setText(value);
        tvFront.setTextSize(34f);
        tvFront.setGravity(Gravity.CENTER);
        tvFront.setAlpha(0f);
        LayoutParams frontParams = new LayoutParams(
            LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        tvFront.setLayoutParams(frontParams);

        addView(tvBack);
        addView(tvFront);
    }

    public void flip(boolean showFront) {
        flipped = showFront;
        if (showFront) {
            animateFlip(tvBack, tvFront,
                ContextCompat.getDrawable(getContext(), R.drawable.card_front_bg));
        } else {
            animateFlip(tvFront, tvBack,
                ContextCompat.getDrawable(getContext(), R.drawable.card_back_bg));
        }
    }

    private void animateFlip(TextView hideView, TextView showView,
                             android.graphics.drawable.Drawable newBg) {
        int duration = 200;
        ObjectAnimator rotateOut = ObjectAnimator.ofFloat(this, "rotationY", 0f, 90f);
        rotateOut.setDuration(duration);
        rotateOut.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator rotateIn = ObjectAnimator.ofFloat(this, "rotationY", -90f, 0f);
        rotateIn.setDuration(duration);
        rotateIn.setInterpolator(new AccelerateDecelerateInterpolator());

        rotateOut.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                hideView.setAlpha(0f);
                showView.setAlpha(1f);
                setBackground(newBg);
                if (matched) {
                    setBackground(ContextCompat.getDrawable(
                        getContext(), R.drawable.card_matched_bg));
                }
                rotateIn.start();
            }
        });

        rotateOut.start();
    }

    public boolean isFlipped() { return flipped; }
    public boolean isMatched() { return matched; }
    public String  getValue()  { return value; }

    public void setMatched(boolean matched) {
        this.matched = matched;
        setBackground(ContextCompat.getDrawable(getContext(), R.drawable.card_matched_bg));
    }
}
