# 🎬 CinePass - Hệ Thống Đặt Vé Xem Phim & Thanh Toán QR Trực Tuyến

CinePass là một ứng dụng Android đặt vé xem phim hiện đại, mượt mà và tối ưu hóa trải nghiệm người dùng theo tiêu chuẩn **Material Design 3**. Ứng dụng tích hợp hệ thống quản lý phim, đặt giữ ghế tương tác, cổng thanh toán ngân hàng qua mã QR Code động, và ví lưu trữ vé điện tử tiện lợi.

---

## 🎨 Tổng Quan & Giao Diện Thiết Kế

Ứng dụng được thiết kế theo phong cách giao diện tối giản mang tông màu **Cosmic Slate Dark Theme** (Nền đen vũ trụ, các thẻ màu sapphire trầm phối hợp với các điểm nhấn đỏ neon và tím hồng ấm áp).
- **Trải nghiệm mượt mà:** Banner phim trang chủ dạng vuốt trượt tương tác tối ưu cử chỉ vuốt chạm của người dùng.
- **Tiêu chuẩn Accessibility:** Đảm bảo kích thước tối thiểu các nút tương tác từ 48dp trở lên, độ tương phản text cao và nhãn rõ ràng cho người khiếm thị.

---

## 🚀 Các Tính Năng Nổi Bật (Key Features)

### 1. Phân Loại Phim Thông Minh & Gắn Mác Độ Tuổi 自動
- Phân chia danh sách phim khoa học thành 2 mục chính: **Phim Đang Chiếu (Now Showing)** và **Phim Sắp Chiếu (Coming Soon)**.
- **Bộ lọc tích hợp cao cấp:** Bộ lọc thể loại, vị trí rạp chiếu và ngày chiếu được tích hợp trực tiếp vào màn hình "Xem tất cả" của phần Phim Đang Chiếu, tối ưu không gian hiển thị tại trang chủ.
- **Gắn mác 16+ tự động:** Hệ thống tự động quét thể loại phim; nếu chứa thể loại **Kinh dị** (hoặc `kinh dị`), tên phim sẽ tự động được gắn mác cảnh báo độ tuổi trước tên (Ví dụ: `[16+] Ma Xó`, `[16+] Quỷ Tiên`).

### 2. Chọn Suất Chiếu & Đặt Ghế Trực Quan
- **Đặt ghế thời gian thực:** Sơ đồ phòng chiếu hiển thị trạng thái ghế trống (màu tối), ghế đang chọn (màu hồng sáng/tím), và ghế đã có người đặt trước (màu đỏ khóa).
- **Hệ thống Quản lý Vé Phim Sắp Chiếu đặc biệt:** Phim sắp chiếu chỉ hiển thị thông tin giới thiệu chi tiết (Description/Details) và hỗ trợ xem thông tin phim; cổng đặt lịch, chọn khung giờ hay thanh toán vé chỉ mở độc quyền đối với danh sách Phim Đang Chiếu.

### 3. Cổng Thanh Toán QR Code & Countdown Thời Gian Thực
- **Thanh toán QR Dynamic:** Chuyển giao dịch sang cổng thanh toán quét mã QR trực quan.
  - Hiển thị mã QR ngân hàng sắc nét (Hỗ trợ file ảnh `QR.png` / tài nguyên drawable `qr` gốc với vector fallback tự động).
  - Tự động hiển thị chính xác tổng số tiền thanh toán (bao gồm vé ghế và bắp nước combo) cùng nội dung ghi chú giao dịch (`CP-XXXXX` ngẫu nhiên).
- **Phiên giao dịch 15 phút (Countdown Timer):** Bộ đếm thời gian thực đếm ngược từ 15:00 giúp bảo mật an toàn cho phiên giao dịch và tự động hủy giữ chỗ giải phóng ghế khi hết hạn.

### 4. Kiểm Soát Đăng Nhập & Chặn Checkout Khách
- Khi người dùng bấm nút Thanh toán hoặc Đặt vé nhưng chưa đăng nhập tài khoản:
  - Ứng dụng tự động điều hướng sang màn hình Đăng Nhập kèm theo thông báo hướng dẫn rõ ràng.
  - Ngăn chặn hoàn toàn việc thanh toán ẩn danh, bảo vệ tính riêng tư của dữ liệu khách hàng.

### 5. Ví Vé Điện Tử & Lịch Sử Đặt Vé (My Tickets Portfolio)
- **Lưu trữ Offline:** Sử dụng hệ quản trị cơ sở dữ liệu SQLite cục bộ (`MovieDatabaseHelper`) để lưu lại lịch sử đơn hàng an toàn ngay cả khi mất mạng.
- **Phiếu vé Perf-Ticket:** Hiển thị thẻ thông tin vé dạng răng cưa nghệ thuật, chứa đầy đủ chi tiết: Tên phim, thời gian chiếu, ghế đã chọn, mã đơn hàng, ngày đặt, trạng thái đã thanh toán và **mã vạch QR điện tử** của vé để quét trực tiếp tại cửa kiểm soát phòng vé.

---

## 🛠 Thư Mục Dự Án & Kiến Trúc Mã Nguồn (Folder Structure)

Kiến trúc của CinePass tuân thủ nghiêm ngặt mô hình cấu trúc chuẩn hóa Android MVP / MVVM, tách biệt rạch ròi lớp hiển thị UI, lớp xử lý trung gian và lớp lưu trữ dữ liệu:

