package com.long270407.snapanswer;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionConfig;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;

public final class CaptureActivity extends Activity {
    private static final int CONSENT = 21;

    @Override protected void onCreate(Bundle savedState) {
        super.onCreate(savedState);
        if (savedState != null) return;
        MediaProjectionManager manager = getSystemService(MediaProjectionManager.class);
        try {
            Intent consent = Build.VERSION.SDK_INT >= 34
                    ? manager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
                    : manager.createScreenCaptureIntent();
            startActivityForResult(consent, CONSENT);
        } catch (RuntimeException exception) {
            Lookup.get(this).captureFailed("Không mở được hộp thoại chụp màn hình. Hãy chụp bằng phím máy rồi chia sẻ vào SnapAnswer.");
            finish();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != CONSENT) return;
        if (resultCode == RESULT_OK && data != null) {
            try {
                startForegroundService(new Intent(this, ScreenCaptureService.class)
                        .putExtra(ScreenCaptureService.CONSENT_DATA, data));
            } catch (RuntimeException exception) {
                Lookup.get(this).captureFailed("Android chưa cho phép chụp từ nút nhanh. Hãy chia sẻ ảnh chụp vào SnapAnswer.");
            }
        }
        finish();
    }
}
