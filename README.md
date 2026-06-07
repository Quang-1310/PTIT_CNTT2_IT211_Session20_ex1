Phân tích sự khác biệt cốt lõi giữa Access Token và Refresh Token
Mục đích sử dụng:
Access Token:Được đính kèm vào Header trong mỗi Request để minh chứng quyền hạn và xác thực nhân sự khi truy cập các API nghiệp vụ bị bảo vệ.
Refresh Token: Không dùng để gọi API nghiệp vụ. Chỉ dùng duy nhất một lần tại Endpoint /api/auth/refresh nhằm yêu cầu hệ thống cấp phát một cặp Access Token mới khi mã cũ hết hạn.

Vòng đời:
Access Token:Ngắn (Thường từ 15 phút đến 30 phút) nhằm giảm thiểu tối đa cửa sổ tấn công của hacker nếu mã token bị đánh cắp hành trình. 
Refresh Token: Dài (Thường từ 7 ngày đến 30 ngày) để duy trì phiên đăng nhập lâu dài cho nhân viên mà không bắt họ phải nhập lại mật khẩu liên tục.

Cơ chế lưu trữ an toàn phía Client:
Access Token:Nên được lưu trữ trong bộ nhớ tạm thời của ứng dụng (Application Memory / Variable) hoặc SessionStorage. Tuyệt đối không lưu tại LocalStorage để tránh tấn công XSS (Cross-Site Scripting).
Refresh Token: Bắt buộc phải được lưu trữ trong HttpOnly Cookie với các cờ bảo mật nâng cao (Secure, SameSite=Strict). Cơ chế này giúp chặn hoàn toàn các đoạn mã JavaScript độc hại truy cập vào token, phòng chống tấn công XSS hiệu quả.