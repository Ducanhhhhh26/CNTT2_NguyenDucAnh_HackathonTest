# PawCare Clinic
Java 17 · Spring Boot 3.3.5 · Gradle · MySQL 8 · React/Vite

## Nâng cấp V1 đang chạy trên Windows
1. Dừng Spring Boot và Vite. Giải nén bản mới vào thư mục riêng, giữ nguyên bản V1 và thư mục .git của từng bản. Mở thư mục có README này trong IDE. Nếu dùng lại cửa sổ cũ, kiểm tra đường dẫn chạy đúng bản mới.
2. Sao lưu pawcare_db. Trong IntelliJ Database chọn đúng kết nối localhost. Nếu bảng stays còn 8 cột gốc, chạy **một lần** pawcare-clinic/database/upgrade.sql trước khi khởi động bản mới. Script giữ đơn đã có. Nếu đã có đủ 12 cột và reschedule_logs thì bỏ qua. Không chạy init.sql khi đang dùng dữ liệu thật.
3. Nếu cài mới trên máy chấm, chạy pawcare-clinic/database/init.sql **thay cho** upgrade.sql. Script này xóa hai bảng rồi tạo lại 9 đơn mẫu, đã bao gồm nâng cấp. Không chạy cả hai.
4. Liên kết pawcare-clinic/backend/build.gradle với IntelliJ, chọn JDK 17. Chạy com.pawcare.PawCareApplication với DB_USERNAME và DB_PASSWORD trong Environment variables của cấu hình cá nhân. PAWCARE_TODAY mặc định 2026-12-20. MySQL localhost cổng 3306. Không lưu cấu hình chứa mật khẩu vào Git.
5. Hoặc dùng Gradle 8.7 đã cài trong terminal có các biến trên, từ thư mục pawcare-clinic/backend chạy lần lượt
```powershell
gradle test
gradle bootRun
```
6. Trong PowerShell thứ hai từ gốc dự án chạy
```powershell
cd pawcare-clinic/frontend
npm ci
npm run build
npm run dev
```
Mở http://localhost:5173 và http://localhost:8080/api/health. Kiểm tra danh sách, ngày hệ thống, lịch sử sau F5, báo cáo. Mở submission.md để xem đầu vào và kết quả trên DB thử nghiệm riêng. Các ca thay đổi dữ liệu phải chạy đúng thứ tự nếu muốn đối chiếu.

## Bàn giao
Điền thông tin cá nhân, phiên bản máy và URL thực tế trong submission.md. Kiểm tra git status, git log --oneline và tên repo theo lớp. Không chạy git init lại. Chỉ thêm remote GitHub của bạn nếu chưa có remote. Không đưa mật khẩu vào tài liệu.
