# Kiểm thử SnapAnswer 0.3.1 trên Android 15

Ngày 12/12/2026, thử [APK phát hành](https://github.com/long270407/tra-dap-an-iphone/releases/tag/android-v0.3.1) trên giả lập Android 15 (API 35, x86_64, 720 × 1520). Mã nguồn tại thời điểm kiểm tra là `2ece20b`.

## Kiểm tra bản dựng

- SHA-256 của APK trùng với tệp phát hành trên GitHub (`47dbb055878f1156a92551f4066646a223ad80d428bcb40371dec0437ea1eab4`).
- `apksigner verify --verbose` xác minh được chữ ký v2 và v3.
- [GitHub Actions](https://github.com/long270407/tra-dap-an-iphone/actions/runs/47343506718) đã chạy thành công kiểm thử, lint và biên dịch bản release.
- Chạy lại `ChatGptProtocolTest` bằng JUnit 4.13.2 trên máy tính, cả 4 bài đều đạt. Các bài này dùng dữ liệu mô phỏng để kiểm tra danh tính và cách đọc luồng trả lời.
- Cài đặt APK thành công. Lần mở đầu tiên mất 1,244 giây theo `am start -W`.

Chưa kiểm tra trên điện thoại thật, đăng nhập ChatGPT, quyền dùng gói hoặc nhận đáp án từ dịch vụ thực tế.
