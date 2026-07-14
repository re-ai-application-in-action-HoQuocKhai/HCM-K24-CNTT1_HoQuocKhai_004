package refactoring.notification;

import refactoring.model.Student;

public class EmailNotificationService implements NotificationService {
    @Override
    public void sendNotification(Student student) {
        System.out.println("Sending welcome email to student...");
    }
}
