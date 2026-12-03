# SnapAnswer cho Android

SnapAnswer đọc câu hỏi từ ảnh chụp màn hình bằng ML Kit trên điện thoại. Bạn có thể sửa chữ trước khi tra, hoặc dùng ô SnapAnswer trong **Cài đặt nhanh** để chụp màn hình đang xem và nhận kết quả qua thông báo.

## Cài và sử dụng

1. Mở [bản phát hành Android](https://github.com/long270407/tra-dap-an-iphone/releases/tag/android-v0.2.0) trên điện thoại và tải `SnapAnswer-Android-0.2.0.apk`. Ứng dụng yêu cầu **Android 8.0 trở lên**.
2. Mở tệp APK để cài. Nếu Android yêu cầu, cho phép cài ứng dụng từ trình duyệt hoặc ứng dụng Tệp đang mở APK.
3. Chụp ảnh màn hình bằng nút của điện thoại, bấm **Chia sẻ → SnapAnswer**. Bạn cũng có thể mở SnapAnswer và bấm **Chọn ảnh màn hình**.
4. Để tra trực tiếp bằng gói ChatGPT, bấm **Tiếp tục bằng ChatGPT**, đăng nhập bằng tài khoản hiện có trong trình duyệt và cấp quyền sử dụng gói. Sau khi trở về SnapAnswer, nhấn **Tra bằng ChatGPT** để gửi câu hỏi đã đọc. Bạn không cần tạo hay nhập khóa API.
5. Bạn vẫn có thể dùng Groq với [khóa API riêng](https://console.groq.com/keys), hoặc dùng **Sao chép và mở ChatGPT** để tự gửi trong ứng dụng ChatGPT.

Tra trực tiếp bằng ChatGPT phụ thuộc vào việc tài khoản, gói và khu vực được OpenAI cấp quyền sử dụng gói trong ứng dụng mã nguồn mở. Bạn có thể xem hạn mức tại **Quản lý lượt ChatGPT** và ngắt kết nối từ **Quản lý tài khoản ChatGPT**. Nếu không cấp quyền hoặc tài khoản chưa đủ điều kiện, SnapAnswer sẽ báo trạng thái. [Điều kiện sử dụng gói ChatGPT trong ứng dụng khác](https://help.openai.com/en/articles/20001542-using-your-chatgpt-plan-in-other-apps-and-sites) · [Tài liệu tích hợp mã nguồn mở](https://developers.openai.com/siwc/token-sharing-open-source)

## Chụp từ Cài đặt nhanh

1. Trong SnapAnswer, mở **Thiết lập nút chụp nhanh** và cho phép thông báo nếu muốn thấy kết quả khi đang ở ứng dụng khác.
2. Vuốt xuống để mở Cài đặt nhanh, chọn nút chỉnh sửa rồi kéo ô **SnapAnswer** vào khu vực đang dùng.
3. Mở đề, chạm ô **SnapAnswer** và xác nhận hộp thoại chụp màn hình của Android. Ô chụp nhanh dùng quyền cho từng phiên và dừng sau một khung hình. [Quyền chụp màn hình trên Android](https://developer.android.com/media/grow/media-projection)
4. Nếu đã kết nối ChatGPT với quyền dùng gói hoặc đã chọn Groq, kết quả xuất hiện trong thông báo. Nếu chưa chọn được dịch vụ, chạm thông báo để mở văn bản đã nhận dạng. Khi tắt thông báo, bạn có thể mở SnapAnswer để xem trạng thái.

Ảnh được đọc trên thiết bị. Khi bạn tra tự động, chỉ phần chữ đã nhận dạng được gửi tới dịch vụ đang chọn. Khóa Groq và phiên OAuth ChatGPT được mã hóa bằng Android Keystore. Tác vụ có thể đọc chữ ngoài phần câu hỏi nếu nội dung đó cũng hiện trong ảnh. Với ứng dụng chặn chụp màn hình hoặc máy không chụp được qua Cài đặt nhanh, hãy dùng ảnh bạn có quyền chia sẻ.

## Biên dịch và kiểm tra

Mở thư mục `android` trong Android Studio với JDK 17, Gradle 8.13 và Android SDK Platform 36. Để dựng bằng dòng lệnh khi các công cụ đã có:

```sh
cd android
gradle :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease
```

GitHub Actions kiểm tra giao thức OAuth và luồng phản hồi, chạy lint rồi tạo APK chưa ký. APK trong bản phát hành được ký riêng trước khi chia sẻ. Khi thử trên thiết bị, dùng [các câu hỏi mẫu](../shortcuts/cau-hoi-thu.md) để kiểm tra việc cấp quyền dùng gói ChatGPT, nhận đáp án qua thông báo và trường hợp từ chối quyền chụp.
