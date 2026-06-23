package springbook.user.dao;

import springbook.user.domain.User;

import java.util.List;

/**
 * 사용자 데이터 접근 오브젝트 인터페이스 (1장 후반부에 도입)
 *
 * 1장에서 처음에는 클래스로 시작했지만, 관심사 분리와 DI 원칙에 따라
 * 인터페이스로 추출하여 구현체(UserDaoJdbc)와 분리한 최종 형태.
 * 이를 통해 클라이언트(테스트, 서비스)는 구현 기술에 의존하지 않는다.
 */
public interface UserDao {

  /**
   * 새로운 사용자를 DB에 추가한다.
   * 이미 동일한 id가 존재하면 DuplicateUserIdException을 던진다.
   */
  void add(User user);

  /**
   * id에 해당하는 사용자 정보를 DB에서 조회한다.
   * 해당 id의 사용자가 없으면 EmptyResultDataAccessException을 던진다.
   */
  User get(String id);

  /**
   * DB에 저장된 모든 사용자 정보를 id 오름차순으로 조회한다.
   * 등록된 사용자가 없으면 빈 리스트를 반환한다.
   */
  List<User> getAll();

  /**
   * DB의 모든 사용자 정보를 삭제한다.
   * 주로 테스트 픽스처 초기화에 사용한다.
   */
  void deleteAll();

  /**
   * DB에 저장된 사용자 수를 반환한다.
   */
  int getCount();

  public void update(User user);
}
