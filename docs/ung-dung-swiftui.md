# Ứng dụng SwiftUI xử lý trên iPhone

Ứng dụng SwiftUI đọc câu hỏi từ ảnh chụp màn hình và hiển thị đáp án gợi ý kèm giải thích ngắn bằng tiếng Việt. Bạn có thể chọn ảnh trong ứng dụng hoặc dùng Phím tắt ngay khi đang xem câu hỏi.

[Về hướng dẫn SnapAnswer AI V1 dùng Phím tắt và ChatGPT](../README.md)

## Yêu cầu

- Máy Mac có Xcode 26.1 trở lên để biên dịch và ký ứng dụng.
- iPhone chạy iOS 26.1 trở lên. Để tạo đáp án, iPhone cần hỗ trợ Apple Intelligence, đã bật tính năng này và tải xong mô hình. Ví dụ về thiết bị tương thích là iPhone 15 Pro và iPhone 15 Pro Max. [Danh sách thiết bị và cách bật Apple Intelligence](https://support.apple.com/vi-vn/121115)
- Tài khoản Apple để dùng tính năng ký tự động của Xcode khi chạy trên iPhone thật.

## Tải và cài trên iPhone

```sh
git clone https://github.com/long270407/tra-dap-an-iphone.git
cd tra-dap-an-iphone
open TraDapAn.xcodeproj
```

1. Kết nối iPhone với máy Mac. Nếu iPhone yêu cầu, hãy tin cậy máy Mac và bật **Chế độ nhà phát triển**.
2. Trong Xcode, mở target `TraDapAn`, vào **Signing & Capabilities** và chọn **Team** của bạn. Nếu Xcode báo Bundle Identifier đã được sử dụng, đổi `com.long270407.tradapan` thành một định danh riêng.
3. Chọn iPhone làm thiết bị chạy, nhấn **Run** (`⌘R`) và mở ứng dụng một lần.
4. Trong ứng dụng, chọn ảnh chụp màn hình có một câu hỏi. Bạn cũng có thể nhập câu hỏi hoặc sửa chữ nhận dạng rồi nhấn **Tra đáp án**.

## Thiết lập Phím tắt

Trong ứng dụng **Phím tắt**, tạo phím tắt tên **Tra đáp án nhanh** và thêm ba tác vụ theo thứ tự sau. Tên tác vụ có thể khác đôi chút tùy ngôn ngữ iPhone.

| Tác vụ | Đầu vào |
| --- | --- |
| **Chụp ảnh màn hình** (*Take Screenshot*) | Màn hình hiện tại. |
| **Tra đáp án từ ảnh** của ứng dụng **Tra đáp án** | Biến đầu ra của **Chụp ảnh màn hình**. |
| **Hiển thị kết quả** (*Show Result*) | Văn bản đầu ra của **Tra đáp án từ ảnh**. |

Nếu Phím tắt chưa tự nối các tác vụ, chạm vào trường đầu vào của tác vụ thứ hai hoặc thứ ba và chọn biến của tác vụ liền trước. Nếu chưa tìm thấy tác vụ **Tra đáp án từ ảnh**, hãy kiểm tra ứng dụng đã được cài và mở trên iPhone, sau đó mở lại Phím tắt.

- **Nút Tác vụ** trên iPhone có nút này. Mở **Cài đặt → Nút Tác vụ → Phím tắt**, chọn **Tra đáp án nhanh**. Khi câu hỏi đang hiện, nhấn giữ nút để chạy. [Hướng dẫn Nút Tác vụ của Apple](https://support.apple.com/guide/shortcuts/run-shortcuts-with-the-action-button-apdfea15680b/ios)
- **Chạm vào mặt sau** trên iPhone hỗ trợ. Mở **Cài đặt → Trợ năng → Cảm ứng → Chạm vào mặt sau**, chọn chạm hai hoặc ba lần và gán **Tra đáp án nhanh**. [Hướng dẫn Chạm vào mặt sau của Apple](https://support.apple.com/en-euro/guide/shortcuts/apd897693606/ios)

Khi câu hỏi đang hiện trên màn hình, chạy phím tắt, đọc gợi ý trong hộp kết quả rồi tự chọn đáp án trên màn hình câu hỏi.

## Dữ liệu và phạm vi bản đầu

Ứng dụng dùng Vision để nhận dạng chữ và Foundation Models để tạo gợi ý trên thiết bị. Mã ứng dụng không gửi ảnh hoặc câu hỏi đến máy chủ và không cần tài khoản AI hay khóa API. Mô hình có thể trả lời sai, nhất là khi ảnh chứa công thức phức tạp, hình vẽ hoặc nhiều câu hỏi. Hãy cắt ảnh sát một câu và đối chiếu chữ nhận dạng nếu cần.

## Kiểm tra sau khi cài

1. Nhập `2 + 3 bằng bao nhiêu? A. 4, B. 5, C. 6, D. 7`. Kết quả mong đợi là gợi ý **B. 5**.
2. Hiện câu hỏi đó trong Ghi chú rồi chạy phím tắt. Kiểm tra hộp kết quả xuất hiện và đối chiếu với kết quả trong ứng dụng.
3. Chọn ảnh không có chữ. Ứng dụng cần hiển thị thông báo và cho phép chọn ảnh khác.
4. Chạy trên thiết bị chưa bật Apple Intelligence. Ứng dụng cần giải thích cách bật tính năng và giữ lại chữ đã nhận dạng nếu đọc ảnh thành công.

Giấy phép [MIT](../LICENSE).
