# Phiếu nộp bài · AIDD Hackathon 01 · Đề 01

- Họ và tên — Nguyễn Đức Anh
- Lớp — CNTT2
- GitHub — https://github.com/Ducanhhhhh26/CNTT2_NguyenDucAnh_HackathonTest
- Máy cá nhân — Windows · Java [java -version] · Gradle [gradle -v] · Node [node -v]

## 1. Quy trình và tài liệu

Giữ commit gốc trước khi sửa. AGENTS.md quy định cách xử lý dữ liệu và kiểm chứng. docs/plan.md mô tả điều kiện biên, phạm vi, thứ tự kiểm thử và API. README.md hướng dẫn cài mới và nâng cấp V1. Codex hỗ trợ triển khai theo từng nhóm chức năng, chạy thử và tìm lỗi CORS khi dùng 127.0.0.1. Đã bổ sung địa chỉ này và kiểm thử lại.

Kết quả bên dưới do kiểm thử tự động trong môi trường Linux riêng, OpenJDK 21, ECJ đích Java 17, Spring Boot 3.3.5, MySQL 8.0.46, Node 24.24.0. Chạy trực tiếp lớp PawCareApplication, chưa chạy Gradle ở môi trường này. Bắt đầu từ init.sql với 9 đơn và TODAY 2026-12-20. Các lệnh chạy nối tiếp. Một số ca lỗi được nhóm lại theo mục. Danh sách đơn rút gọn còn ID, tên và trạng thái.

## 2. Danh sách, lọc, tạo, huỷ

