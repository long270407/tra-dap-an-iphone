package com.long270407.snapanswer;

import android.annotation.SuppressLint;
import android.content.Context;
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
    final GroqKey groqKey;
    private State state = new State("", "", "", false);
    private int generation;

    private Lookup(Context context) {
        this.context = context;
        groqKey = new GroqKey(context);
    }

    State state() { return state; }

    void observe(Runnable listener) { listeners.add(listener); }

    void removeObserver(Runnable listener) { listeners.remove(listener); }

    private void set(State next) {
        state = next;
        for (Runnable listener : new ArrayList<>(listeners)) listener.run();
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
            } else if (fromTile && groqKey.exists()) {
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
        set(new State(text, "", "Đang hỏi Groq…", true));
        work.execute(() -> {
            try {
                String key;
                try {
                    key = groqKey.load();
                } catch (Exception exception) {
                    throw new AnswerClient.RequestError("Không mở được khóa đã lưu. Hãy nhập lại khóa Groq.");
                }
                String result = AnswerClient.lookup(key, text);
                main.post(() -> finish(id, text, result, "", fromTile));
            } catch (Exception exception) {
                String message = exception instanceof AnswerClient.RequestError ? exception.getMessage()
                        : "Chưa nhận được đáp án. Hãy kiểm tra kết nối và thử lại.";
                main.post(() -> finish(id, text, "", message, fromTile));
            }
        });
    }

    private void finish(int id, String text, String answer, String status, boolean fromTile) {
        if (id != generation) return;
        set(new State(text, answer, status, false));
        if (fromTile) ResultNotifications.show(context, answer.isEmpty() ? status : answer);
    }
}
