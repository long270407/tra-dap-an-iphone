# SnapAnswer

SnapAnswer ChatGPT Gọn là phím tắt iPhone để tra nhanh câu hỏi trắc nghiệm trên màn hình. Phím tắt chụp màn hình, nhận dạng chữ trên máy, gửi chữ thẳng vào tác vụ **Hỏi ChatGPT** và hiện số câu cùng chữ cái đáp án, ví dụ **1. B**.

**[Tải SnapAnswer ChatGPT Gọn đã ký](https://github.com/long270407/tra-dap-an-iphone/releases/download/snapanswer-chatgpt-gon-v1.0.0/SnapAnswer-ChatGPT-Gon.shortcut)**

Dùng Android? Xem [SnapAnswer cho Android](android/README.md).

## Cài và chạy trên iPhone

1. Trên iPhone, tải tệp ở trên, mở tệp và chọn **Thêm phím tắt**.
2. Mở ứng dụng **ChatGPT** và đăng nhập bằng tài khoản hiện có. Phím tắt cần Internet, iOS 18 trở lên và iPhone hỗ trợ nhận dạng chữ trong ảnh. Bạn không cần khóa API hay Apple Intelligence. [ChatGPT trên App Store](https://apps.apple.com/vn/app/chatgpt/id6448311069)
3. Vào **Cài đặt → Trợ năng → Cảm ứng → Chạm vào mặt sau**. Chọn **Chạm hai lần** hoặc **Chạm ba lần**, rồi chọn **SnapAnswer ChatGPT Gọn**. [Hướng dẫn của Apple](https://support.apple.com/guide/shortcuts/run-shortcuts-tapping-iphone-apd897693606/ios)
4. Mở màn hình có đầy đủ đề và các phương án rồi chạm mặt sau iPhone. Lần đầu, cấp quyền nếu iOS hỏi. Bạn có thể dùng [các câu hỏi mẫu](shortcuts/cau-hoi-thu.md) để thử.

Phím tắt gửi chữ nhận dạng trên màn hình sang ChatGPT. Thời gian trả lời phụ thuộc vào kết nối và thời gian xử lý của ChatGPT.

## Chia sẻ

Gửi người khác liên kết tải ở trên. Nếu muốn chia sẻ qua iCloud, mở phím tắt đã thêm, chọn **Chia sẻ → Sao chép liên kết iCloud**. Người nhận dùng tài khoản ChatGPT của họ. [Hướng dẫn chia sẻ của Apple](https://support.apple.com/en-gb/guide/shortcuts/apdf01f8c054/ios)

## Tạo từ mã nguồn

Từ thư mục gốc, dùng Python 3 để tạo tệp. Ký trên máy Mac có ứng dụng Phím tắt nếu cần chia sẻ bản tùy chỉnh. [Hướng dẫn ký của Apple](https://support.apple.com/en-hk/guide/shortcuts-mac/-apd455c82f02/mac)

```sh
python3 shortcuts/tao-phim-tat.py SnapAnswer-ChatGPT-Gon-chua-ky.shortcut
shortcuts sign --mode anyone --input SnapAnswer-ChatGPT-Gon-chua-ky.shortcut --output SnapAnswer-ChatGPT-Gon.shortcut
```

Giấy phép [MIT](LICENSE).
