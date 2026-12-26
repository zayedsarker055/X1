package com.x1.assistant;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.x1.assistant.conversation.LocalCommandEngine;
import com.x1.assistant.conversation.LocalCommandResult;
import com.x1.assistant.device.DeviceInfoRepository;

public final class MainActivity extends Activity {
    private static final int LOW_RAM_MESSAGE_LIMIT = 20;
    private static final int STANDARD_MESSAGE_LIMIT = 80;
    private static final int TRIMMED_MESSAGE_LIMIT = 8;

    private LinearLayout messages;
    private ScrollView conversationScroll;
    private EditText messageInput;
    private LocalCommandEngine commandEngine;
    private boolean lowRamProfile;
    private int messageLimit;
    private int textColor;
    private int mutedColor;
    private int surfaceColor;
    private int userBubbleColor;
    private int accentColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DeviceInfoRepository deviceInfoRepository = new DeviceInfoRepository(this);
        commandEngine = new LocalCommandEngine(deviceInfoRepository);
        lowRamProfile = deviceInfoRepository.shouldUseLowRamProfile();
        messageLimit = lowRamProfile ? LOW_RAM_MESSAGE_LIMIT : STANDARD_MESSAGE_LIMIT;
        textColor = getColor(R.color.x1_text);
        mutedColor = getColor(R.color.x1_muted);
        surfaceColor = getColor(R.color.x1_assistant_bubble);
        userBubbleColor = getColor(R.color.x1_user_bubble);
        accentColor = getColor(R.color.x1_accent);
        buildScreen();
        addMessage(false,
                "Hi, I’m X1. I can check device information, battery, memory, storage, and "
                        + "network status locally. Cloud AI and voice are not enabled in this "
                        + "milestone. Try “help” or “battery”.");
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (messages != null) {
            trimMessages(TRIMMED_MESSAGE_LIMIT);
        }
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(getColor(R.color.x1_background));
        root.setPadding(dp(18), dp(12), dp(18), dp(14));
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets systemBars =
                    insets.getInsets(WindowInsets.Type.systemBars());
            android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime());
            view.setPadding(
                    dp(18),
                    dp(12) + systemBars.top,
                    dp(18),
                    dp(14) + Math.max(systemBars.bottom, ime.bottom));
            return insets;
        });

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(4), 0, dp(14));
        header.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        TextView title = label("X1", 25, textColor, true);
        TextView status = label(
                lowRamProfile
                        ? "LOW-MEMORY PROFILE · CLOUD AI NOT CONFIGURED"
                        : "LOCAL MODE · CLOUD AI NOT CONFIGURED",
                10,
                mutedColor,
                true);
        brand.addView(title);
        brand.addView(status);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        Button clearButton = button("Clear");
        clearButton.setOnClickListener(view -> messages.removeAllViews());
        header.addView(clearButton, new LinearLayout.LayoutParams(-2, dp(42)));
        root.addView(header);

        conversationScroll = new ScrollView(this);
        conversationScroll.setFillViewport(true);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        conversationScroll.addView(messages);
        root.addView(conversationScroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setPadding(0, dp(10), 0, 0);

        messageInput = new EditText(this);
        messageInput.setSingleLine(true);
        messageInput.setTextColor(textColor);
        messageInput.setHintTextColor(mutedColor);
        messageInput.setHint("Ask about this device");
        messageInput.setImeOptions(EditorInfo.IME_ACTION_SEND);
        messageInput.setFilters(new InputFilter[] {
                new InputFilter.LengthFilter(lowRamProfile ? 1024 : 4096)
        });
        messageInput.setPadding(dp(14), 0, dp(12), 0);
        messageInput.setBackground(rounded(surfaceColor, dp(18)));
        inputRow.addView(messageInput, new LinearLayout.LayoutParams(0, dp(50), 1));

        Button sendButton = button("Send");
        sendButton.setTextColor(Color.WHITE);
        sendButton.setBackground(rounded(accentColor, dp(18)));
        LinearLayout.LayoutParams sendParams =
                new LinearLayout.LayoutParams(-2, dp(50));
        sendParams.setMargins(dp(8), 0, 0, 0);
        inputRow.addView(sendButton, sendParams);
        root.addView(inputRow);

        Button voiceButton = button("Voice unavailable");
        voiceButton.setEnabled(false);
        voiceButton.setAlpha(0.65f);
        LinearLayout.LayoutParams voiceParams =
                new LinearLayout.LayoutParams(-1, dp(40));
        voiceParams.topMargin = dp(6);
        root.addView(voiceButton, voiceParams);

        sendButton.setOnClickListener(view -> sendCurrentMessage());
        messageInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendCurrentMessage();
                return true;
            }
            return false;
        });
        setContentView(root);
    }

    private void sendCurrentMessage() {
        String message = messageInput.getText().toString().trim();
        if (message.isEmpty()) {
            return;
        }
        messageInput.setText("");
        addMessage(true, message);
        LocalCommandResult result = commandEngine.process(message);
        addMessage(false, result.getResponse());
    }

    private void addMessage(boolean fromUser, String text) {
        TextView bubble = label(text, 15, textColor, false);
        bubble.setPadding(dp(14), dp(11), dp(14), dp(11));
        bubble.setBackground(rounded(
                fromUser ? userBubbleColor : surfaceColor, dp(18)));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-2, -2);
        params.setMargins(0, dp(5), 0, dp(9));
        params.gravity = fromUser ? Gravity.END : Gravity.START;
        bubble.setMaxWidth(getResources().getDisplayMetrics().widthPixels - dp(72));
        messages.addView(bubble, params);
        trimMessages(messageLimit);
        conversationScroll.post(() -> conversationScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private void trimMessages(int limit) {
        while (messages.getChildCount() > limit) {
            messages.removeViewAt(0);
        }
    }

    private TextView label(String text, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private Button button(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setPadding(dp(13), 0, dp(13), 0);
        return button;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
