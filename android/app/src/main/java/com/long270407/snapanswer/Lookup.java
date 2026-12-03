package com.long270407.snapanswer;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class Lookup {
    record State(String text, String answer, String status, boolean busy) {}

    @SuppressLint("StaticFieldLeak") // Chỉ giữ context của ứng dụng, có cùng vòng đời với tiến trình.
    private static Lookup instance;

    static Lookup get(Context context) {
        if (instance == null) instance = new Lookup(context.getApplicationContext());
        return instance;
    }

    private final Context context;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService work = Executors.newFixedThreadPool(2);
    private final TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
    private final List<Runnable> listeners = new ArrayList<>();
    final EncryptedValue groqKey;
    final ChatGptAccess chatGpt;
    private State state = new State("", "", "", false);
    private int generation;
    private boolean accountBusy;
    private boolean showPlanWelcome;
    private String accountStatus = "";

    private Lookup(Context context) {
        this.context = context;
        groqKey = new EncryptedValue(context, "groq", "snapanswer-groq");
        chatGpt = new ChatGptAccess(context);
    }

    State state() { return state; }

    void observe(Runnable listener) { listeners.add(listener); }

    void removeObserver(Runnable listener) { listeners.remove(listener); }

    private void set(State next) {
        state = next;
        notifyObservers();
    }

    private void notifyObservers() {
        for (Runnable listener : new ArrayList<>(listeners)) listener.run();
    }

    boolean accountBusy() { return accountBusy; }

    String accountStatus() { return accountStatus; }

    boolean takePlanWelcome() {
        boolean result = showPlanWelcome;
        showPlanWelcome = false;
        return result;
    }

    boolean canLookup() {
        if (!chatGpt.preferred()) return groqKey.exists();
        var profile = chatGpt.active();
        return profile != null && profile.enabled();
    }

    void connectChatGpt(ChatGptAccess.Profile selected) {
        if (accountBusy) return;
        accountBusy = true;
        accountStatus = "Đang chờ bạn xác nhận trong trình duyệt…";
        notifyObservers();
        work.execute(() -> {
            try (var oauth = new ChatGptOAuth(chatGpt.hostId(), selected == null ? "" : selected.client(),
                    selected == null ? "" : selected.subject(), selected != null && !selected.enabled())) {
                main.post(() -> {
                    try {
                        context.startActivity(new Intent(Intent.ACTION_VIEW, oauth.authorizationUrl())
                                .addCategory(Intent.CATEGORY_BROWSABLE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    } catch (RuntimeException exception) {
                        oauth.close();
                    }
                });
                boolean firstUse = chatGpt.register(oauth.await());
                var profile = chatGpt.active();
                main.post(() -> {
                    showPlanWelcome = firstUse;
                    accountFinished(profile.enabled() ? "Đã kết nối ChatGPT." : "Đã đăng nhập. Cần cấp quyền dùng gói ChatGPT để tra tự động.");
                });
            } catch (Exception exception) {
                main.post(() -> accountFinished(errorMessage(exception, "Chưa kết nối được ChatGPT. Hãy thử lại.")));
            }
        });
    }

    void useAccount(ChatGptAccess.Profile selected) {
        if (!selected.enabled()) {
            connectChatGpt(selected);
            return;
        }
        updateAccount(() -> {
            chatGpt.activate(selected);
            return "Đã chọn tài khoản ChatGPT.";
        });
    }

    void disconnectChatGpt() {
        updateAccount(() -> chatGpt.signOut() ? "Đã ngắt phiên ChatGPT trên SnapAnswer."
                : "Đã xóa phiên trên SnapAnswer. Hãy kiểm tra Kết nối đăng nhập trong cài đặt ChatGPT để thu hồi quyền từ xa.");
    }

    private interface AccountAction { String run() throws Exception; }

    private void updateAccount(AccountAction action) {
        if (accountBusy) return;
        accountBusy = true;
        accountStatus = "Đang cập nhật tài khoản ChatGPT…";
        notifyObservers();
        work.execute(() -> {
            try {
                String message = action.run();
                main.post(() -> accountFinished(message));
            } catch (Exception exception) {
                main.post(() -> accountFinished(errorMessage(exception, "Chưa cập nhật được tài khoản ChatGPT.")));
            }
        });
    }

    private void accountFinished(String message) {
        accountBusy = false;
        accountStatus = message;
        notifyObservers();
    }

    void edit(String text) {
        generation++;
        set(new State(text, "", "", false));
    }

    void receive(Uri uri) {
        int id = ++generation;
        set(new State("", "", "Đang đọc ảnh…", true));
        work.execute(() -> {
            try {
                Bitmap bitmap = ImageIO.read(context, uri);
                main.post(() -> recognize(id, bitmap, false));
            } catch (Exception exception) {
                main.post(() -> finish(id, "", "", "Không đọc được ảnh này. Hãy chọn ảnh khác.", false));
            }
        });
    }

    void receiveCapture(Bitmap bitmap) {
        int id = ++generation;
        set(new State("", "", "Đang đọc ảnh màn hình…", true));
        recognize(id, bitmap, true);
    }

    void captureFailed(String message) {
        finish(++generation, state.text(), "", message, true);
    }

    private void recognize(int id, Bitmap bitmap, boolean fromTile) {
        if (id != generation) {
            bitmap.recycle();
            return;
        }
        recognizer.process(InputImage.fromBitmap(bitmap, 0)).addOnCompleteListener(task -> {
            bitmap.recycle();
            if (id != generation) return;
            String text = task.isSuccessful() ? task.getResult().getText().trim() : "";
            if (text.isEmpty()) {
                finish(id, "", "", "Chưa đọc được chữ. Hãy mở câu hỏi rõ hơn rồi thử lại.", fromTile);
            } else if (fromTile && canLookup()) {
                startLookup(id, text, true);
            } else {
                finish(id, text, "", "Đã đọc chữ. Bạn có thể sửa trước khi gửi.", fromTile);
            }
        });
    }

    void lookup() {
        String text = state.text().trim();
        if (!text.isEmpty()) startLookup(++generation, text, false);
    }

    private void startLookup(int id, String text, boolean fromTile) {
        boolean useChatGpt = chatGpt.preferred();
        var profile = chatGpt.active();
        String selectedClient = profile == null ? "" : profile.client();
        set(new State(text, "", useChatGpt ? "Đang hỏi ChatGPT…" : "Đang hỏi Groq…", true));
        work.execute(() -> {
            try {
                String result = useChatGpt ? chatGpt.lookup(text, selectedClient) : lookupGroq(text);
                main.post(() -> finish(id, text, result, "", fromTile));
            } catch (Exception exception) {
                String message = errorMessage(exception, "Chưa nhận được đáp án. Hãy kiểm tra kết nối và thử lại.");
                main.post(() -> finish(id, text, "", message, fromTile));
            }
        });
    }

    private String lookupGroq(String text) throws Exception {
        String key;
        try {
            key = groqKey.load();
        } catch (Exception exception) {
            throw new AnswerClient.RequestError("Không mở được khóa đã lưu. Hãy nhập lại khóa Groq.");
        }
        return AnswerClient.lookup(key, text);
    }

    private static String errorMessage(Exception exception, String fallback) {
        if (exception instanceof AnswerClient.RequestError) return exception.getMessage();
        if (exception instanceof ChatGptApi.ResponseError error) return error.userMessage();
        return fallback;
    }

    private void finish(int id, String text, String answer, String status, boolean fromTile) {
        if (id != generation) return;
        set(new State(text, answer, status, false));
        if (fromTile) ResultNotifications.show(context, answer.isEmpty() ? status : answer);
    }
}
