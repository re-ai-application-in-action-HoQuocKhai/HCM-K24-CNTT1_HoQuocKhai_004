# Báo cáo Hackathon AI - Đề 004

**Họ và tên:** Hồ Quốc Khải
**Lớp:** HCM-K24-CNTT1
**Mã sinh viên:** N24DTCN042

---

## 1. PHẦN 1: TÁI CẤU TRÚC ENROLLMENT SERVICE (REFACTORING)

### 1.1 Lịch sử Prompt (Prompt Chain)

**Lượt 1 (Kỹ thuật Prompt 5 thành phần & Quy trình CoT):**
```text
Hãy đóng vai trò là một Senior Java Architect. 
[Ngữ cảnh - Context]: Tôi có đoạn mã `EnrollmentService` đang vi phạm nghiêm trọng nguyên tắc SRP và OCP vì gộp chung logic tính học phí, xử lý thanh toán và gửi email.
[Yêu cầu Đầu ra - Output]: Mã nguồn Java đã được tái cấu trúc (Refactoring).
[Ràng buộc - Constraints]: 
- Giải quyết triệt để sự vi phạm SRP và OCP. 
- Đảm bảo rằng việc thêm một loại Khuyến mãi mới hoặc Payment Method mới sẽ không cần chạm vào hàm cốt lõi.
[Quy trình Dry-run CoT]: 
Đừng viết code ngay. Hãy phân tích từng vi phạm thiết kế hiện tại bằng văn bản (suy nghĩ từng bước), sau đó phác thảo kiến trúc mới trước khi xuất code thực tế.
```

**Lượt 2 (Kỹ thuật Prompt lặp - Iterative Prompting & Tư duy Kiến trúc):**
> "Cách bạn làm vẫn vi phạm Open-Closed Principle vì nếu sau này tôi thêm phương thức thanh toán mới (ví dụ trả góp), tôi vẫn phải mở class `PaymentFactory` để thêm nhánh `switch-case`. Hãy tái cấu trúc lại một lần nữa, áp dụng triệt để **Strategy Pattern** cho logic tính phí (`PricingStrategy`) và xử lý thanh toán (`PaymentStrategy`). Đồng thời dùng Dependency Injection để tách biệt việc gửi thông báo (`NotificationService`). EnrollmentService chỉ được nhận các interface này qua tham số hàm hoặc Constructor."

### 1.2 Phân tích lỗi AI
- **Lỗi AI ở lần sinh code đầu tiên:** Ở lần phản hồi đầu, AI thường chỉ thực hiện **Extract Method** (tách các khối `if` thành các hàm `calculateFee()`, `processPayment()`) nằm ngay bên trong class `EnrollmentService`, hoặc tạo ra một `PaymentFactory` sử dụng lệnh `switch-case` cơ bản. Nhược điểm chí mạng là khi bổ sung thêm phương thức thanh toán mới, lập trình viên vẫn phải sửa đổi mã nguồn cũ (thêm case mới), vi phạm nguyên tắc Đóng/Mở (Open-Closed Principle).
- **Cách khắc phục:** Cần Prompt rõ ràng yêu cầu AI áp dụng **Strategy Pattern**. Theo đó, mọi logic khuyến mãi và thanh toán đều được trừu tượng hóa thành các Interface độc lập. Lớp `EnrollmentService` hiện tại chỉ đóng vai trò điều phối (Orchestrator) mà không cần quan tâm chi tiết thực thi bên dưới, đảm bảo 100% tuân thủ OCP.

---

## 2. PHẦN 2: SỬA LỖI 500 JWTAUTHENTICATIONFILTER (SECURITY)

### 2.1 Lịch sử Prompt (Prompt Chain)

**Lượt 1 (Kỹ thuật Prompt 5 thành phần):**
```text
Hãy đóng vai trò là Chuyên gia Bảo mật (Security Engineer). 
[Ngữ cảnh - Context]: Hệ thống Backend của tôi gặp sự cố HTTP 500 do `JwtAuthenticationFilter` bị `NullPointerException` khi `authHeader` bị null (do người dùng không gửi token).
[Yêu cầu Đầu ra - Output]: Mã nguồn Java sửa lỗi và luồng hoạt động an toàn.
[Ràng buộc - Constraints]: 
- Bắt lỗi an toàn, không để Server crash.
- Bắt buộc trả về mã HTTP 401 Unauthorized cùng một định dạng JSON thông báo lỗi chuẩn mực.
[Định dạng - Format]: Trình bày nguyên nhân bằng gạch đầu dòng, sau đó cung cấp code Java.
```

