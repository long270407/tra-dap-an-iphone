package com.long270407.snapanswer;

import android.app.Activity;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import java.nio.ByteBuffer;

public final class ScreenCaptureService extends Service {
    static final String CONSENT_DATA = "com.long270407.snapanswer.CONSENT_DATA";
    private static final int MAX_EDGE = 2_560;
    private static final String FAILED = "Không chụp được màn hình. Hãy chụp bằng phím máy rồi chia sẻ vào SnapAnswer.";

    private final Handler main = new Handler(Looper.getMainLooper());
    private final MediaProjection.Callback projectionCallback = new MediaProjection.Callback() {
        @Override public void onStop() { complete(null); }
    };
    private MediaProjection projection;
    private VirtualDisplay display;
    private ImageReader reader;
    private boolean capturing;

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (capturing) return START_NOT_STICKY;
        Intent consent = intent == null ? null : Build.VERSION.SDK_INT >= 33
                ? intent.getParcelableExtra(CONSENT_DATA, Intent.class) : intent.getParcelableExtra(CONSENT_DATA);
        if (consent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }
        capturing = true;
        try {
            var notification = ResultNotifications.capture(this);
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(ResultNotifications.CAPTURE_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
            } else {
                startForeground(ResultNotifications.CAPTURE_ID, notification);
            }
            // Để hộp thoại cấp quyền và Cài đặt nhanh thu lại trước khi nhận khung hình.
            main.postDelayed(() -> begin(consent), 300);
            main.postDelayed(() -> complete(null), 5_000);
        } catch (RuntimeException exception) {
            complete(null);
        }
        return START_NOT_STICKY;
    }

    @SuppressWarnings("deprecation")
    private void begin(Intent consent) {
        if (!capturing) return;
        try {
            Display screen = getSystemService(DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY);
            if (screen == null) {
                complete(null);
                return;
            }
            int width;
            int height;
            if (Build.VERSION.SDK_INT >= 30) {
                WindowManager windows = createDisplayContext(screen)
                        .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION, null)
                        .getSystemService(WindowManager.class);
                Rect bounds = windows.getMaximumWindowMetrics().getBounds();
                width = bounds.width();
                height = bounds.height();
            } else {
                DisplayMetrics metrics = new DisplayMetrics();
                screen.getRealMetrics(metrics);
                width = metrics.widthPixels;
                height = metrics.heightPixels;
            }
            int largest = Math.max(width, height);
            if (largest > MAX_EDGE) {
                width = Math.max(1, width * MAX_EDGE / largest);
                height = Math.max(1, height * MAX_EDGE / largest);
            }

            projection = getSystemService(MediaProjectionManager.class).getMediaProjection(Activity.RESULT_OK, consent);
            if (projection == null) {
                complete(null);
                return;
            }
            projection.registerCallback(projectionCallback, main);
            reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
            reader.setOnImageAvailableListener(this::onImage, main);
            display = projection.createVirtualDisplay("SnapAnswer", width, height,
                    getResources().getDisplayMetrics().densityDpi, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    reader.getSurface(), null, main);
            if (display == null) complete(null);
        } catch (RuntimeException exception) {
            complete(null);
        }
    }

    private void onImage(ImageReader source) {
        if (!capturing) return;
        Bitmap bitmap;
        try (Image frame = source.acquireLatestImage()) {
            if (frame == null) return;
            Image.Plane plane = frame.getPlanes()[0];
            int width = frame.getWidth();
            int height = frame.getHeight();
            int rowBytes = width * plane.getPixelStride();
            ByteBuffer pixels = plane.getBuffer();
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            try {
                if (plane.getRowStride() != rowBytes) {
                    // Một số vùng đệm không chứa phần đệm sau hàng cuối cùng.
                    ByteBuffer packed = ByteBuffer.allocateDirect(rowBytes * height);
                    for (int row = 0; row < height; row++) {
                        int position = row * plane.getRowStride();
                        pixels.limit(position + rowBytes).position(position);
                        packed.put(pixels);
                    }
                    packed.flip();
                    pixels = packed;
                }
                bitmap.copyPixelsFromBuffer(pixels);
            } catch (RuntimeException exception) {
                bitmap.recycle();
                throw exception;
            }
        } catch (RuntimeException exception) {
            complete(null);
            return;
        }
        complete(bitmap);
    }

    private void complete(Bitmap bitmap) {
        if (!capturing) return;
        capturing = false;
        closeCapture();
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
        if (bitmap == null) Lookup.get(this).captureFailed(FAILED);
        else Lookup.get(this).receiveCapture(bitmap);
    }

    private void closeCapture() {
        main.removeCallbacksAndMessages(null);
        if (display != null) display.release();
        display = null;
        if (reader != null) reader.close();
        reader = null;
        if (projection != null) {
            projection.unregisterCallback(projectionCallback);
            projection.stop();
            projection = null;
        }
    }

    @Override public void onDestroy() {
        capturing = false;
        closeCapture();
        super.onDestroy();
    }
}