```
/app/src/main/
├── java/com/ptithcm/movieproject/
│   ├── activities/
│   │   ├── MainActivity.java         # Điều hướng cốt lõi, quản lý tabs và cổng thanh toán QR
│   │   └── ServerOfflineActivity.java# Màn hình báo lỗi mất máy chủ tích hợp
│   │
│   ├── fragments/
│   │   ├── HomeFragment.java         # Trang chủ trình bày Banner quảng cáo, Phim đang chiếu/sắp chiếu
│   │   ├── ItemDetailFragment.java   # Chi tiết phim, mô tả, kiểm soát ẩn hiện nút CTA thanh toán
│   │   ├── TicketsFragment.java      # Ví vé điện tử của tôi hiển thị mã QR check-in cửa động
│   │   ├── LoginFragment.java        # Trang Đăng nhập tối ưu tương tác
│   │   └── RegisterFragment.java     # Đăng ký tài khoản mới an toàn
│   │
│   ├── models/
│   │   ├── NowShowingMovie.java      # Model phim đang chiếu với logic gắn mác [16+]
│   │   ├── ComingSoonMovie.java      # Model phim sắp chiếu với logic gắn mác [16+]
│   │   ├── Ticket.java               # Model lưu trữ giao dịch vé xem phim
│   │   ├── User.java                 # Model người dùng
│   │   └── Promotion.java            # Model khuyến mãi, ưu đãi sự kiện
│   │
│   ├── api/
│   │   ├── ApiClient.java            # Khởi tạo Retrofit điều hướng kết nối API Server backend
│   │   └── MovieBookingApi.java      # Khai báo các endpoint lấy dữ liệu Khuyến mãi, Suất chiếu
│   │
│   └── storage/
│       └── MovieDatabaseHelper.java  # Cơ sở dữ liệu SQLite nội bộ quản lý đồng bộ vé đã mua
│
└── res/
    ├── layout/
    │   └── activity_main.xml         # Layout XML nguyên khối cấu trúc 5 màn hình Tabs, Booking và QR Pay
    └── drawable/
        ├── qr.png                    # Ảnh mã QR thanh toán do người dùng tích hợp chính
        ├── ic_qr_code.xml            # Mã vector QR Code phòng hờ fallback an toàn
        └── ic_ncc_logo.png           # Logo rạp chiếu CinePass chính thức
```

---

## 🔌 Tích Hợp API Sự Kiện & Khuyến Mãi (Promotions API)

Ứng dụng liên kết với máy chủ từ xa thông qua giao thức API của `ApiClient` và `MovieBookingApi`.
- **Dynamic Fetching:** Mục khuyến mãi và sự kiện tại trang chủ được kết nối trực tiếp với phương thức `api.getAllPromotions()`.
- Giao diện nạp dữ liệu mượt mà, lưu giữ dữ liệu từ API bất kể khi có tiến trình cập nhật lại ứng dụng từ hệ thống, loại bỏ các dữ liệu tĩnh hardcode lỗi thời.

---

## ⚙ Hướng Dẫn Kích Hoạt & Cài Đặt

### Yêu cầu hệ thống:
- **Hệ điều hành Android:** minSdkVersion 26 (Android 8.0 Oreo) / targetSdkVersion 34 (Android 14).
- **IDE đề xuất:** Android Studio Koala / Ladybug hoặc mới hơn.
- **Gradle:** Phiên bản Gradle 8.x được cấu hình Kotlin DSL (`.gradle.kts`).

### Các bước chạy dự án:
1. Tải toàn bộ mã nguồn dự án thành thư mục cục bộ của bạn.
2. Kiểm tra tệp tin ảnh tài khoản ngân hàng chuyển tiền `qr.png` trong thư mục rạp râm `/app/src/main/res/drawable/`.
3. Mở phần mềm **Android Studio**, chọn `File -> Open` chỉ định đường dẫn đến thư mục dự án vừa giải nén.
4. Đợi Gradle đồng bộ và tải toàn bộ các thư viện cần thiết (`Material Components`, `Retrofit 2`, `Gson`, `Room DB / SQLite`).
5. Kết nối thiết bị máy ảo Emulator hoặc máy thật Android qua cổng ADB Debugging.
6. Ấn nút **Run 'app'** (Biểu tượng tam giác xanh ▶️) để tự động biên dịch APK và cài đặt ứng dụng lên thiết bị của bạn.

---

## 💎 Công Nghệ Core Sử Dụng (Tech Stack)

| Công Nghệ | Công dụng trong dự án |
| :--- | :--- |
| **Java / JVM** | Ngôn ngữ phát triển nghiệp vụ Logic điều hướng chính |
| **Jetpack XML / Material 3** | Xây dựng Layout thiết kế, nâng cấp nút bấm bo góc lớn, màu sắc rực rỡ |
| **SQLite DB** | Cơ sở dữ liệu offline để theo dõi và lưu trữ hóa đơn, vé xem phim điện tử |
| **Retrofit 2 / Gson** | Đồng bộ hóa dữ liệu Khuyến mãi, Phim ảnh động từ hệ thống Cloud API |
| **CountDownTimer API** | Quản lý đếm ngược khóa giao dịch đặt ghế tự động trong 15 phút |

---
*Phát triển bởi đội ngũ CinePass. Chúc bạn có những phút giây thưởng thức phim ảnh tuyệt vời nhất!* 🍿🎬