**Lượt 2 (Kỹ năng điều hướng AI - Role Playing, Phân tích Root Cause & Constraints):**
> "Đóng vai trò là một Chuyên gia Bảo mật (Security Expert). Cách bạn sử dụng khối `try-catch` và dùng `response.getWriter().write()` để in thủ công chuỗi JSON ngay bên trong hàm của Filter là một giải pháp rất tệ (Bad Practice). Hãy phân tích lỗi (Root Cause) giải thích tại sao không nên dùng try-catch đơn thuần trong Filter? Sau đó, hãy đưa ra giải pháp bắt lỗi tập trung. Gợi ý điều hướng: Hãy sửa Filter để kiểm tra null và `return` sớm, sau đó hướng dẫn tạo lớp `CustomAuthenticationEntryPoint` để Spring Security tự động xử lý và trả về JSON chuẩn."

### 2.2 Phân tích lỗi AI
- **Lỗi AI ở lần sinh code đầu tiên:** Ban đầu, AI có xu hướng bọc toàn bộ code trong khối `try-catch (Exception e)` và gọi trực tiếp `response.getWriter().write("{...}")` ngay bên trong lớp Filter. 
  - **Lý do không nên dùng:** Lớp Filter nằm ở màng lọc ngoài cùng, trước cả `DispatcherServlet`. Việc hard-code chuỗi JSON ở đây vi phạm nguyên tắc xử lý lỗi tập trung (Centralized Exception Handling). Nếu dự án có thêm nhiều Filter khác (như `ApiKeyFilter`), lập trình viên sẽ phải copy-paste đoạn code ghi JSON này khắp nơi, cực kỳ khó bảo trì và dễ gây sai lệch format.
- **Cách khắc phục (Best Practice):** 
  1. **Tại Filter:** Kiểm tra nếu `authHeader` bị null, lập tức gọi `filterChain.doFilter` và `return` sớm. Cứ để request đi tiếp vào trong với tư cách "Anonymous" (Khách vãng lai).
  2. **Tại Security Config:** Khi truy cập tài nguyên bị khóa, Spring Security sẽ tự động ném ra `AuthenticationException`. Việc của chúng ta là tạo ra một lớp `CustomAuthenticationEntryPoint` (Tầng xử lý lỗi tập trung) để đón bắt ngoại lệ này và đồng loạt trả về JSON format chuẩn cho mọi lỗi thiếu Token/Sai Token.

---

## 3. PHẦN 3: SƠ ĐỒ ERD (DATABASE)

### 3.1 Nhiệm vụ 1: Đề xuất Giải pháp Công nghệ (Tech Stack)
**Lịch sử Prompt (Cấu trúc 5 thành phần & Trade-offs):**
```text
Đóng vai trò là System Analyst. Dự án "Rikkei LMS" cần một hệ thống E-Learning.
[Nghiệp vụ cốt lõi - Context]: Quản lý người dùng, chia sẻ doanh thu 70/30, khuyến mãi gộp 15%, gói Subscription, và theo dõi tiến độ học tập liên tục (lưu đồng bộ video).
[Yêu cầu Đầu ra - Output]: Đề xuất bộ Tech Stack phù hợp.
[Ràng buộc - Constraints]: Chú ý tối ưu hóa khả năng lưu trữ tiến độ học tập (ghi/đọc liên tục) tránh gây nghẽn cổ chai DB. Phải đưa ra ít nhất 2 Option Data Storage và phân tích Trade-offs (Ưu nhược điểm).
```

**Tóm tắt giải pháp công nghệ (AI đề xuất):**
- **Backend Core:** Java Spring Boot (Xử lý nghiệp vụ cứng như thanh toán, chia doanh thu).
- **Database Chính (RDBMS):** PostgreSQL (Đảm bảo tính nhất quán ACID cho giao dịch tiền bạc).
- **Database Phụ (NoSQL/Cache):** Redis kết hợp MongoDB (Lưu trữ và đồng bộ tiến độ học tập).

