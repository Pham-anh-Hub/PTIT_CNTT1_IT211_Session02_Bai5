# Phân tích

## 1) Thiết kế 3 endpoint cho 3 điều ước

Có thể tách thành 3 API rõ ràng, mỗi API tiêu tốn 1 lượt ước:

- `POST /api/genie/wishes/items`  
  Tạo một vật phẩm may mắn mới.

- `PUT /api/genie/wishes/items/{id}/status`  
  Thay đổi trạng thái của vật phẩm đã có.

- `GET /api/genie/wishes/blessing`  
  Nhận một câu chúc/ngẫu nhiên từ thần đèn.

Cách này dễ hiểu, dễ test bằng Postman, và vẫn đúng tinh thần REST.

## 2) Mã trạng thái HTTP nên dùng

- `200 OK`: điều ước thực hiện thành công
- `201 Created`: tạo mới thành công
- `400 Bad Request`: dữ liệu gửi lên không hợp lệ, thiếu field, sai format
- `403 Forbidden`: điều ước bị cấm theo luật nghiệp vụ, hoặc đã hết lượt ước
- `404 Not Found`: tài nguyên cần sửa không tồn tại
- `204 No Content`: nếu có API xóa ở phiên bản mở rộng sau này

## 3) Lưu lịch sử điều ước

Nên lưu trong bộ nhớ tạm bằng `List` hoặc `CopyOnWriteArrayList`, mỗi bản ghi có:

- thời gian
- endpoint
- nội dung yêu cầu
- trạng thái `SUCCESS` hoặc `REJECTED`
- thông báo chi tiết

Cách này đủ cho bài tập và dễ kiểm thử. Khi lên production thì nên chuyển sang database.

## 4) Cách xử lý lỗi

- Lỗi nghiệp vụ như “hết lượt ước” hoặc “ước giàu có” → `403 Forbidden`
- Lỗi dữ liệu như thiếu `itemName` hoặc `quantity` → `400 Bad Request`
- Lỗi hệ thống như item không tồn tại → `404 Not Found`

Dùng `@ControllerAdvice` để trả lỗi JSON thống nhất.