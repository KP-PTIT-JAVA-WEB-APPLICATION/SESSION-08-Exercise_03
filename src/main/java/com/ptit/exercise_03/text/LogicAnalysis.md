# 📑 BÁO CÁO PHÂN TÍCH VÀ THIẾT KẾ GIẢI PHÁP

## Tính năng: Rút tiền về ngân hàng liên kết (Withdrawal Service)

---

## 1. Bối cảnh & Nghiệp vụ (Context & Business Rules)

Trong hệ thống Ví điện tử (FinTech), luồng rút tiền yêu cầu độ chính xác tuyệt đối về dữ liệu nhằm đảm bảo:

* Tính toàn vẹn dòng tiền.
* Tránh lỗi giao dịch với ATM liên kết.
* Ngăn dữ liệu sai đi vào tầng xử lý nghiệp vụ.
* Giảm rủi ro rollback hoặc phát sinh transaction lỗi.

### Các quy tắc vàng (Hard Rules)

1. **Số tiền tối thiểu:** `>= 50.000 VNĐ`
2. **Định dạng tiền mặt:** Phải là **bội số của 10.000 VNĐ**
3. **Chống lỗi dữ liệu (Data Integrity):**

    * Không được `null`
    * Không âm
    * Không phải dữ liệu rác / sai kiểu

---

## 2. Phân tích Input / Output (I/O Analysis)

| Thành phần          | Chi tiết          | Mô tả                                       |
| ------------------- | ----------------- | ------------------------------------------- |
| **Input**           | `withdrawAmount`  | Kiểu `Long`, nhận từ Request Body           |
| **Output (Hợp lệ)** | `200 OK`          | Chuyển request hợp lệ vào `WithdrawService` |
| **Output (Lỗi)**    | `400 Bad Request` | Trả JSON chứa mã lỗi + thông điệp cụ thể    |

---

## 3. Đề xuất phương án: Custom Annotation

Để đảm bảo:

* Clean Code
* DRY (Don't Repeat Yourself)
* Dễ bảo trì
* Tách biệt trách nhiệm rõ ràng

Giải pháp nên dùng **Jakarta Bean Validation (JSR 380)** thay vì viết nhiều `if-else` thủ công trong Controller.

---

## 4. Tại sao chọn Custom Annotation?

### Separation of Concerns

Logic validate không nằm trong Controller, Service hay Repository mà nằm riêng trong Validator.

### Reusable

Có thể tái sử dụng cho nạp tiền, chuyển khoản, thanh toán hóa đơn hoặc rút tiền ATM.

### Easy Maintenance

Nếu sau này ATM chỉ cho rút bội số `50.000`, chỉ cần sửa tại một nơi duy nhất.

---

## 5. Thiết kế Validation Workflow

```mermaid
graph TD
    A[Bắt đầu Validation] --> B{Dữ liệu Null?}
    B -- Có --> C[Bỏ qua - @NotNull xử lý]
    B -- Không --> D{Giá trị < 50.000?}
    D -- Có --> E[Trả lỗi @Min]
    D -- Không --> F{Chia hết cho 10.000?}
    F -- Không --> G[Trả lỗi @MultipleOfTenThousand]
    F -- Có --> H[Hợp lệ -> Controller]
```

---

## 6. Mã giả (Pseudocode)

FUNCTION isValid(value, context):
IF value IS NULL:
RETURN TRUE

    IF value MOD 10000 == 0:
        RETURN TRUE
    ELSE:
        RETURN FALSE
END FUNCTION

---

## 7. Thiết kế DTO

```java
public class WithdrawRequest {

    @NotNull(message = "Số tiền không được để trống")
    @Min(value = 50000, message = "Số tiền tối thiểu là 50.000 VNĐ")
    @MultipleOfTenThousand
    private Long withdrawAmount;
}
```

---

## 8. Controller sau khi áp dụng

```java
@PostMapping("/withdraw")
public ResponseEntity<?> withdraw(@Valid @RequestBody WithdrawRequest request) {
    withdrawService.process(request);
    return ResponseEntity.ok("Rút tiền thành công");
}
```

---

## 9. Bộ lọc 3 tầng bảo vệ API

1. **@NotNull**: Chặn dữ liệu trống.
2. **@Min**: Chặn số âm hoặc không đủ hạn mức.
3. **@Custom Annotation**: Chặn số tiền ATM không thể xử lý.

---

## 10. Ví dụ Request / Response

### Request lỗi

```json
{
  "withdrawAmount": 55000
}
```

### Response

```json
{
  "status": 400,
  "error": "Số tiền phải là bội số của 10.000 VNĐ"
}
```

---

## 11. Kết luận thiết kế

Giải pháp tạo ra cổng kiểm tra dữ liệu chắc chắn trước khi request chạm vào business logic.

### Lợi ích lớn nhất

* Code sạch
* Dễ mở rộng
* Giảm bug production
* Controller ngắn gọn
* Validate tập trung
* Chuẩn enterprise backend design

---

## 12. Hướng mở rộng tương lai

* Hạn mức rút tối đa / ngày
* Kiểm tra số dư khả dụng
* Giới hạn số lần rút trong ngày
* OTP xác thực trước khi rút
* Chống spam request

---

## 13. Phụ lục triển khai kỹ thuật

@interface MultipleOfTenThousand
implements ConstraintValidator<MultipleOfTenThousand, Long>

---

# Tổng kết

> Validate dữ liệu ngay tại cổng vào. Business xử lý nghiệp vụ. Controller chỉ điều hướng request.
