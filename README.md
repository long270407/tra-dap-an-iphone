# SnapAnswer AI V1 trên iPhone

[Dùng điện thoại Android? Xem hướng dẫn SnapAnswer cho Android.](android/README.md)

Khi đang xem câu hỏi ôn tập, chạy **SnapAnswer AI** để iPhone chụp màn hình, trích xuất chữ, hỏi ChatGPT và hiện đáp án gợi ý bằng tiếng Việt. Bạn có thể thiết lập ngay trên iPhone mà không cần máy Mac, máy chủ, Apple Intelligence hay khóa API.

## SnapAnswer ChatGPT Gọn cho iPhone 14 trở xuống

[Tải SnapAnswer ChatGPT Gọn đã ký](https://github.com/long270407/tra-dap-an-iphone/releases/download/snapanswer-chatgpt-gon-v1.0.0/SnapAnswer-ChatGPT-Gon.shortcut) trên iPhone, mở tệp và chọn **Thêm phím tắt**. Dùng phiên đăng nhập ChatGPT hiện có rồi gán **SnapAnswer ChatGPT Gọn** vào [Chạm vào mặt sau](#gán-nút-để-chạy-từ-màn-hình-câu-hỏi).

Phím tắt đưa chữ nhận dạng trực tiếp vào **Hỏi ChatGPT** và chỉ yêu cầu số câu cùng chữ cái đáp án, ví dụ `1. B`. Cần Internet và ứng dụng ChatGPT có tác vụ **Hỏi ChatGPT**. Ứng dụng hiện yêu cầu iOS 18 trở lên. Thời gian chờ vẫn phụ thuộc vào kết nối và thời gian xử lý của ChatGPT. [Yêu cầu ứng dụng ChatGPT](https://apps.apple.com/vn/app/chatgpt/id6448311069)

## SnapAnswer Groq cho iPhone 14 trở xuống

1. [Tạo khóa API Groq](https://console.groq.com/keys) trên tài khoản của bạn.
2. Trên iPhone, [tải SnapAnswer Groq](https://github.com/long270407/tra-dap-an-iphone/releases/download/snapanswer-groq-v1.0.0/SnapAnswer-Groq.shortcut) và mở trong ứng dụng **Tệp**. Chọn **Thiết lập phím tắt** hoặc **Thêm phím tắt** rồi dán khóa khi được hỏi. Nếu không thấy câu hỏi thiết lập, mở trình sửa và thay `NHAP_KHOA_GROQ` ở tác vụ **Văn bản** bằng khóa của bạn.
3. Gán **SnapAnswer Groq** vào [Chạm vào mặt sau](#gán-nút-để-chạy-từ-màn-hình-câu-hỏi) rồi chạy với [câu hỏi thử](shortcuts/cau-hoi-thu.md). Lần đầu, iOS có thể hỏi quyền để Phím tắt kết nối `api.groq.com`.

Bản này cần Internet và iPhone hỗ trợ Văn bản trực tiếp, từ **iPhone XS/XR**. Dùng **iOS 17 trở lên** để nhận dạng chữ tiếng Việt. Phím tắt gửi chữ nhận dạng tới Groq và hiển thị mỗi đáp án trên một dòng. Khóa API được lưu trong bản Phím tắt bạn đã cấu hình, vì vậy hãy chia sẻ **liên kết tải ở trên** để người khác tự nhập khóa riêng. [Điều kiện dùng Văn bản trực tiếp](https://support.apple.com/en-in/HT212630) · [Hỗ trợ tiếng Việt trong iOS 17](https://www.apple.com/ios/ios-17/pdf/iOS_All_New_Features.pdf#page=15) · [Giới hạn Groq](https://console.groq.com/docs/rate-limits)

## Ưu tiên tốc độ với SnapAnswer Nhanh

[Tải SnapAnswer Nhanh](https://github.com/long270407/tra-dap-an-iphone/releases/download/snapanswer-nhanh-v1.0.0/SnapAnswer-Nhanh.shortcut), mở tệp trên iPhone và chọn **Thêm phím tắt**. Gán **SnapAnswer Nhanh** vào Nút Tác vụ hoặc Chạm vào mặt sau. Bản này xử lý chữ bằng mô hình Apple Intelligence ngay trên iPhone và chỉ hiện đáp án, mỗi câu một dòng.

Cần iOS 26.1 trở lên, iPhone hỗ trợ Apple Intelligence và mô hình đã tải xong. Trong trình sửa Phím tắt, tác vụ **Sử dụng mô hình** cần hiện **Trên thiết bị**. Bản **SnapAnswer AI** dùng ChatGPT bên dưới có thể cài song song để dùng trên máy chưa hỗ trợ hoặc để đọc giải thích. [Yêu cầu Apple Intelligence](https://support.apple.com/en-la/121115) · [Cách dùng mô hình trong Phím tắt](https://support.apple.com/en-gb/guide/iphone/iph78c41eaf8/ios)

## Cài bản đóng gói sẵn

1. Trên iPhone, [tải SnapAnswer-AI.shortcut](https://github.com/long270407/tra-dap-an-iphone/releases/download/snapanswer-v1.1.0/SnapAnswer-AI.shortcut).
2. Mở tệp vừa tải trong **Tệp** và chọn **Thêm phím tắt**. Nếu trình duyệt đã mở Phím tắt, bạn có thể chọn **Thêm phím tắt** ngay ở đó.
3. Mở ứng dụng ChatGPT và đăng nhập. Sau đó [gán nút chạy nhanh](#gán-nút-để-chạy-từ-màn-hình-câu-hỏi) và [chạy thử](#chạy-thử).

Bản 1.1 để đáp án và lý do ngắn trên cùng một dòng để giảm thời gian chờ phần trả lời. Có thể xem ghi chú và mã SHA-256 của tệp đã ký qua Shortcuty tại [trang phát hành](https://github.com/long270407/tra-dap-an-iphone/releases/tag/snapanswer-v1.1.0).

## Chuẩn bị

- iPhone có Internet và ứng dụng **Phím tắt** của Apple.
- Ứng dụng **ChatGPT** chính thức, đã mở và đăng nhập. Tìm **Ask ChatGPT** hoặc **Hỏi ChatGPT** trong Phím tắt để kiểm tra tác vụ có trên máy. [Tải ChatGPT từ App Store](https://apps.apple.com/app/chatgpt/id6448311069)

## Tạo phím tắt trong 5 bước

Mở **Phím tắt**, nhấn **+** rồi đặt tên là **SnapAnswer AI**. Thêm lần lượt các tác vụ sau. Có thể tìm bằng tên tiếng Anh trong ngoặc nếu tên tiếng Việt trên máy khác đôi chút.

| Bước | Tác vụ | Cách nối đầu vào |
| --- | --- | --- |
| 1 | **Chụp ảnh màn hình** (*Take Screenshot*) | Tự chụp màn hình tại thời điểm chạy. |
| 2 | **Trích xuất văn bản từ hình ảnh** (*Extract Text from Image*) | Chọn ảnh do **bước 1** trả về. |
| 3 | **Văn bản** (*Text*) | Dán [câu lệnh tiếng Việt](shortcuts/cau-lenh.txt). Sau dòng **Nội dung câu hỏi:**, xuống dòng và chèn kết quả của **bước 2** bằng **Chọn biến**. |
| 4 | **Hỏi ChatGPT** (*Ask ChatGPT*) | Chọn nội dung **Văn bản** của **bước 3**. |
| 5 | **Hiển thị kết quả** (*Show Result*) | Chọn câu trả lời do **bước 4** trả về. |

Ở bước 3, kết quả trích xuất phải xuất hiện dưới dạng **thẻ biến** trong ô văn bản. Chạm vào ô, đặt con trỏ sau câu lệnh, chọn **Chọn biến** rồi chạm vào thẻ bên dưới tác vụ trích xuất. Gõ tên biến bằng bàn phím sẽ chỉ gửi cái tên đó cho ChatGPT. [Cách chèn biến trong Phím tắt](https://support.apple.com/en-mide/guide/shortcuts/apdd02c2780c/10.0/ios/27)

Nếu bước 4 có các tùy chọn tương ứng, hãy bật **cuộc trò chuyện mới** để mỗi lần tra độc lập và thử tắt **hiển thị khi chạy** để giảm việc chuyển ứng dụng. Ở bước 5, bạn có thể dùng **Hiển thị cảnh báo** hoặc **Hiển thị thông báo** nếu muốn. Nhấn **Xong** để lưu.

## Gán nút để chạy từ màn hình câu hỏi

- **Nút Tác vụ.** Trên iPhone có nút này, vào **Cài đặt → Nút Tác vụ → Phím tắt**, chọn **SnapAnswer AI**. Khi đang xem câu hỏi, nhấn giữ nút. [Hướng dẫn của Apple](https://support.apple.com/guide/shortcuts/run-shortcuts-with-the-action-button-apdfea15680b/ios)
- **Chạm vào mặt sau.** Vào **Cài đặt → Trợ năng → Cảm ứng → Chạm vào mặt sau**. Chọn **Chạm hai lần** hoặc **Chạm ba lần** rồi chọn **SnapAnswer AI**. [Hướng dẫn của Apple](https://support.apple.com/guide/shortcuts/run-shortcuts-tapping-iphone-apd897693606/ios)
- **Trung tâm điều khiển.** Nếu có điều khiển **Phím tắt**, mở Trung tâm điều khiển, nhấn **+ → Thêm điều khiển → Phím tắt**, rồi gán **SnapAnswer AI**. Nếu kết quả cho thấy iPhone chụp Trung tâm điều khiển, hãy dùng Nút Tác vụ hoặc Chạm vào mặt sau khi đề đang mở. [Hướng dẫn của Apple](https://support.apple.com/en-ie/guide/shortcuts/apd06a9201d4/ios)

## Chạy thử

1. Chép [câu hỏi thử đầu tiên](shortcuts/cau-hoi-thu.md) vào **Ghi chú** và để toàn bộ câu hỏi cùng bốn phương án hiện trên màn hình.
2. Kích hoạt phím tắt bằng nút đã gán. Nếu iOS hỏi quyền ở lần đầu, xem yêu cầu rồi cho phép để chạy thử.
3. Kết quả mong đợi là **Câu 1: B – 256**, kèm giải thích ngắn. Tài liệu câu hỏi thử có thêm ví dụ nhiều câu và đề thiếu dữ liệu.

Nếu không thấy **Ask ChatGPT**, hãy cập nhật ứng dụng ChatGPT, mở ứng dụng và kiểm tra đăng nhập, sau đó mở lại Phím tắt và tìm trong nhóm tác vụ của **ChatGPT**. Nếu ChatGPT báo thiếu câu hỏi, kiểm tra biến ở bước 3. Bạn có thể tạm thêm **Hiển thị kết quả** ngay sau bước 2 để xem iPhone đã đọc được chữ gì.

Phím tắt gửi phần **văn bản trích xuất từ toàn màn hình** tới ChatGPT. Hãy mở màn hình chỉ chứa nội dung bạn muốn gửi. Kết quả có thể sai nếu chữ nhận dạng thiếu hoặc đề dựa vào hình, biểu đồ hay công thức khó đọc. Các bước trong tài liệu cần được chạy thử trên iPhone để kiểm tra quyền, thao tác chạy và hộp kết quả.

## Chia sẻ cho người khác

Bạn có thể gửi README này để người khác tự tạo phím tắt. Sau khi đã tạo và thử trên iPhone, mở trình sửa phím tắt, chọn **Chia sẻ → Sao chép liên kết iCloud** để gửi một bản có thể thêm trực tiếp vào Phím tắt. [Cách chia sẻ phím tắt của Apple](https://support.apple.com/en-gb/guide/shortcuts/apdf01f8c054/ios)

## Tạo tệp Phím tắt từ mã nguồn

Nếu có máy Mac với Python 3 và Phím tắt, chạy các lệnh sau ở thư mục gốc của kho. Bước thứ hai yêu cầu công cụ của Apple ký tệp ở chế độ ai cũng có thể nhập. Tệp chưa ký dùng để kiểm tra hoặc ký trên Mac. [Cách ký bằng lệnh `shortcuts sign`](https://support.apple.com/en-hk/guide/shortcuts-mac/-apd455c82f02/mac)

```sh
python3 shortcuts/tao-phim-tat.py SnapAnswer-AI-chua-ky.shortcut
shortcuts sign --mode anyone --input SnapAnswer-AI-chua-ky.shortcut --output SnapAnswer-AI.shortcut
```

Kho cũng có [ứng dụng SwiftUI xử lý trên thiết bị](docs/ung-dung-swiftui.md), sử dụng Xcode và Apple Intelligence. Giấy phép [MIT](LICENSE).
