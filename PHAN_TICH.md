# BT2 - Phần 1: Phân tích logic cập nhật tồn kho

Trong phương thức `updateStock` có **2 lỗi logic** chính (ngoài việc xử lý đúng khi sản phẩm không tồn tại):

## Lỗi 1: Không lưu thay đổi vào cơ sở dữ liệu

Sau `product.setStockQuantity(newStock)`, mã **không gọi** `productRepository.save(product)`.

- Trong bộ nhớ (đối tượng `Product` trong test/mock) số tồn có thể đã đổi.
- Trên database thực tế **không được cập nhật** → lần đọc sau vẫn thấy tồn cũ → overselling, nhập kho không phản ánh.

Đây là vi phạm quy tắc: *mọi thay đổi tồn kho phải được ghi nhận vào cơ sở dữ liệu*.

## Lỗi 2: Kiểu ngoại lệ khi tồn kho âm (và thiếu persist khi lỗi)

Khi `newStock < 0`, mã ném `IllegalStateException`. Về mặt nghiệp vụ đây là **lỗi đầu vào / quy tắc kinh doanh** (trừ quá số có), nên phù hợp hơn với `IllegalArgumentException` để phân biệt với lỗi trạng thái hệ thống.

Quan trọng: trong nhánh lỗi cũng **không được** gọi `save` — test cần `verify(save, never())` để đảm bảo DB không bị ghi sai.

## Các phần xử lý đúng (không phải lỗi)

- `productOpt.isEmpty()` → ném `IllegalArgumentException` với thông báo không tìm thấy sản phẩm: **đúng** quy tắc “sản phẩm phải tồn tại”.
- Công thức `currentStock + quantityChange` và kiểm tra `newStock < 0` về hướng logic là đúng; chỉ cần sửa persist và loại exception.

## Tóm tắt

| # | Lỗi | Hậu quả |
|---|-----|---------|
| 1 | Thiếu `save` | Tồn kho DB không đồng bộ |
| 2 | `IllegalStateException` thay vì `IllegalArgumentException` (tùy contract test) | Phân loại lỗi không nhất quán |

**Sửa:** Gọi `productRepository.save(product)` sau khi cập nhật thành công; dùng `IllegalArgumentException` khi trừ vượt tồn.
