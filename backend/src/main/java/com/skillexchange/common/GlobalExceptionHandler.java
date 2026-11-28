package com.skillexchange.common;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Một chỗ duy nhất biến exception thành response lỗi dạng Problem Details (RFC 9457, D24).
 *
 * Kế thừa ResponseEntityExceptionHandler: Spring đã viết sẵn cách xử lý các lỗi MVC
 * (sai kiểu tham số, sai phương thức, không có đường dẫn...) thành ProblemDetail;
 * ở đây chỉ sửa lại vài loại và thêm các loại Spring không biết.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Một phần tử của thuộc tính "errors" (D24). */
    record FieldErrorItem(String field, String message) {
    }

    // ---------- 400: dữ liệu sai ----------

    /** @Valid thất bại: thêm "errors": [{field, message}] để frontend hiện lỗi cạnh từng ô. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<FieldErrorItem> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorItem(error.getField(), error.getDefaultMessage()))
                .toList();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ");
        problem.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(problem);
    }

    /**
     * Body là mảng JSON (PUT /api/me/availability, teach-skills, learn-skills): Spring kiểm bằng
     * "method validation" và ném exception khác với trường hợp body là object. Đổi về cùng dạng errors:
     * - lỗi một trường của phần tử thứ i → field "[i].tenTruong" (ví dụ "[0].dayOfWeek");
     * - lỗi cả phần tử (phần tử null) → field "[i]";
     * - lỗi cả danh sách (@Size) → field là tên tham số ("availability", "teachSkills"...).
     */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
                                                                           HttpHeaders headers,
                                                                           HttpStatusCode status,
                                                                           WebRequest request) {
        List<FieldErrorItem> errors = new ArrayList<>();
        for (ParameterValidationResult result : ex.getParameterValidationResults()) {
            Integer index = result.getContainerIndex();
            if (result instanceof ParameterErrors beanErrors) {
                String prefix = index == null ? "" : "[" + index + "].";
                for (FieldError error : beanErrors.getFieldErrors()) {
                    errors.add(new FieldErrorItem(prefix + error.getField(), error.getDefaultMessage()));
                }
            } else {
                String field = index != null ? "[" + index + "]" : result.getMethodParameter().getParameterName();
                result.getResolvableErrors().forEach(error ->
                        errors.add(new FieldErrorItem(field, error.getDefaultMessage())));
            }
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ");
        problem.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(problem);
    }

    /** Lỗi theo trường do Service phát hiện: cùng dạng với lỗi @Valid ở trên. */
    @ExceptionHandler(FieldValidationException.class)
    ResponseEntity<ProblemDetail> handleFieldValidation(FieldValidationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ");
        problem.setProperty("errors", List.of(new FieldErrorItem(ex.getField(), ex.getMessage())));
        return ResponseEntity.badRequest().body(problem);
    }

    /** Yêu cầu sai nhưng không thuộc trường nào (ví dụ link xác thực hỏng): chỉ có "detail". */
    @ExceptionHandler(InvalidRequestException.class)
    ResponseEntity<ProblemDetail> handleInvalidRequest(InvalidRequestException ex) {
        return problem(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /** Body không phải JSON hợp lệ. Không trả lại thông báo của Jackson (có thể lộ cấu trúc class). */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Nội dung JSON không đọc được");
        return ResponseEntity.badRequest().body(problem);
    }

    /** Thiếu tham số truy vấn bắt buộc, ví dụ /api/matches không có type (D38, TK 4.5). */
    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(MissingServletRequestParameterException ex,
                                                                          HttpHeaders headers,
                                                                          HttpStatusCode status,
                                                                          WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Thiếu tham số bắt buộc: " + ex.getParameterName());
        return ResponseEntity.badRequest().body(problem);
    }

    /**
     * Tham số đường dẫn hoặc truy vấn sai kiểu: /api/users/abc, limit=abc, type=FOO (D38).
     * Spring đã trả 400 sẵn, nhưng detail là câu tiếng Anh; ở đây thay bằng câu tiếng Việt có tên tham số.
     */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
                                                        HttpHeaders headers,
                                                        HttpStatusCode status,
                                                        WebRequest request) {
        // Tham số của controller mang tên trong getName(); getPropertyName() dành cho lỗi gán thuộc tính bean.
        String name = ex instanceof MethodArgumentTypeMismatchException argument ? argument.getName() : ex.getPropertyName();
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Tham số " + name + " có giá trị không hợp lệ: " + ex.getValue());
        return ResponseEntity.badRequest().body(problem);
    }

    // ---------- 401 / 403: lỗi bảo mật ----------
    // Đến từ tầng filter (qua ProblemAuthenticationEntryPoint / ProblemAccessDeniedHandler)
    // hoặc ném từ trong service. Phải bắt riêng, nếu không bộ bắt Exception cuối file biến chúng thành 500.

    // Hai lỗi do code của ta ném, message đã là câu cho người dùng đọc.
    // Spring chọn handler có kiểu khớp gần nhất, nên chúng không rơi xuống hai handler chung bên dưới.

    @ExceptionHandler(UnauthorizedException.class)
    ResponseEntity<ProblemDetail> handleUnauthorized(UnauthorizedException ex) {
        return problem(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    ResponseEntity<ProblemDetail> handleForbidden(ForbiddenException ex) {
        return problem(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    // Lỗi do Spring Security sinh ra: message là tiếng Anh nội bộ, thay bằng câu chung.

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ProblemDetail> handleAuthentication(AuthenticationException ex) {
        return problem(HttpStatus.UNAUTHORIZED, "Chưa đăng nhập hoặc phiên đăng nhập đã hết hạn");
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex) {
        return problem(HttpStatus.FORBIDDEN, "Bạn không có quyền thực hiện thao tác này");
    }

    // ---------- 404: không tìm thấy ----------

    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<ProblemDetail> handleNotFound(NotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // ---------- 409: xung đột ----------

    /** Service đã kiểm và biết rõ lý do xung đột: dùng thông báo của nó. */
    @ExceptionHandler(ConflictException.class)
    ResponseEntity<ProblemDetail> handleConflict(ConflictException ex) {
        return problem(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * Khóa lạc quan (@Version, TK 5.1, D90): hai người cùng đổi một dòng, người ghi sau thấy version đã khác nên
     * câu UPDATE ... WHERE version = ? không khớp dòng nào. Lỗi nổ ra lúc Hibernate ghi xuống DB (flush hoặc
     * commit), không phải ở dòng code đổi trạng thái, nên service không tự bắt mà để tới đây.
     *
     * Bắt lớp cha OptimisticLockingFailureException (D113): Spring đổi lỗi của Hibernate thành lớp con
     * ObjectOptimisticLockingFailureException, nhưng đường khác (câu UPDATE tự viết, thư viện khác) có thể ném thẳng
     * lớp cha. Mọi loại "người khác vừa ghi trước" đều ra cùng một 409.
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ProblemDetail> handleOptimisticLock(OptimisticLockingFailureException ex) {
        return problem(HttpStatus.CONFLICT, "Dữ liệu vừa được thay đổi, hãy tải lại");
    }

    // Lưới an toàn cho ràng buộc DB:

    /**
     * Service nên kiểm tra trước để trả thông báo rõ ràng (D24). Nếu vẫn lọt tới đây
     * (ví dụ hai request đăng ký cùng email chạy song song), trả 409 với thông báo chung;
     * tên ràng buộc và câu SQL chỉ ghi vào log.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ProblemDetail> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Vi phạm ràng buộc DB không được service kiểm trước: {}", ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "Dữ liệu xung đột với dữ liệu đã có");
    }

    // ---------- 500: mọi lỗi còn lại ----------

    /** Lỗi không lường trước: stack trace đầy đủ vào log, client chỉ nhận thông báo chung (TC73). */
    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> handleUnexpected(Exception ex) {
        log.error("Lỗi không lường trước", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Đã xảy ra lỗi ở máy chủ, vui lòng thử lại sau");
    }

    private static ResponseEntity<ProblemDetail> problem(HttpStatus status, String detail) {
        return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status, detail));
    }
}
