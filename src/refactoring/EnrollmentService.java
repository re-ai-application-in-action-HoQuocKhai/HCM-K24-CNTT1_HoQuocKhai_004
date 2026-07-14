package refactoring;

import refactoring.model.Course;
import refactoring.model.Student;
import refactoring.notification.NotificationService;
import refactoring.payment.PaymentStrategy;
import refactoring.pricing.PricingStrategy;

public class EnrollmentService {

    // Không còn if-else. Các chiến lược được tiêm (inject) vào hàm
    public void enroll(Student student, Course course, 
                       PricingStrategy pricingStrategy, 
                       PaymentStrategy paymentStrategy, 
                       NotificationService notificationService) {
        
        // 1. Tính toán giá tiền linh hoạt dựa theo chiến lược
        double finalFee = pricingStrategy.calculateFee(course.getPrice());

        // 2. Thực hiện thanh toán
        paymentStrategy.processPayment(finalFee);

        // 3. Cấp quyền
        student.addAccess(course.getId());

        // 4. Gửi thông báo
        notificationService.sendNotification(student);
    }
}
