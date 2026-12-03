# Bài làm Applied AI

Họ tên: Trần Đăng Việt
Mã sinh viên: PTIT-HN-048
Lớp: CNTT1
Repository: https://github.com/Viet2k6/HN-KS24-CNTT1_AppliedAI_DanhGiaNangLuc
Công cụ AI đã dùng (ví dụ ChatGPT, Gemini, Claude, Copilot): Google Antigravity

## 1. Nhật ký dùng AI (Mục 4.4 – tối thiểu 5 dòng, mỗi dòng đủ 4 cột)

| # | Bạn hỏi / giao việc gì cho AI | AI trả lời / sinh ra gì (tóm tắt) | Bạn giữ, sửa hay bỏ – vì sao | Bạn kiểm chứng bằng cách nào (lệnh, test, kết quả) |
|---|---|---|---|---|
| 1 | Hãy đọc `TicketService.java` để giải thích luồng tìm kiếm và đổi trạng thái nhằm tìm nguyên nhân 3 lỗi B1, B2, B3 | Chỉ ra đúng 3 dòng lỗi trong `TicketService.java`: dòng 38 sort tăng dần (B1), dòng 22 cho `OPEN -> CLOSED` (B2), dòng 65 ghi `resolvedAt` khi `CLOSED` thay vì `RESOLVED` (B3) | **Giữ** cả 3 bản sửa tối thiểu vì đối chiếu đúng đặc tả Mục 3.4 và không làm ảnh hưởng các bước hợp lệ khác | Chạy `./gradlew test` (`TicketBugFixTest` 3/3 pass, `TuKiemTraTest` 2/2 pass) |
| 2 | Hãy thiết kế 3 API Mục 4.2 (`assign`, `sla-breaches`, `stats`) kèm bộ test `TicketFeatureTest` | Sinh 3 DTO (`AssignTicketRequest`, `SlaBreachResponse`, `TicketStatsResponse`), logic trong `TicketService`/`TicketController` và 4 test MockMvc | **Sửa nhẹ** test `phanCong` thêm kiểm tra email viết hoa có khoảng trắng để đảm bảo lưu chữ thường, và khởi tạo sẵn `LinkedHashMap` đủ 4 khoá trong `stats()` | Chạy `./gradlew test` (`TicketFeatureTest` 4/4 pass) |
| 3 |  |  |  |  |
| 4 |  |  |  |  |
| 5 |  |  |  |  |

## 2. Lỗi đã sửa (Mục 4.1)

| Lỗi | Nguyên nhân (tệp, dòng) | Cách sửa | Test chứng minh |
|---|---|---|---|
| B1 | `TicketService.java` dòng 38: `Sort.by("createdAt").ascending().and(Sort.by("id").ascending())` sắp xếp cũ nhất lên đầu | Đổi sang `Sort.by("createdAt").descending().and(Sort.by("id").descending())` | `TicketBugFixTest.b1_danhSachYeuCauMoiNhatLenDau` |
| B2 | `TicketService.java` dòng 22: `CHUYEN` khai báo `"OPEN", List.of("IN_PROGRESS", "CLOSED")` cho phép đóng thẳng từ `OPEN` | Bỏ `"CLOSED"`, sửa thành `"OPEN", List.of("IN_PROGRESS")` | `TicketBugFixTest.b2_chanOpenSangClosed_choPhepBuocHopLe` |
| B3 | `TicketService.java` dòng 65: kiểm tra `if (moi.equals("CLOSED"))` để ghi `resolvedAt` thay vì `"RESOLVED"` | Đổi điều kiện thành `if (moi.equals("RESOLVED"))` | `TicketBugFixTest.b3_ghiResolvedAtKhiResolved_vaVeNullKhiMoLai` |

## 3. Tính năng AI POST /api/ai/triage (Mục 4.3)

### Prompt hệ thống bạn dùng (dán nguyên văn)

### Bạn xử lý thế nào khi mô hình trả sai định dạng, bịa dữ liệu, hoặc dịch vụ lỗi

### Một lần AI (trợ lý lập trình) gợi ý sai và bạn phát hiện ra
