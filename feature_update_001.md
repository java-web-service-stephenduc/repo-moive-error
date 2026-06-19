# BÁO CÁO CẬP NHẬT TÍNH NĂNG & KHẮC PHỤC LỖI DỰ ÁN CINEPASS (FEATURE_UPDATE_001)

Tài liệu này tổng hợp toàn bộ các thay đổi, sửa đổi logic, giao diện UI/UX và cải tiến kiến trúc hệ thống đã được triển khai trên cả hai dự án Backend (Spring Boot) và Frontend (Android).

---

## 1. Spring Boot Backend (Java/Spring Boot)
- **Bổ sung trường thông tin Phim**:
  - Thêm trường `language` (Ngôn ngữ) vào `MovieResponseDTO.java` ([MovieResponseDTO.java](file:///f:/CNTT/HK%20I/PTIT/LTHuongDichVu/moive/MovieBackendSerivceRESTFULLAPI/src/main/java/com/ptit/movie/dto/response/MovieResponseDTO.java)).
  - Ánh xạ thuộc tính này từ thực thể `Movie` sang DTO trong `MovieMapper.java` ([MovieMapper.java](file:///f:/CNTT/HK%20I/PTIT/LTHuongDichVu/moive/MovieBackendSerivceRESTFULLAPI/src/main/java/com/ptit/movie/mapper/MovieMapper.java)).

---

## 2. Android Frontend (Java/Android)

### A. Sửa lỗi logic & tối ưu tài nguyên hệ thống
- **Ngăn chặn lỗi HTTP 403 khi tải ảnh (Glide CDN Block)**:
  - Cấu hình tải ảnh qua `GlideUrl` kèm Header `User-Agent` giả lập trình duyệt Chrome trong [MovieAdapter.java](file:///f:/CNTT/HK%20I/PTIT/LTHuongDichVu/moive/cinema_booking_enterprise_fe/app/src/main/java/com/ptithcm/movieproject/adapters/MovieAdapter.java) và [ShowtimeSelectionFragment.java](file:///f:/CNTT/HK%20I/PTIT/LTHuongDichVu/moive/cinema_booking_enterprise_fe/app/src/main/java/com/ptithcm/movieproject/ui/booking/ShowtimeSelectionFragment.java).
- **Vòng lặp kiểm tra kết nối khi khởi động (Actuator Health Check)**:
  - Triển khai kiểm tra kết nối đến máy chủ qua endpoint `/actuator/health` tối đa **3 lần** (mỗi lần cách nhau 1.5 giây) tại `MainNavigationActivity.java` ([MainNavigationActivity.java](file:///f:/CNTT/HK%20I/PTIT/LTHuongDichVu/moive/cinema_booking_enterprise_fe/app/src/main/java/com/ptithcm/movieproject/navigation/MainNavigationActivity.java)).
  - Sửa đổi địa chỉ kiểm tra của `ActuatorServiceClient` để sử dụng `customBaseUrl` (bao gồm context path `/api/v1/`), giúp URL kiểm tra khớp chính xác với cấu hình của Spring Boot (`/api/v1/actuator/health`). Điều này giải quyết triệt để lỗi 404 gây ra tình trạng màn hình đen khi khởi chạy ứng dụng.
  - Nếu thất bại thực sự, hiển thị Dialog chặn không cho vào ứng dụng và cung cấp nút Thử lại.
- **Tránh trùng lặp API Request (ViewModel Caching & Scope)**:
  - Cấu hình ViewModel của `HomeFragment` sử dụng phạm vi Activity (`requireActivity()`) để duy trì dữ liệu qua các lần chuyển tab và giao dịch Fragment.
  - Tích hợp kiểm tra trạng thái đang tải (`movieViewModel.getLoadingState()`) để chặn các luồng gọi trùng lặp song song.
  - Tối ưu hóa bộ lọc giao diện: Chỉ hiển thị thanh tiến trình (`progressBar`) toàn màn hình khi chưa có dữ liệu nào được tải (tránh làm nhấp nháy UI khi cập nhật hoặc chuyển đổi).

### B. Thay đổi UI & Trải nghiệm người dùng (UX)
- **Hiển thị đầy đủ thông tin chi tiết Phim**:
  - Gọi API `getMovieById()` trong màn hình chọn suất chiếu để tải thông tin chi tiết phim.
  - Vẽ động (programmatically) các trường thông tin: Giới hạn độ tuổi (`ageLimit`), Thời lượng (`durationMinutes`), Quốc gia (`country`), Ngôn ngữ (`language`), và Mô tả (`description`).
  - Phim sắp chiếu (`COMING_SOON`) sẽ tự động ẩn các chi tiết kỹ thuật khác và chỉ hiển thị phần Mô tả.
- **Cấu hình loại vé Người lớn / Trẻ em ở màn hình chọn ghế**:
  - Bổ sung danh sách hiển thị các ghế đã chọn cùng một Spinner lựa chọn loại vé dưới sơ đồ phòng chiếu tại `SeatSelectionFragment.java` ([SeatSelectionFragment.java](file:///f:/CNTT/HK%20I/PTIT/LTHuongDichVu/moive/cinema_booking_enterprise_fe/app/src/main/java/com/ptithcm/movieproject/ui/booking/SeatSelectionFragment.java)).
  - Áp dụng giảm giá 20% cho Trẻ em, hoàn lại giá gốc cho Người lớn và cập nhật tổng tiền thanh toán ngay lập tức.
- **Điều hướng khách đăng nhập khi thanh toán**:
  - Cho phép người dùng khách (Guest) tự do duyệt và chọn ghế, nhưng khi nhấp "Đặt vé", hệ thống sẽ tự động chuyển hướng người dùng sang màn hình đăng nhập (`LoginFragment`).
- **Nút "Xem tất cả" danh sách phim**:
  - Thiết kế lại tiêu đề phần Phim đang chiếu và Sắp chiếu trong `fragment_home.xml` để tích hợp nút "Xem tất cả".
  - Tạo mới `MovieListFragment.java` ([MovieListFragment.java](file:///f:/CNTT/HK%20I/PTIT/LTHuongDichVu/moive/cinema_booking_enterprise_fe/app/src/main/java/com/ptithcm/movieproject/ui/home/MovieListFragment.java)) hiển thị danh sách phim dạng lưới (Grid) có phân trang.
- **Loại bỏ tùy chọn Khách tại Auth**:
  - Xóa nút "Tiếp tục với tư cách khách" khỏi `LoginFragment.java` để người dùng đi theo luồng khách mặc định từ trang chủ.
- **Thay thế Icon hệ thống**:
  - Tạo các tệp Vector Drawable XML nội bộ (`ic_schedule.xml`, `ic_phone.xml`, `ic_info.xml`) và thay thế hoàn toàn tài nguyên hệ thống `android.R.drawable` cũ trong [CinemaDetailFragment.java](file:///f:/CNTT/HK%20I/PTIT/LTHuongDichVu/moive/cinema_booking_enterprise_fe/app/src/main/java/com/ptithcm/movieproject/ui/cinema/CinemaDetailFragment.java) cùng các Fragment khác để tránh lỗi hiển thị UI trên các thiết bị khác nhau.

---

## 3. Kết Quả Xác Minh (Build & Compile)
- **Spring Boot Backend**: Biên dịch thành công với lệnh `./gradlew build -x test` (`BUILD SUCCESSFUL`).
- **Android Frontend**: Biên dịch thành công tệp APK với lệnh `./gradlew assembleDebug` (`BUILD SUCCESSFUL`).
