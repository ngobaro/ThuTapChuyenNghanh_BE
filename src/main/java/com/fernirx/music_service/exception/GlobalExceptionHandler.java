package com.fernirx.music_service.exception;


import com.fernirx.music_service.dto.request.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;


@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Xử lý các RuntimeException chung (bao gồm NullPointerException, IllegalArgumentException, v.v.).
     * - Bắt lỗi: RuntimeException và các subclass của nó.
     * - Chức năng: Trả về response với mã lỗi UNCATEGORIZED_EXCEPTION (code 9999), status 400 Bad Request.
     * - Áp dụng: Khi có lỗi runtime không được wrap bằng AppException, ví dụ: chia cho 0, null pointer.
     */
    @ExceptionHandler(value = RuntimeException.class)
    ResponseEntity<ApiResponse<?>> handleRuntimeException(RuntimeException e) {
        ApiResponse<?> apiRespones = new ApiResponse<>();
        apiRespones.setCode(e.getCause().hashCode());
        apiRespones.setMessage(e.getMessage());
        log.error(e.getMessage(), e);
        return ResponseEntity.status(500).body(apiRespones);
    }

    /**
     * Xử lý các AppException tùy chỉnh (lỗi business logic được wrap bằng AppException).
     * - Bắt lỗi: AppException (custom exception của ứng dụng).
     * - Chức năng: Trả về response với mã lỗi cụ thể từ ErrorCode (ví dụ: USER_NOT_FOUND code 1003), status 400 Bad Request.
     * - Áp dụng: Khi throw AppException(ErrorCode) trong service/controller, ví dụ: user không tồn tại.
     */
    @ExceptionHandler(value = AppException.class)
    ResponseEntity<ApiResponse<?>> handleAppException(AppException e) {
//        ErrorCode errorCode = e.getErrorCode();
        ApiResponse<?> apiResponse = new ApiResponse<>();
        apiResponse.setCode(ErrorCode.UNCATEGORIZED_EXCEPTION.getCode());
        apiResponse.setMessage(ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage());
//        apiResponse.setCode(errorCode.getCode());
//        apiResponse.setMessage(errorCode.getMessage());
        return ResponseEntity.badRequest().body(apiResponse);
    }

    /**
     * Xử lý lỗi validation từ @Valid hoặc @Validated (ví dụ: Bean Validation với Hibernate Validator).
     * - Bắt lỗi: MethodArgumentNotValidException (lỗi khi argument không hợp lệ, như @NotNull fail).
     * - Chức năng: Thử map message lỗi thành ErrorCode enum (nếu fail thì fallback UNCATEGORIZED), trả về status 400 Bad Request.
     * - Áp dụng: Khi request body không match annotation validation (ví dụ: username quá ngắn), nhưng logic map enum hiện tại có thể không chính xác (enumKey từ getDefaultMessage() thường là string mô tả, không phải tên enum).
     * - Gợi ý cải thiện: Sử dụng trực tiếp message từ FieldError thay vì valueOf().
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<?>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String enumKey = e.getFieldError().getDefaultMessage();
        ErrorCode errorCode = ErrorCode.UNCATEGORIZED_EXCEPTION;
        try {
            errorCode = ErrorCode.valueOf(enumKey);
        }catch (IllegalArgumentException e1) {
            errorCode = ErrorCode.UNAUTHORIZED;
        }
        ApiResponse<?> apiResponse = new ApiResponse<>();
        apiResponse.setCode(errorCode.getCode());
        apiResponse.setMessage(errorCode.getMessage());
        return ResponseEntity.badRequest().body(apiResponse);
    }

    /**
     * Xử lý tất cả các Exception còn lại (catch-all handler, lá chắn cuối cùng).
     * - Bắt lỗi: Exception.class (bao gồm IOException, SQLException, ParseException, v.v., không match handler cụ thể hơn).
     * - Chức năng: Trả về response với mã UNCATEGORIZED_EXCEPTION (code 9999), append message chi tiết từ exception, status 500 Internal Server Error.
     * - Áp dụng: Khi có lỗi không mong đợi (unhandled), ví dụ: ParseException từ JWT parsing, lỗi DB, hoặc bất kỳ exception không phải Runtime/App/Validation.
     * - Ưu tiên: Chỉ chạy nếu không match handler trên (RuntimeException, AppException, MethodArgumentNotValidException).
     */
    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGenericException(Exception e) {
        ApiResponse<?> apiResponse = new ApiResponse<>();
        apiResponse.setCode(ErrorCode.UNCATEGORIZED_EXCEPTION.getCode());
        apiResponse.setMessage(ErrorCode.UNCATEGORIZED_EXCEPTION
                .getMessage() + ": " + e.getMessage());
        return ResponseEntity.status(500).body(apiResponse);
    }

    @ExceptionHandler(value = AccessDeniedException.class)
    ResponseEntity<ApiResponse<?>> handleAccessDeniedException(AccessDeniedException e) {
       ErrorCode errorCode = ErrorCode.UNAUTHORIZED;
        return ResponseEntity.status(errorCode.getHttpStatusCode()).body(
                ApiResponse.builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build());

    }
}