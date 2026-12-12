package com.example.heshonit;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.util.AdviceClient;
import com.example.heshonit.util.Async;

/** צ'אט עם יועד החיסכון. השאלה והנתונים נשלחים לשרת, והשרת פונה למודל. */
public class ChatActivity extends BaseActivity {
    private LinearLayout container;
    private ScrollView scroll;
    private EditText etMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        wireBack();
        container = findViewById(R.id.messagesContainer);
        scroll = findViewById(R.id.scrollMessages);
        etMessage = findViewById(R.id.etMessage);
        addBubble("היי! אפשר לשאול אותי איפה לקצץ, או איך להגיע ליעד החיסכון.", false);
        findViewById(R.id.btnSend).setOnClickListener(v -> send());
    }

    private void send() {
        String q = etMessage.getText().toString().trim();
        if (q.isEmpty()) return;
        etMessage.setText("");
        addBubble(q, true);
        TextView typing = addBubble("חושב...", false);
        String uid = uid();
        Async.io(() -> {
            String answer = AdviceClient.ask(AppDatabase.get(this), uid, q);
            Async.ui(() -> {
                typing.setText(answer);
                scroll.fullScroll(ScrollView.FOCUS_DOWN);
            });
        });
    }

    private TextView addBubble(String text, boolean mine) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(15);
        tv.setPadding(32, 20, 32, 20);
        tv.setBackgroundResource(mine ? R.drawable.bubble_user : R.drawable.bubble_bot);
        tv.setTextColor(mine ? 0xFFFFFFFF : 0xFF0F172A);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 8, 0, 8);
        lp.gravity = mine ? Gravity.START : Gravity.END;
        tv.setLayoutParams(lp);
        container.addView(tv);
        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
        return tv;
    }
}
