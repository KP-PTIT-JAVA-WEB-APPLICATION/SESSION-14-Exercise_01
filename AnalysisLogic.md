# [Bài tập] Thanh toán đơn hàng (E-commerce Payment)

## Phân tích logic

Khi thực thi method `processPayment()`:

```java id="fhk79o"
public void processPayment(Long orderId, Long walletId, double totalAmount) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    try {
        // 1. Cập nhật trạng thái đơn hàng
        Order order = session.get(Order.class, orderId);
        order.setStatus("PAID");
        session.update(order);

        // Giả lập lỗi hệ thống bất ngờ
        if (true) throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");

        // 2. Trừ tiền trong ví khách hàng
        Wallet wallet = session.get(Wallet.class, walletId);
        wallet.setBalance(wallet.getBalance() - totalAmount);
        session.update(wallet);

    } catch (Exception e) {
        System.out.println("Lỗi hệ thống: " + e.getMessage());
    } finally {
        session.close();
    }
}
```

### Trace code

1. Hệ thống mở `Session`
2. Lấy `Order` theo `orderId`
3. Đổi trạng thái Order thành `"PAID"`
4. Gọi `session.update(order)`
5. Hệ thống phát sinh Exception trước khi trừ tiền ví
6. Chương trình nhảy vào `catch`
7. `Session` được đóng ở `finally`

Do không sử dụng Transaction nên khi Session flush dữ liệu, trạng thái Order có thể đã được cập nhật xuống Database dù Wallet chưa bị trừ tiền.

Kết quả:

- Order chuyển sang trạng thái `"PAID"`
- Wallet vẫn còn nguyên số dư
- Dữ liệu bị mất tính nhất quán

---

## Những lệnh Transaction còn thiếu

### 1. Thiếu bắt đầu Transaction

```java id="ycw43t"
Transaction tx = session.beginTransaction();
```

Dùng để bắt đầu Transaction.

---

### 2. Thiếu commit()

```java id="j06glk"
tx.commit();
```

Dùng để xác nhận toàn bộ thay đổi và ghi xuống Database.

---

### 3. Thiếu rollback()

```java id="vst5df"
tx.rollback();
```

Dùng để hoàn tác dữ liệu khi xảy ra lỗi.

---

## Kết luận

Hai thao tác:

- Cập nhật trạng thái Order
- Trừ tiền Wallet

phải nằm trong cùng một Transaction.

Nếu xảy ra lỗi giữa chừng mà không có rollback thì dữ liệu sẽ bị sai lệch vì chỉ một phần thao tác được lưu xuống Database.