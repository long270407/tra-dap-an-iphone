package com.long270407.snapanswer;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private static final int PICK_IMAGE = 11;
    private static final int BACKGROUND = 0xFFF5F6FB;
    private static final int INK = 0xFF172343;
    private static final int ACCENT = 0xFF4153C1;
    private static final int MUTED = 0xFF49536F;

    private Lookup lookup;
    private final Runnable stateChanged = this::render;
    private EditText question;
    private TextView result;
    private TextView status;
    private ProgressBar progress;
    private Button chooseImage;
    private Button groqButton;
    private Button chatGptButton;
    private Button keyButton;
    private Button connectButton;
    private Button usageButton;
    private TextView accountStatus;
    private boolean rendering;

    @Override public void onCreate(Bundle savedState) {
        super.onCreate(savedState);
        lookup = Lookup.get(this);
        setContentView(createScreen());
        if (savedState == null) handle(getIntent());
    }

    @Override protected void onStart() {
        super.onStart();
        lookup.observe(stateChanged);
        render();
    }

    @Override protected void onStop() {
        lookup.removeObserver(stateChanged);
        super.onStop();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handle(intent);
    }

    private void handle(Intent intent) {
        if (!Intent.ACTION_SEND.equals(intent.getAction()) || intent.getType() == null
                || !intent.getType().startsWith("image/")) return;
        Object shared = Build.VERSION.SDK_INT >= 33 ? intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri.class)
                : intent.getParcelableExtra(Intent.EXTRA_STREAM);
        if (shared instanceof Uri image) lookup.receive(image);
    }

    private View createScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BACKGROUND);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setFocusableInTouchMode(true);
        scroll.addView(content);
        if (Build.VERSION.SDK_INT >= 30) {
            scroll.setOnApplyWindowInsetsListener((view, insets) -> {
                var safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                        | WindowInsets.Type.ime());
                content.setPadding(dp(20) + safe.left, dp(18) + safe.top, dp(20) + safe.right, dp(22) + safe.bottom);
                return insets;
            });
        }
        content.setPadding(dp(20), dp(24), dp(20), dp(24));

        TextView title = label("SnapAnswer", 32, INK, true);
        if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        content.addView(title);
        content.addView(label("Tra đáp án từ ảnh màn hình", 16, MUTED, false));

        chooseImage = button("Chọn ảnh màn hình", true, this::pickImage);
        add(content, chooseImage, 20);
        Button tile = button("Thiết lập nút chụp nhanh", false, this::showTileHelp);
        add(content, tile, 8);

        LinearLayout editor = card();
        add(content, editor, 18);
        editor.addView(label("Câu hỏi", 18, INK, true));
        question = new EditText(this);
        question.setHint("Nhập hoặc sửa chữ nhận dạng");
        question.setTextColor(INK);
        question.setHintTextColor(MUTED);
        question.setTextSize(16);
        question.setGravity(Gravity.TOP | Gravity.START);
        question.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        question.setMinLines(3);
        question.setMaxLines(8);
        question.setFreezesText(false);
        question.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!rendering) lookup.edit(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        add(editor, question, 8);
        groqButton = button("Tra đáp án", true, () -> lookup.lookup());
        add(editor, groqButton, 12);
        chatGptButton = button("Sao chép và mở ChatGPT", false, this::openChatGpt);
        add(editor, chatGptButton, 8);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(true);
        add(content, progress, 12);
        status = label("", 14, MUTED, false);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(content, status, 12);
        result = label("", 18, INK, true);
        result.setTextIsSelectable(true);
        result.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        result.setBackground(background(0xFFE6EBFF, 18));
        result.setPadding(dp(16), dp(15), dp(16), dp(15));
        add(content, result, 12);

        LinearLayout account = card();
        add(content, account, 16);
        account.addView(label("Tài khoản ChatGPT", 18, INK, true));
        accountStatus = label("", 14, MUTED, false);
        accountStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(account, accountStatus, 6);
        connectButton = button("Tiếp tục bằng ChatGPT", false, this::manageChatGpt);
        add(account, connectButton, 8);
        usageButton = button("Quản lý lượt ChatGPT", false, this::manageUsage);
        add(account, usageButton, 8);

        keyButton = button("Thiết lập Groq", false, this::editKey);
        add(content, keyButton, 16);
        content.requestFocus();
        return scroll;
    }

    private void render() {
        Lookup.State state = lookup.state();
        rendering = true;
        if (!question.getText().toString().equals(state.text())) {
            question.setText(state.text());
        }
        rendering = false;
        question.setEnabled(!state.busy());
        chooseImage.setEnabled(!state.busy());
        keyButton.setEnabled(!state.busy());
        boolean hasKey = lookup.groqKey.exists();
        boolean hasText = !state.text().trim().isEmpty();
        var profile = lookup.chatGpt.active();
        boolean connected = profile != null && profile.enabled();
        boolean prefersChatGpt = lookup.chatGpt.preferred();
        keyButton.setText(hasKey ? "Quản lý khóa Groq" : "Thiết lập Groq");
        groqButton.setText(prefersChatGpt ? R.string.lookup_chatgpt : R.string.lookup_groq);
        groqButton.setEnabled(!state.busy() && hasText && lookup.canLookup());
        chatGptButton.setEnabled(!state.busy() && hasText);
        connectButton.setEnabled(!lookup.accountBusy() && !state.busy());
        connectButton.setText(lookup.chatGpt.profiles().isEmpty() ? R.string.continue_chatgpt : R.string.manage_chatgpt);
        usageButton.setVisibility(connected ? View.VISIBLE : View.GONE);
        String account = profile == null ? "Kết nối tài khoản ChatGPT sẵn có để tra tự động, không cần khóa API."
                : profile.label() + "\n" + (connected
                        ? (prefersChatGpt ? "Đang dùng gói ChatGPT để tra." : "Đã kết nối. Hiện dùng Groq để tra.")
                        : "Chưa bật quyền dùng gói ChatGPT.");
        if (!lookup.accountStatus().isEmpty()) account += "\n" + lookup.accountStatus();
        accountStatus.setText(account);
        progress.setVisibility(state.busy() ? View.VISIBLE : View.GONE);
        String message = state.status();
        if (message.isEmpty() && !lookup.canLookup() && state.answer().isEmpty()) {
            message = "Kết nối ChatGPT hoặc thiết lập Groq để hiện đáp án ngay trong SnapAnswer.";
        }
        status.setText(message);
        status.setVisibility(message.isEmpty() ? View.GONE : View.VISIBLE);
        result.setText(state.answer().isEmpty() ? "" : "Đáp án gợi ý\n" + state.answer());
        result.setVisibility(state.answer().isEmpty() ? View.GONE : View.VISIBLE);
        if (lookup.takePlanWelcome()) {
            new AlertDialog.Builder(this)
                    .setTitle("Đang dùng gói ChatGPT của bạn")
                    .setMessage("Các lượt tra đủ điều kiện sẽ tính vào gói ChatGPT của bạn. Khi bấm ô chụp nhanh, SnapAnswer gửi phần chữ đọc được đến OpenAI để trả lời. Bạn có thể xem hạn mức trong cài đặt ChatGPT.")
                    .setPositiveButton("Đã hiểu", null).show();
        }
    }

    private void pickImage() {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*")
                .addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(pick, PICK_IMAGE);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            lookup.receive(data.getData());
        }
    }

    private void showTileHelp() {
        new AlertDialog.Builder(this)
                .setTitle("Thêm SnapAnswer vào Cài đặt nhanh")
                .setMessage("Vuốt xuống để mở Cài đặt nhanh, nhấn Sửa và kéo ô SnapAnswer vào khu vực đang dùng. Khi đề đang mở, chạm ô và xác nhận quyền chụp. Kết quả xuất hiện trong thông báo khi bạn đã cho phép thông báo.")
                .setPositiveButton("Bật thông báo", (dialog, which) -> {
                    if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                            != PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 12);
                    } else {
                        startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, getPackageName()));
                    }
                })
                .setNegativeButton("Đóng", null).show();
    }

    private void openChatGpt() {
        ClipData clip = ClipData.newPlainText("Câu hỏi SnapAnswer", AnswerClient.prompt(lookup.state().text().trim()));
        PersistableBundle extras = new PersistableBundle();
        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
        ClipDescription description = clip.getDescription();
        description.setExtras(extras);
        getSystemService(ClipboardManager.class).setPrimaryClip(clip);
        Intent app = getPackageManager().getLaunchIntentForPackage("com.openai.chatgpt");
        if (app == null) app = new Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com/"));
        try {
            startActivity(app);
            android.widget.Toast.makeText(this, "Đã sao chép. Hãy dán và gửi trong ChatGPT.",
                    android.widget.Toast.LENGTH_LONG).show();
        } catch (android.content.ActivityNotFoundException exception) {
            status.setText(R.string.chatgpt_prompt_copied);
            status.setVisibility(View.VISIBLE);
        }
    }

    private void manageChatGpt() {
        var profiles = lookup.chatGpt.profiles();
        if (profiles.isEmpty()) {
            confirmChatGpt(null);
            return;
        }
        var labels = new java.util.ArrayList<String>();
        var actions = new java.util.ArrayList<Runnable>();
        int index = 1;
        for (var profile : profiles) {
            labels.add(index++ + ". " + profile.label() + (profile.enabled() ? "" : " · Kết nối lại"));
            actions.add(() -> {
                if (profile.enabled()) lookup.useAccount(profile);
                else confirmChatGpt(profile);
            });
        }
        labels.add("Thêm tài khoản ChatGPT");
        actions.add(() -> confirmChatGpt(null));
        if (lookup.chatGpt.active() != null && lookup.chatGpt.active().enabled()) {
            labels.add("Ngắt phiên ChatGPT đang chọn");
            actions.add(lookup::disconnectChatGpt);
        }
        new AlertDialog.Builder(this).setTitle("Quản lý ChatGPT")
                .setItems(labels.toArray(new String[0]), (dialog, which) -> actions.get(which).run())
                .setNegativeButton("Đóng", null).show();
    }

    private void confirmChatGpt(ChatGptAccess.Profile profile) {
        new AlertDialog.Builder(this)
                .setTitle("Kết nối ChatGPT")
                .setMessage("Đăng nhập ở trang chính thức của OpenAI và cho phép SnapAnswer dùng gói ChatGPT. Tính năng tra tự động cần tài khoản đủ điều kiện và sẽ gửi chữ nhận dạng tới OpenAI, kể cả khi bạn tra bằng ô chụp nhanh.")
                .setPositiveButton(R.string.continue_chatgpt, (dialog, which) -> lookup.connectChatGpt(profile))
                .setNegativeButton("Hủy", null).show();
    }

    private void manageUsage() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com/settings/usage")));
        } catch (android.content.ActivityNotFoundException exception) {
            status.setText(R.string.open_usage_in_browser);
            status.setVisibility(View.VISIBLE);
        }
    }

    private void editKey() {
        EditText field = new EditText(this);
        field.setSingleLine(true);
        field.setHint("Nhập khóa API Groq");
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(22), dp(8), dp(22), dp(4));
        form.addView(label("Khi dùng nút chụp nhanh, SnapAnswer sẽ gửi chữ trích từ màn hình tới Groq. Khi chọn ảnh, bạn có thể sửa chữ trước khi nhấn Tra đáp án.", 14, MUTED, false));
        add(form, field, 8);
        AlertDialog.Builder builder = new AlertDialog.Builder(this).setTitle("Khóa Groq")
                .setView(form).setNegativeButton("Hủy", null).setPositiveButton("Lưu và cho phép", null);
        if (lookup.groqKey.exists()) {
            builder.setNeutralButton("Xóa khóa", (dialog, which) -> {
                lookup.groqKey.remove();
                render();
            });
        }
        AlertDialog dialog = builder.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String token = field.getText().toString().trim();
            if (!token.matches("[A-Za-z0-9_\\-]{12,256}")) {
                field.setError("Hãy dán khóa hợp lệ từ Groq Console.");
                return;
            }
            try {
                lookup.groqKey.save(token);
                lookup.chatGpt.preferChatGpt(false);
                dialog.dismiss();
                render();
            } catch (Exception exception) {
                field.setError("Không lưu được khóa trong kho bảo mật của thiết bị.");
            }
        });
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(15), dp(16), dp(16));
        card.setBackground(background(Color.WHITE, 18));
        return card;
    }

    private Button button(String text, boolean primary, Runnable handler) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setMinHeight(dp(48));
        button.setTextSize(15);
        int fill = primary ? ACCENT : 0xFFE9EDFB;
        int color = primary ? Color.WHITE : INK;
        button.setTextColor(new android.content.res.ColorStateList(new int[][]{
                new int[]{-android.R.attr.state_enabled}, new int[]{}
        }, new int[]{MUTED, color}));
        GradientDrawable shape = background(fill, 14);
        button.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x22777BAA), shape, null));
        button.setBackgroundTintList(new android.content.res.ColorStateList(new int[][]{
                new int[]{-android.R.attr.state_enabled}, new int[]{}
        }, new int[]{0xFFE0E4EF, fill}));
        button.setPadding(dp(12), dp(8), dp(12), dp(8));
        button.setOnClickListener(view -> handler.run());
        return button;
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private void add(LinearLayout parent, View view, int marginTop) {
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(-1, -2);
        layout.topMargin = dp(marginTop);
        parent.addView(view, layout);
    }

    private int dp(int size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }
}