~~~text
GET /api/stays  → 200 [[1, "Milo", "BOOKED"], [2, "Bong", "BOOKED"], [3, "Lucky", "BOOKED"], [4, "Kiki", "CANCELLED"], [5, "Max", "COMPLETED"], [6, "Su", "BOOKED"], [7, "Bi", "BOOKED"], [8, "Na", "BOOKED"], [9, "Xoai", "BOOKED"]]
GET /api/stays?petName=%20milo%20  → 200 [[1, "Milo", "BOOKED"]]
GET /api/stays?status=BOOKED  → 200 [[1, "Milo", "BOOKED"], [2, "Bong", "BOOKED"], [3, "Lucky", "BOOKED"], [6, "Su", "BOOKED"], [7, "Bi", "BOOKED"], [8, "Na", "BOOKED"], [9, "Xoai", "BOOKED"]]
GET /api/stays?status=INVALID  → 400 {"error": "Trạng thái không hợp lệ"}
POST /api/stays {"petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "nights": 3, "checkInDate": "2026-12-19"} → 400 {"error": "Kiểm tra lại ngày nhận chuồng"}
POST /api/stays {"petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "nights": 3, "checkInDate": "2027-02-31"} → 400 {"error": "Ngày nhận không hợp lệ"}
POST /api/stays {"petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "nights": 0, "checkInDate": "2026-12-24"} → 400 {"error": "Số đêm phải là số nguyên từ 1 đến 30"}
POST /api/stays {"petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "nights": 31, "checkInDate": "2026-12-24"} → 400 {"error": "Số đêm phải là số nguyên từ 1 đến 30"}
POST /api/stays {"petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "nights": 1.5, "checkInDate": "2026-12-24"} → 400 {"error": "Số đêm phải là số nguyên từ 1 đến 30"}
POST /api/stays {"petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "nights": 3, "checkInDate": "2026-12-26"} → 409 {"error": "Loại chuồng này đã đầy trong ngày nhận"}
POST /api/stays {"petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "nights": 3, "checkInDate": "2026-12-24"} → 201 {"id": 10, "petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "checkInDate": "2026-12-24", "nights": 3, "totalPrice": 600000, "status": "BOOKED", "rescheduleCount": 0, "totalFee": 0, "discount": 0, "finalAmount": 0}
PATCH /api/stays/10/cancel {} → 200 {"id": 10, "petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "checkInDate": "2026-12-24", "nights": 3, "totalPrice": 600000, "status": "CANCELLED", "rescheduleCount": 0, "totalFee": 0, "discount": 0, "finalAmount": 0}
PATCH /api/stays/10/cancel {} → 409 {"error": "Chỉ được huỷ đơn BOOKED"}
PATCH /api/stays/9999/cancel {} → 404 {"error": "Không tìm thấy đơn"}
~~~

## 3. Đổi lịch và lịch sử

~~~text
PATCH /api/stays/1/reschedule {"newDate": "2026-12-25"} → 400 {"error": "Ngày mới phải khác ngày cũ và từ hôm nay"}
PATCH /api/stays/1/reschedule {"newDate": "2026-12-19"} → 400 {"error": "Ngày mới phải khác ngày cũ và từ hôm nay"}
PATCH /api/stays/1/reschedule {"newDate": "2027-02-31"} → 400 {"error": "Ngày không hợp lệ, cần YYYY-MM-DD"}
PATCH /api/stays/4/reschedule {"newDate": "2026-12-29"} → 409 {"error": "Đơn không còn ở trạng thái BOOKED"}
PATCH /api/stays/5/reschedule {"newDate": "2026-12-29"} → 409 {"error": "Đơn không còn ở trạng thái BOOKED"}
PATCH /api/stays/9999/reschedule {"newDate": "2026-12-29"} → 404 {"error": "Không tìm thấy đơn"}
PATCH /api/stays/1/reschedule {"newDate": "2026-12-26"} → 409 {"error": "Loại chuồng này đã đầy trong ngày nhận"}
PATCH /api/stays/1/reschedule {"newDate": "2026-12-21"} → 200 {"stay": {"id": 1, "petName": "Milo", "ownerName": "Nguyen Minh Anh", "kennelType": "SMALL", "checkInDate": "2026-12-21", "nights": 2, "totalPrice": 400000, "status": "BOOKED", "rescheduleCount": 1, "totalFee": 0, "discount": 0, "finalAmount": 0}, "fee": 0, "history": [{"id": 1, "stayId": 1, "oldDate": "2026-12-25", "newDate": "2026-12-21", "actionDate": "2026-12-20", "daysBefore": 5, "fee": 0}]}
PATCH /api/stays/1/reschedule {"newDate": "2026-12-27"} → 200 {"stay": {"id": 1, "petName": "Milo", "ownerName": "Nguyen Minh Anh", "kennelType": "SMALL", "checkInDate": "2026-12-27", "nights": 2, "totalPrice": 400000, "status": "BOOKED", "rescheduleCount": 2, "totalFee": 60000, "discount": 0, "finalAmount": 0}, "fee": 60000, "history": [{"id": 1, "stayId": 1, "oldDate": "2026-12-25", "newDate": "2026-12-21", "actionDate": "2026-12-20", "daysBefore": 5, "fee": 0}, {"id": 2, "stayId": 1, "oldDate": "2026-12-21", "newDate": "2026-12-27", "actionDate": "2026-12-20", "daysBefore": 1, "fee": 60000}]}
PATCH /api/stays/1/reschedule {"newDate": "2026-12-28"} → 409 {"error": "Đã quá ngày nhận hoặc hết lượt đổi"}
GET /api/stays/1/history  → 200 [{"id": 1, "stayId": 1, "oldDate": "2026-12-25", "newDate": "2026-12-21", "actionDate": "2026-12-20", "daysBefore": 5, "fee": 0}, {"id": 2, "stayId": 1, "oldDate": "2026-12-21", "newDate": "2026-12-27", "actionDate": "2026-12-20", "daysBefore": 1, "fee": 60000}]
PATCH /api/stays/2/reschedule {"newDate": "2026-12-29"} → 200 {"stay": {"id": 2, "petName": "Bong", "ownerName": "Tran Quoc Bao", "kennelType": "SMALL", "checkInDate": "2026-12-29", "nights": 3, "totalPrice": 600000, "status": "BOOKED", "rescheduleCount": 1, "totalFee": 90000, "discount": 0, "finalAmount": 0}, "fee": 90000, "history": [{"id": 3, "stayId": 2, "oldDate": "2026-12-22", "newDate": "2026-12-29", "actionDate": "2026-12-20", "daysBefore": 2, "fee": 90000}]}
PATCH /api/stays/3/reschedule {"newDate": "2026-12-26"} → 200 {"stay": {"id": 3, "petName": "Lucky", "ownerName": "Le Thu Ha", "kennelType": "LARGE", "checkInDate": "2026-12-26", "nights": 2, "totalPrice": 500000, "status": "BOOKED", "rescheduleCount": 1, "totalFee": 150000, "discount": 0, "finalAmount": 0}, "fee": 150000, "history": [{"id": 4, "stayId": 3, "oldDate": "2026-12-20", "newDate": "2026-12-26", "actionDate": "2026-12-20", "daysBefore": 0, "fee": 150000}]}
~~~

## 4. Hoàn tất và báo cáo ngày

Lần xem 26/12 đầu tiên diễn ra trước khi chuyển Lucky đến ngày này. Lần xem thứ hai cho thấy LARGE đã dùng 1 chỗ dù SMALL đã kín.

~~~text
GET /api/reports/daily?date=2026-12-26  → 200 {"date": "2026-12-26", "small": {"used": 4, "remaining": 0, "total": 4}, "large": {"used": 0, "remaining": 4, "total": 4}, "completedCount": 0, "totalPrice": 0, "totalFee": 0, "discount": 0, "finalAmount": 0}
PATCH /api/stays/4/complete {"loyaltyCode": "PAW10"} → 409 {"error": "Đơn không còn ở trạng thái BOOKED"}
PATCH /api/stays/5/complete {"loyaltyCode": "PAW10"} → 409 {"error": "Đơn không còn ở trạng thái BOOKED"}
PATCH /api/stays/9999/complete {"loyaltyCode": "PAW10"} → 404 {"error": "Không tìm thấy đơn"}
GET /api/reports/daily?date=2026-12-26  → 200 {"date": "2026-12-26", "small": {"used": 4, "remaining": 0, "total": 4}, "large": {"used": 1, "remaining": 3, "total": 4}, "completedCount": 0, "totalPrice": 0, "totalFee": 0, "discount": 0, "finalAmount": 0}
PATCH /api/stays/6/complete {"loyaltyCode": "PAW10"} → 400 {"error": "Chỉ nhận PAW10 cho đơn từ 2 đêm"}
PATCH /api/stays/2/complete {"loyaltyCode": "BAD"} → 400 {"error": "Chỉ nhận PAW10 cho đơn từ 2 đêm"}
PATCH /api/stays/2/complete {"loyaltyCode": "PAW10"} → 200 {"id": 2, "petName": "Bong", "ownerName": "Tran Quoc Bao", "kennelType": "SMALL", "checkInDate": "2026-12-29", "nights": 3, "totalPrice": 600000, "status": "COMPLETED", "rescheduleCount": 1, "totalFee": 90000, "discount": 60000, "finalAmount": 630000}
PATCH /api/stays/2/cancel {} → 409 {"error": "Chỉ được huỷ đơn BOOKED"}
PATCH /api/stays/2/reschedule {"newDate": "2026-12-30"} → 409 {"error": "Đơn không còn ở trạng thái BOOKED"}
GET /api/reports/daily?date=2026-12-29  → 200 {"date": "2026-12-29", "small": {"used": 0, "remaining": 4, "total": 4}, "large": {"used": 0, "remaining": 4, "total": 4}, "completedCount": 1, "totalPrice": 600000, "totalFee": 90000, "discount": 60000, "finalAmount": 630000}
POST /api/stays {"petName": "Tom", "ownerName": "An", "kennelType": "LARGE", "nights": 6, "checkInDate": "2026-12-30"} → 201 {"id": 11, "petName": "Tom", "ownerName": "An", "kennelType": "LARGE", "checkInDate": "2026-12-30", "nights": 6, "totalPrice": 1500000, "status": "BOOKED", "rescheduleCount": 0, "totalFee": 0, "discount": 0, "finalAmount": 0}
PATCH /api/stays/11/complete {"loyaltyCode": "PAW10"} → 200 {"id": 11, "petName": "Tom", "ownerName": "An", "kennelType": "LARGE", "checkInDate": "2026-12-30", "nights": 6, "totalPrice": 1500000, "status": "COMPLETED", "rescheduleCount": 0, "totalFee": 0, "discount": 100000, "finalAmount": 1400000}
POST /api/stays {"petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "nights": 3, "checkInDate": "2026-12-31"} → 201 {"id": 12, "petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "checkInDate": "2026-12-31", "nights": 3, "totalPrice": 600000, "status": "BOOKED", "rescheduleCount": 0, "totalFee": 0, "discount": 0, "finalAmount": 0}
PATCH /api/stays/12/complete {} → 200 {"id": 12, "petName": "Tom", "ownerName": "An", "kennelType": "SMALL", "checkInDate": "2026-12-31", "nights": 3, "totalPrice": 600000, "status": "COMPLETED", "rescheduleCount": 0, "totalFee": 0, "discount": 0, "finalAmount": 600000}
GET /api/reports/daily  → 400 {"error": "Ngày không hợp lệ, cần YYYY-MM-DD"}
GET /api/reports/daily?date=2026-02-31  → 400 {"error": "Ngày không hợp lệ, cần YYYY-MM-DD"}
~~~

## 5. Phản biện sample-agent.diff

| Vị trí | Hậu quả | Cách sửa |
|---|---|---|
| Dòng 9–11 xoá kiểm tra BOOKED trong cancelStay | Huỷ được Max đã hoàn tất, làm mất doanh thu trên báo cáo, hoặc huỷ Kiki lần nữa | Sau khi tìm thấy đơn, trả 409 nếu trạng thái khác BOOKED rồi mới cập nhật CANCELLED |
| Dòng 27 dùng countByCheckInDateAndStatus | Ngày 26/12 có 4 SMALL nên Lucky bị từ chối dù LARGE còn đủ chỗ | Đếm theo newDate, kennelType của đơn và BOOKED. Trả 409 từ 4 chỗ cùng loại |
| Dòng 32 dùng between(ngày cũ, ngày mới) | Bong từ 22 sang 29/12 bị tính báo trước 7 ngày, thất thu 90.000 đ | Dùng ChronoUnit.DAYS.between(today, stay.getCheckInDate()) trước cập nhật. Số âm trả 409, 0 ngày thu 30%, 1–2 ngày thu 15%, từ 3 ngày miễn phí |

## 6. Kiểm chứng và rà soát

Chromium 131.0.6778.0 qua Playwright, không ghi nhận lỗi console hoặc pageerror trong kịch bản. Lọc " milo " còn 1 dòng, mở lịch sử thấy 21 → 27/12. Xem 26/12 thấy LARGE còn 3. Tạo Panda của An (SMALL, 24/12, 2 đêm), đổi sang 28/12, tải lại thấy ngày mới và lịch sử 24 → 28/12. Hoàn tất với PAW10 chuyển COMPLETED, báo cáo 28/12 thực thu 360.000 đ.

Kiểm tra riêng upgrade.sql trên cấu trúc gốc giữ 9 đơn, tổng final_amount bằng 500.000 đ. Sau đó khởi tạo lại DB thử nghiệm để chạy 44 yêu cầu HTTP ở các mục trên.


Kết quả trước commit phiếu. Đã rà soát thay đổi so với commit ban đầu, phạm vi gồm mã nghiệp vụ, cấu hình, SQL, test và tài liệu. Không sửa sample-agent.diff.

~~~text

> pawcare-frontend@1.0.0 build
> vite build

vite v5.4.21 building for production...
transforming...
✓ 31 modules transformed.
rendering chunks...
computing gzip size...
dist/index.html                   0.42 kB │ gzip:  0.28 kB
dist/assets/index-DDRJyh4o.css    1.96 kB │ gzip:  0.86 kB
dist/assets/index-CvsWXlpe.js   150.43 kB │ gzip: 48.62 kB
✓ built in 539ms

[         4 containers found      ]
[         0 containers skipped    ]
[         4 containers started    ]
[         0 containers aborted    ]
[         4 containers successful ]
[         0 containers failed     ]
[         4 tests found           ]
[         0 tests skipped         ]
[         4 tests started         ]
[         0 tests aborted         ]
[         4 tests successful      ]
[         0 tests failed          ]


$ git log --oneline
d8eef90 fix: allow Vite requests from IPv4 loopback as well as localhost
26772e8 docs: explain safe upgrade, local startup and HTTP contract
d007ad0 feat: connect React dialogs and daily occupancy and revenue report
4f9d804 feat: persist schedule history and payments and aggregate daily usage
552a23a test: cover stay rules and document Windows setup
f0699fd feat: list filter create and cancel stays through React and Spring
8df8806 docs: specify rules and verification plan
f4b5ddb chore: preserve original starter kit

$ git diff --stat f4b5ddb HEAD
 .gitignore                                         |   7 +
 AGENTS.md                                          |   5 +
 README.md                                          |  24 +++
 docs/plan.md                                       |  14 ++
 .../src/main/java/com/pawcare/LogRepository.java   |   8 +
 .../src/main/java/com/pawcare/RescheduleLog.java   |  14 ++
 .../backend/src/main/java/com/pawcare/Stay.java    |  19 +++
 .../src/main/java/com/pawcare/StayRepository.java  |  12 ++
 .../src/main/java/com/pawcare/StayService.java     | 173 +++++++++++++++++++++
 .../main/java/com/pawcare/config/CorsConfig.java   |   4 +-
 .../com/pawcare/controller/StayController.java     |  58 +++++++
 .../src/test/java/com/pawcare/StayServiceTest.java |  64 ++++++++
 pawcare-clinic/database/init.sql                   |  19 +++
 pawcare-clinic/database/upgrade.sql                |  19 +++
 pawcare-clinic/frontend/src/App.jsx                | 158 +++++++++++++++++--
 pawcare-clinic/frontend/src/styles.css             |  19 +++
 16 files changed, 599 insertions(+), 18 deletions(-)

$ git status
On branch main
nothing to commit, working tree clean
~~~
