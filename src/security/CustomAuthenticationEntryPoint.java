package security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    // Nơi tập trung xử lý mọi lỗi liên quan đến xác thực (Missing Token, Invalid Token...)
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        
        // Trả về một Format JSON đồng nhất cho toàn hệ thống
        String jsonError = """
            {
                "error": "UNAUTHORIZED",
                "message": "Không tìm thấy token xác thực hoặc token không hợp lệ."
            }
            """;
            
        response.getWriter().write(jsonError);
    }
}
