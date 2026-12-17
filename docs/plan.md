# Yêu cầu và kế hoạch
1. GET /api/stays theo id tăng, petName tìm chuỗi con sau trim không phân biệt hoa thường, status chỉ BOOKED/CANCELLED/COMPLETED. Kiểm tra 9 dòng, " milo " ra #1, INVALID trả 400.
2. POST /api/stays nhận petName, ownerName, kennelType, checkInDate, nights. Tên không trắng, ngày ISO thực từ TODAY (mặc định 2026-12-20), 1–30 đêm nguyên. SMALL 200000, LARGE 250000 mỗi đêm. Đếm BOOKED theo ngày nhận và loại, tối đa 4. Kiểm tra 26/12 SMALL 409 và LARGE 201. PATCH /api/stays/{id}/cancel giữ dòng, chỉ BOOKED chuyển CANCELLED, lặp lại 409, không thấy 404. Thử lại sau F5.
3. Đổi tối đa hai lần khi BOOKED. Ngày mới khác ngày cũ, từ TODAY, còn chỗ. Ngày cũ đã qua trả 409. Từ TODAY đến ngày cũ ≥3/1–2/0 ngày tính 0/15/30% giá gốc, làm tròn. Kiểm tra #1/#2/#3 và lịch sử sau F5, cộng phí trong cùng giao dịch.
4. Hoàn tất BOOKED, mã tùy chọn PAW10 từ 2 đêm giảm 10% giá gốc tối đa 100000. Mã sai trả 400. Kiểm tra #2 sau đổi sang 29/12 thực thu 630000. Báo cáo theo ngày nhận, công suất BOOKED từng loại, số COMPLETED và tổng gốc, phí, giảm, thực thu. Thiếu ngày trả 400.
5. Phản biện ba lỗi trong diff, chạy build React, kiểm tra console, Git và ghi bằng chứng thật.
Ngoài phạm vi: đăng nhập, thanh toán trực tuyến, tính công suất theo từng đêm giao nhau.

## Giao tiếp HTTP
- GET /api/stays?petName=...&status=... trả mảng đơn. POST /api/stays nhận JSON theo bước 2, trả 201. PATCH /api/stays/{id}/cancel trả đơn đã huỷ.
- PATCH /api/stays/{id}/reschedule nhận {"newDate":"2026-12-29"}, trả stay, fee, history. GET /api/stays/{id}/history trả lịch sử theo id tăng.
- PATCH /api/stays/{id}/complete nhận {} hoặc {"loyaltyCode":"PAW10"}, trả đơn kèm discount và finalAmount.
- GET /api/reports/daily?date=2026-12-29 trả small và large (used, remaining, total), completedCount, totalPrice, totalFee, discount, finalAmount.
- Thao tác hợp lệ trả 200 trừ tạo mới. Lỗi nghiệp vụ trả JSON có error. Dữ liệu sai 400, thiếu đơn 404, xung đột sức chứa, giới hạn hoặc trạng thái 409.
