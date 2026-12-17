# PawCare
- Không đọc, in hoặc stage .env. Giữ nguyên sample-agent.diff và 9 dòng mẫu.
- Đặt tên mã bằng tiếng Anh. Dùng pawcare.today, không dùng LocalDate.now().
- Tính tiền ở server bằng VND nguyên. Mọi lỗi nghiệp vụ trả JSON có khóa error.
- Trước commit kiểm tra git diff --stat và git diff --cached --check. Chỉ ghi kết quả quan sát được vào submission.md.
