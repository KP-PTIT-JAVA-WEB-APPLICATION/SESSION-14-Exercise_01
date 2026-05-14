import org.hibernate.Session;
import org.hibernate.Transaction;

public class PaymentService {

    public void processPayment(Long orderId, Long walletId, double totalAmount) {

        Session session = HibernateUtils
                .getSessionFactory()
                .openSession();

        Transaction tx = null;

        try {

            // Bắt đầu Transaction
            tx = session.beginTransaction();

            // 1. Cập nhật trạng thái đơn hàng
            Order order = session.get(Order.class, orderId);
            order.setStatus("PAID");
            session.update(order);

            // 2. Trừ tiền trong ví khách hàng
            Wallet wallet = session.get(Wallet.class, walletId);

            // Kiểm tra số dư
            if (wallet.getBalance() < totalAmount) {
                throw new RuntimeException("Ví không đủ tiền!");
            }

            wallet.setBalance(wallet.getBalance() - totalAmount);
            session.update(wallet);

            // Xác nhận Transaction
            tx.commit();

            System.out.println("Thanh toán thành công!");

        } catch (Exception e) {

            // Hoàn tác nếu có lỗi
            if (tx != null) {
                tx.rollback();
            }

            System.out.println("Lỗi hệ thống: " + e.getMessage());

        } finally {

            // Đóng Session
            session.close();
        }
    }
}