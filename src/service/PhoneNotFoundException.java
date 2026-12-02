package service;

/**
 * 요청한 스마트폰을 찾지 못했을 때 발생시키는 예외 (사용자 정의 예외, 교안 13장).
 * RuntimeException을 상속했으므로 메서드에 throws를 적지 않아도 된다.
 */
public class PhoneNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public PhoneNotFoundException(String message) {
        super(message);
    }
}
