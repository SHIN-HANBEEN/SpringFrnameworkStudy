package springbook.user.dao;

/**
 * 이미 존재하는 사용자 id로 등록을 시도할 때 발생하는 예외 (4장에서 도입)
 *
 * 4장 예외 처리 전략:
 * - 체크 예외(checked exception) 대신 언체크 예외(unchecked exception)로 선언
 * - DataAccessException 계층의 DuplicateKeyException을 감싸서 DAO 클라이언트에 의미 있는 예외를 전달
 * - 호출하는 쪽에서 복구 로직이 필요할 때만 잡아서 처리하도록 설계
 */
public class DuplicateUserIdException extends RuntimeException {

  /**
   * 원인 예외(cause)를 받아 생성 - 예외 체이닝으로 근본 원인을 보존한다.
   */
  public DuplicateUserIdException(Throwable cause) {
    super(cause);
  }
}
