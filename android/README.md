# SnapAnswer cho Android

SnapAnswer đọc câu hỏi từ ảnh chụp màn hình bằng ML Kit trên điện thoại. Bạn có thể sửa chữ trước khi tra, hoặc dùng ô SnapAnswer trong **Cài đặt nhanh** để chụp màn hình đang xem và nhận kết quả qua thông báo.

## Cài và sử dụng

1. Mở [bản phát hành Android](https://github.com/long270407/tra-dap-an-iphone/releases/tag/android-v0.1.0) trên điện thoại và tải `SnapAnswer-Android-0.1.0.apk`. Bản đầu yêu cầu **Android 8.0 trở lên**.
2. Mở tệp APK để cài. Nếu Android yêu cầu, cho phép cài ứng dụng từ trình duyệt hoặc ứng dụng Tệp đang mở APK.
3. Chụp ảnh màn hình bằng nút của điện thoại, bấm **Chia sẻ → SnapAnswer**. Bạn cũng có thể mở SnapAnswer và bấm **Chọn ảnh màn hình**.
4. Với **Groq**, bấm **Thiết lập Groq** và nhập [khóa API của bạn](https://console.groq.com/keys). Sau khi kiểm tra chữ đã đọc, nhấn **Tra đáp án** để nhận gợi ý trong SnapAnswer.
5. Để dùng tài khoản **ChatGPT** hiện có mà không cần khóa API, nhấn **Sao chép và mở ChatGPT**. Dán câu hỏi vào cuộc trò chuyện và nhấn gửi. Kết quả hiện trong ChatGPT.

## Chụp từ Cài đặt nhanh

1. Trong SnapAnswer, mở **Thiết lập nút chụp nhanh** và cho phép thông báo nếu muốn thấy kết quả khi đang ở ứng dụng khác.
2. Vuốt xuống để mở Cài đặt nhanh, chọn nút chỉnh sửa rồi kéo ô **SnapAnswer** vào khu vực đang dùng.
3. Mở đề, chạm ô **SnapAnswer** và xác nhận hộp thoại chụp màn hình của Android. Ô chụp nhanh dùng quyền cho từng phiên và dừng sau một khung hình. [Quyền chụp màn hình trên Android](https://developer.android.com/media/grow/media-projection)
4. Nếu đã lưu khóa Groq, kết quả sẽ được đưa vào thông báo. Nếu chưa lưu khóa, chạm thông báo để mở văn bản đã nhận dạng rồi dùng ChatGPT. Khi tắt thông báo, bạn có thể mở SnapAnswer để xem trạng thái.

Ảnh được đọc trên thiết bị. Khi bạn tra tự động, chỉ phần chữ đã nhận dạng được gửi tới Groq. Khóa Groq được mã hóa bằng Android Keystore. Phím tắt có thể đọc chữ ngoài phần câu hỏi nếu nội dung đó cũng hiện trong ảnh. Với ứng dụng chặn chụp màn hình hoặc máy không chụp được qua Cài đặt nhanh, hãy dùng ảnh bạn có quyền chia sẻ.

## Biên dịch và kiểm tra

Mở thư mục `android` trong Android Studio với JDK 17, Gradle 8.13 và Android SDK Platform 36. Để dựng bằng dòng lệnh khi các công cụ đã có:

```sh
cd android
gradle :app:lintRelease :app:assembleRelease
```

GitHub Actions kiểm tra bản dựng và tạo APK chưa ký. APK trong bản phát hành được ký riêng trước khi chia sẻ. Khi thử trên thiết bị, dùng [các câu hỏi mẫu](../shortcuts/cau-hoi-thu.md) để kiểm tra việc đọc ảnh, sửa chữ, tra Groq và mở ChatGPT. Với ô Cài đặt nhanh, thử thêm trường hợp từ chối quyền chụp và trường hợp chưa cấp quyền thông báo.
