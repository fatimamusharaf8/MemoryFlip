package com.example.memoryflip;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // 4x4 = 16 cards, 8 pairs
    private static final int GRID_SIZE = 4;
    private static final int TOTAL_CARDS = GRID_SIZE * GRID_SIZE;

    private final String[] EMOJIS = {"🐶","🐱","🐭","🐹","🐰","🦊","🐻","🐼"};

    private CardView[] cards;
    private int firstFlipped  = -1;
    private int secondFlipped = -1;
    private int matchesFound  = 0;
    private int moveCount     = 0;
    private boolean canFlip   = true;

    private TextView tvMoves, tvMatches, tvStatus;
    private Button   btnRestart;
    private GridLayout gridLayout;

    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvMoves    = findViewById(R.id.tvMoves);
        tvMatches  = findViewById(R.id.tvMatches);
        tvStatus   = findViewById(R.id.tvStatus);
        btnRestart = findViewById(R.id.btnRestart);
        gridLayout = findViewById(R.id.gridLayout);

        btnRestart.setOnClickListener(v -> startNewGame());
        startNewGame();
    }

    private void startNewGame() {
        gridLayout.removeAllViews();
        cards        = new CardView[TOTAL_CARDS];
        firstFlipped  = -1;
        secondFlipped = -1;
        matchesFound  = 0;
        moveCount     = 0;
        canFlip       = true;

        tvMoves.setText("Moves: 0");
        tvMatches.setText("Matches: 0/8");
        tvStatus.setText("Find all matching pairs! 🃏");

        // Build shuffled card values
        List<String> values = new ArrayList<>();
        for (String emoji : EMOJIS) {
            values.add(emoji);
            values.add(emoji);
        }
        Collections.shuffle(values);

        int cardSizeDp = 80;
        int cardSizePx = (int) (cardSizeDp * getResources().getDisplayMetrics().density);
        int marginPx   = (int) (4 * getResources().getDisplayMetrics().density);

        for (int i = 0; i < TOTAL_CARDS; i++) {
            CardView card = new CardView(this, i, values.get(i));
            final int idx = i;
            card.setOnClickListener(v -> onCardClick(idx));

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width  = cardSizePx;
            params.height = cardSizePx;
            params.setMargins(marginPx, marginPx, marginPx, marginPx);
            card.setLayoutParams(params);

            cards[i] = card;
            gridLayout.addView(card);
        }
    }

    private void onCardClick(int index) {
        if (!canFlip) return;
        CardView card = cards[index];
        if (card.isFlipped() || card.isMatched()) return;

        card.flip(true);

        if (firstFlipped == -1) {
            firstFlipped = index;
        } else {
            secondFlipped = index;
            canFlip = false;
            moveCount++;
            tvMoves.setText("Moves: " + moveCount);
            checkMatch();
        }
    }

    private void checkMatch() {
        String val1 = cards[firstFlipped].getValue();
        String val2 = cards[secondFlipped].getValue();

        if (val1.equals(val2)) {
            // Match found!
            cards[firstFlipped].setMatched(true);
            cards[secondFlipped].setMatched(true);
            matchesFound++;
            tvMatches.setText("Matches: " + matchesFound + "/8");
            tvStatus.setText("Great match! 🎉 Keep going!");

            firstFlipped  = -1;
            secondFlipped = -1;
            canFlip       = true;

            if (matchesFound == TOTAL_CARDS / 2) {
                tvStatus.setText("🏆 You Won! " + moveCount + " moves!");
            }
        } else {
            // No match — flip back after delay
            tvStatus.setText("No match, try again...");
            final int f = firstFlipped, s = secondFlipped;
            handler.postDelayed(() -> {
                cards[f].flip(false);
                cards[s].flip(false);
                firstFlipped  = -1;
                secondFlipped = -1;
                canFlip       = true;
                tvStatus.setText("Find all matching pairs! 🃏");
            }, 900);
        }
    }
}
