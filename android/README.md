# SnapAnswer cho Android

SnapAnswer tra nhanh câu hỏi trắc nghiệm từ màn hình bằng ChatGPT. Ứng dụng nhận dạng chữ ngay trên điện thoại, gửi phần chữ đến OpenAI và hiện đáp án ngắn, ví dụ **1. B**.

**[Tải SnapAnswer Android 0.3.1 đã ký](https://github.com/long270407/tra-dap-an-iphone/releases/download/android-v0.3.1/SnapAnswer-Android-0.3.1.apk)**

## Cài và bật nút chụp nhanh

1. Trên máy chạy **Android 8.0 trở lên**, mở APK để cài hoặc cập nhật. Nếu Android yêu cầu, cho phép cài từ trình duyệt hoặc ứng dụng Tệp đang mở APK.
2. Trong SnapAnswer, chọn **Tiếp tục bằng ChatGPT**, đăng nhập bằng tài khoản hiện có và cấp quyền dùng gói ChatGPT. Nếu đã kết nối và phiên vẫn còn hiệu lực, bạn có thể dùng tiếp. Tính năng cần Internet và không cần nhập khóa API.
3. Chọn **Thiết lập nút chụp nhanh** và bật thông báo. Vuốt xuống, mở trình chỉnh sửa **Cài đặt nhanh** và thêm ô **SnapAnswer**.
4. Khi đang xem đề, chạm ô **SnapAnswer** và xác nhận quyền chụp màn hình. SnapAnswer chụp một khung hình rồi dừng. Đáp án hiện trong thông báo và trong ứng dụng. [Quyền chụp màn hình trên Android](https://developer.android.com/media/grow/media-projection)

Bạn cũng có thể chọn một ảnh có sẵn hoặc chia sẻ ảnh vào SnapAnswer, sửa chữ nhận dạng nếu cần rồi chọn **Tra bằng ChatGPT**.

Chỉ chữ nhận dạng được gửi đến OpenAI. Nếu OpenAI chưa cấp quyền dùng gói cho phiên đăng nhập, SnapAnswer sẽ báo trạng thái. Nếu ứng dụng báo lỗi phiên, vào **Quản lý tài khoản ChatGPT → Kết nối lại tài khoản đang chọn**. Để xem hạn mức, chọn **Quản lý lượt ChatGPT**. [Điều kiện sử dụng gói ChatGPT](https://help.openai.com/en/articles/20001542-using-your-chatgpt-plan-in-other-apps-and-sites)

## Biên dịch và kiểm tra

Mở thư mục `android` trong Android Studio với JDK 17, Gradle 8.13 và Android SDK Platform 36. Để dựng bằng dòng lệnh khi đã có các công cụ:

```sh
cd android
gradle :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease
```

GitHub Actions kiểm tra giao thức ChatGPT, chạy lint và tạo APK chưa ký. Bản phát hành được ký riêng trước khi chia sẻ. Dùng [các câu hỏi mẫu](../shortcuts/cau-hoi-thu.md) để thử trên điện thoại.