**Nhận xét phản biện của Sinh viên:**
Tôi **hoàn toàn đồng ý** với kiến trúc phân tách Database này. Nghiệp vụ "Theo dõi tiến độ học tập" yêu cầu cập nhật liên tục (ví dụ: client gửi ping mỗi 5 giây lưu số giây đã xem). Nếu ghi thẳng vào PostgreSQL sẽ tạo ra nút thắt cổ chai (bottleneck) khổng lồ về IOPS và dễ gây Deadlock cho các bảng thanh toán. Giải pháp dùng Redis Cache để hứng dữ liệu tiến độ (High Write Throughput), sau đó dùng một tiến trình chạy ngầm (Cron Job) đồng bộ định kỳ xuống DB là một thiết kế hệ thống (System Design) vô cùng xuất sắc và thực tế.

---

### 3.2 Nhiệm vụ 2: Phân tích Thực thể (Entity Analysis)
**Lịch sử Prompt (Cấu trúc 5 thành phần):**
```text
Đóng vai trò là một Database Architect chuyên nghiệp. 
[Ngữ cảnh]: Dựa trên các nghiệp vụ của hệ thống Rikkei LMS nêu trên.
[Đầu ra]: Bóc tách các thực thể (Entities) cốt lõi của Database và liệt kê thuộc tính quan trọng. 
[Ràng buộc]: Cần có thực thể để xử lý riêng biệt các khía cạnh: gói Subscription, Khóa học (cơ bản/nâng cao), Giao dịch thanh toán (chia sẻ doanh thu), và Tiến độ video.
```

**Danh sách Entities (AI bóc tách):**
1. **User (Học viên, Giảng viên):** `id`, `role`, `name`, `email`
2. **Subscription (Gói đăng ký):** `id`, `user_id`, `type` (BASIC/PRO), `expired_at`
3. **Course (Khóa học):** `id`, `instructor_id`, `type` (BASIC/ADVANCED), `price`
4. **Video:** `id`, `course_id`, `duration_seconds`
5. **Enrollment (Ghi danh):** `id`, `user_id`, `course_id`
6. **Payment (Thanh toán):** `id`, `user_id`, `total_amount`, `status`
7. **RevenueShare (Doanh thu chia sẻ 70/30):** `id`, `payment_id`, `course_id`, `instructor_amount`, `platform_amount`
8. **Progress (Tiến độ học tập):** `id`, `user_id`, `video_id`, `watched_seconds`, `is_completed`

---

### 3.3 Nhiệm vụ 3: Thiết kế Sơ đồ quan hệ thực thể (ERD)
**Lịch sử Prompt (Kỹ thuật Constraint & Định dạng đầu ra):**
```text
[Ngữ cảnh]: Từ danh sách 8 thực thể đã bóc tách được ở bước trên.
[Đầu ra]: Hãy sinh cho tôi mã nguồn (Script) vẽ sơ đồ ERD.
[Ràng buộc - Constraints]: 
1. Sử dụng đúng định dạng ngôn ngữ Mermaid.
2. Chỉ rõ mối quan hệ (1-N, N-N) giữa các thực thể.
3. Bắt buộc ghi chú khóa chính (PK), khóa ngoại (FK) rõ ràng bên trong mỗi Table.
```

**Đoạn mã render ERD (Mermaid):**
```mermaid
erDiagram
    USER ||--o{ SUBSCRIPTION : has
    USER ||--o{ ENROLLMENT : has
    USER ||--o{ COURSE : creates
    USER ||--o{ PAYMENT : makes
    USER ||--o{ PROGRESS : tracks
    
    COURSE ||--o{ ENROLLMENT : contains
    COURSE ||--o{ VIDEO : has
    COURSE ||--o{ REVENUE_SHARE : generates
    
    PAYMENT ||--|{ REVENUE_SHARE : splits
    
    VIDEO ||--o{ PROGRESS : records

    USER {
        int id PK
        string role "STUDENT, INSTRUCTOR, ADMIN"
        string name
    }
    SUBSCRIPTION {
        int id PK
        int user_id FK
        string type "BASIC, PRO"
    }
    COURSE {
        int id PK
        int instructor_id FK
        string type "BASIC, ADVANCED"
        double price
    }
    ENROLLMENT {
        int id PK
        int user_id FK
        int course_id FK
    }
    VIDEO {
        int id PK
        int course_id FK
        int duration_seconds
    }
    PAYMENT {
        int id PK
        int user_id FK
        double total_amount
    }
    REVENUE_SHARE {
        int id PK
        int payment_id FK
        int course_id FK
        double instructor_amount
        double platform_amount
    }
    PROGRESS {
        int id PK
        int user_id FK
        int video_id FK
        int watched_seconds
    }
```
**Hình ảnh ERD:** Đã được render thành file ảnh và lưu tại `docs/erd_diagram.png`.
