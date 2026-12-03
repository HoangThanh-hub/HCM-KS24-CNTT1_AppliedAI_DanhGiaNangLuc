-- Dữ liệu mẫu. Khi chấm, bộ chấm dùng bộ dữ liệu khác cùng cấu trúc.
-- Ngày giờ tính tương đối so với lúc ứng dụng khởi động (DATEADD ... CURRENT_DATE).
INSERT INTO articles (title, category, content) VALUES
  ('Đổi mật khẩu tài khoản', 'ACCOUNT', 'Vào Cài đặt > Bảo mật > Đổi mật khẩu. Mật khẩu tối thiểu 8 ký tự.'),
  ('Khôi phục tài khoản bị khoá', 'ACCOUNT', 'Sau 5 lần sai mật khẩu, tài khoản bị khoá 30 phút. Dùng ''Quên mật khẩu'' để mở khoá ngay.'),
  ('Hoàn tiền khi bị trừ tiền hai lần', 'BILLING', 'Gửi mã giao dịch, bộ phận thanh toán hoàn tiền trong 3–5 ngày làm việc.'),
  ('Ứng dụng bị treo khi mở', 'TECHNICAL', 'Xoá bộ nhớ đệm, cập nhật phiên bản mới nhất, khởi động lại thiết bị.'),
  ('Theo dõi đơn hàng', 'SHIPPING', 'Mã vận đơn có trong email xác nhận. Tra cứu tại trang Đơn hàng của tôi.');

INSERT INTO tickets (customer_email, subject, body, category, priority, status, assignee, created_at, resolved_at) VALUES
  ('an.nguyen@example.com', 'Không đăng nhập được', 'Tôi nhập đúng mật khẩu nhưng báo sai.', 'ACCOUNT', 'HIGH', 'OPEN', NULL, DATEADD(HOUR, -30, LOCALTIMESTAMP), NULL),
  ('binh.tran@example.com', 'Bị trừ tiền 2 lần', 'Đơn hàng #A12 bị trừ tiền hai lần.', 'BILLING', 'URGENT', 'IN_PROGRESS', 'cs1@helpdesk.vn', DATEADD(HOUR, -6, LOCALTIMESTAMP), NULL),
  ('cuong.le@example.com', 'Giao hàng chậm', 'Đơn #B07 quá hẹn 3 ngày.', 'SHIPPING', 'MEDIUM', 'RESOLVED', 'cs2@helpdesk.vn', DATEADD(HOUR, -80, LOCALTIMESTAMP), DATEADD(HOUR, -20, LOCALTIMESTAMP)),
  ('dung.pham@example.com', 'App bị treo', 'Mở app là bị treo trên Android 14.', 'TECHNICAL', 'LOW', 'OPEN', NULL, DATEADD(HOUR, -2, LOCALTIMESTAMP), NULL);
