# Kiểm thử SnapAnswer 0.3.1 trên Android 15

Ngày 12/12/2026, thử [APK phát hành](https://github.com/long270407/tra-dap-an-iphone/releases/tag/android-v0.3.1) trên giả lập Android 15 (API 35, x86_64, 720 × 1520). Mã nguồn tại thời điểm kiểm tra là `2ece20b`.

## Kiểm tra bản dựng

- SHA-256 của APK trùng với tệp phát hành trên GitHub (`47dbb055878f1156a92551f4066646a223ad80d428bcb40371dec0437ea1eab4`).
- `apksigner verify --verbose` xác minh được chữ ký v2 và v3.
- [GitHub Actions](https://github.com/long270407/tra-dap-an-iphone/actions/runs/47343506718) đã chạy thành công kiểm thử, lint và biên dịch bản release.
- Chạy lại `ChatGptProtocolTest` bằng JUnit 4.13.2 trên máy tính, cả 4 bài đều đạt. Các bài này dùng dữ liệu mô phỏng để kiểm tra danh tính và cách đọc luồng trả lời.
- Cài đặt APK thành công. Lần mở đầu tiên mất 1,244 giây theo `am start -W`.

Chưa kiểm tra trên điện thoại thật, đăng nhập ChatGPT, quyền dùng gói hoặc nhận đáp án từ dịch vụ thực tế.

## Nhận dạng tiếng Việt từ ảnh

1. Tải [ảnh câu hỏi mẫu](qa-input.png) vào thư mục Download của thiết bị.
2. Mở SnapAnswer, nhấn **Chọn ảnh màn hình** và chọn ảnh vừa tải.
3. Đối chiếu ô **Câu hỏi** với ảnh gốc. Chọn lại cùng ảnh để kiểm tra khả năng lặp lại.

Cả hai lần ứng dụng đều đọc được câu hỏi và đủ bốn lựa chọn. [Kết quả trên màn hình](qa-ocr.png) có ba lỗi dấu.

| Ảnh gốc | Chữ nhận dạng |
| --- | --- |
| gì? | gi? |
| Huế | Huể |
| Đà Nẵng | Đà Nắng |

Lỗi còn tồn tại ở bản 0.3.1. Khi chọn ảnh, người dùng có thể sửa lại chữ trước khi gửi.

## Chụp nhanh từ ứng dụng khác

Trên giả lập chưa đăng nhập ChatGPT, chọn **Thiết lập nút chụp nhanh** và cấp quyền thông báo. Thêm ô SnapAnswer vào Cài đặt nhanh (trong lần thử này dùng ADB để thêm ô).

| Thao tác | Kết quả quan sát |
| --- | --- |
| Mở Cài đặt Android, chạm ô SnapAnswer và hủy yêu cầu chụp | Quay về Cài đặt. Không còn phiên chia sẻ màn hình. |
| Chạm lại ô SnapAnswer, chọn toàn màn hình và bắt đầu | SnapAnswer nhận dạng được các mục trong Cài đặt và hiển thị [thông báo yêu cầu kết nối ChatGPT](qa-tile.png). |
| Kiểm tra sau khi chụp bằng `adb shell dumpsys media_projection` | Kết quả `null`, phiên chia sẻ đã dừng. |

Không thấy lỗi ứng dụng bị văng trong nhật ký `adb logcat -b crash` ở lần thử này.
