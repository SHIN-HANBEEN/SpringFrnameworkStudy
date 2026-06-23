package springbook.user.dao;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import springbook.user.domain.Level;
import springbook.user.domain.User;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

/**
 * UserDao 통합 테스트 (2장에서 도입, 3장에서 스프링 테스트 컨텍스트로 전환)
 *
 * @RunWith(SpringJUnit4ClassRunner.class)
 *   - JUnit이 테스트를 실행할 때 스프링 테스트 컨텍스트 프레임워크를 사용하도록 한다.
 *   - ApplicationContext를 테스트 메서드 간에 공유(캐싱)하여 성능을 높인다.
 *
 * @ContextConfiguration
 *   - 테스트에 사용할 스프링 설정 파일의 위치를 지정한다.
 *   - 클래스패스 루트(src/main/resources)의 applicationContext.xml을 로드한다.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/applicationContext.xml")
public class UserDaoTest {

  // 스프링 컨텍스트에서 userDao 빈을 자동으로 주입받는다.
  @Autowired
  private UserDao dao;

  // 테스트 픽스처: 각 테스트에서 사용할 사용자 오브젝트
  private User user1;
  private User user2;
  private User user3;

  /**
   * 각 테스트 메서드 실행 전에 공통 픽스처를 초기화한다 (2장에서 도입).
   * - @Before: 모든 @Test 메서드 실행 전에 반드시 호출된다.
   * - 테스트 간의 독립성을 위해 매번 새로운 픽스처를 생성한다.
   */
  @Before
  public void setUp() {
    // 테스트용 사용자 픽스처 - 책에서 사용하는 예시 데이터
    this.user1 = new User("gyumee", "백기선", "springno1", Level.BASIC, 1, 0);
    this.user2 = new User("leegw700", "이길원", "springno2", Level.SILVER, 55, 10);
    this.user3 = new User("bumjin", "박범진", "springno3", Level.GOLD, 100, 40);
  }

  /**
   * add()와 get()의 기능 검증 (1장에서 가장 먼저 작성한 테스트)
   *
   * 테스트 시나리오:
   * 1. 테이블 초기화
   * 2. 사용자 두 명 추가
   * 3. id로 각각 조회하여 저장한 내용과 일치하는지 검증
   */
  @Test
  public void addAndGet() {
    // 테스트 전 테이블을 깨끗하게 비운다
    dao.deleteAll();
    assertThat(dao.getCount(), is(0));

    // 두 명의 사용자를 추가
    dao.add(user1);
    dao.add(user2);
    assertThat(dao.getCount(), is(2));

    // 첫 번째 사용자 조회 및 검증
    User userget1 = dao.get(user1.getId());
    checkSameUser(userget1, user1);

    // 두 번째 사용자 조회 및 검증
    User userget2 = dao.get(user2.getId());
    checkSameUser(userget2, user2);
  }

  /**
   * deleteAll()과 getCount()의 기능 검증 (2장에서 테스트 보완)
   *
   * 테스트 시나리오:
   * 사용자를 한 명씩 추가할 때마다 count가 1씩 증가하는지 확인
   */
  @Test
  public void count() {
    dao.deleteAll();
    assertThat(dao.getCount(), is(0));

    dao.add(user1);
    assertThat(dao.getCount(), is(1));

    dao.add(user2);
    assertThat(dao.getCount(), is(2));

    dao.add(user3);
    assertThat(dao.getCount(), is(3));
  }

  /**
   * getAll()의 기능 검증 (3장에서 추가)
   *
   * 테스트 시나리오:
   * 1. 빈 테이블 → 빈 리스트 반환 확인
   * 2. 사용자를 하나씩 추가하면서 정렬 순서와 개수 검증
   */
  @Test
  public void getAll() {
    dao.deleteAll();

    // 빈 테이블 조회: null이 아닌 빈 리스트를 반환해야 한다
    List<User> users0 = dao.getAll();
    assertThat(users0.size(), is(0));

    // 한 명 추가 후 조회
    dao.add(user1);
    List<User> users1 = dao.getAll();
    assertThat(users1.size(), is(1));
    checkSameUser(user1, users1.get(0));

    // 두 명 추가 후 조회 - id 알파벳 오름차순: bumjin < gyumee
    dao.add(user2);
    List<User> users2 = dao.getAll();
    assertThat(users2.size(), is(2));
    checkSameUser(user1, users2.get(0));
    checkSameUser(user2, users2.get(1));

    // 세 명 추가 후 조회 - id 알파벳 오름차순: bumjin < gyumee < leegw700
    dao.add(user3);
    List<User> users3 = dao.getAll();
    assertThat(users3.size(), is(3));
    checkSameUser(user3, users3.get(0)); // bumjin
    checkSameUser(user1, users3.get(1)); // gyumee
    checkSameUser(user2, users3.get(2)); // leegw700
  }

  /**
   * 존재하지 않는 id로 get() 호출 시 예외 발생 검증 (2장에서 추가)
   *
   * JdbcTemplate은 단건 조회 결과가 없으면
   * EmptyResultDataAccessException을 던진다 (4장 예외 처리 학습).
   */
  @Test(expected = EmptyResultDataAccessException.class)
  public void getUserFailure() {
    dao.deleteAll();
    assertThat(dao.getCount(), is(0));

    // 존재하지 않는 id로 조회 → EmptyResultDataAccessException 발생해야 함
    dao.get("unknown_id");
  }

  /**
   * 중복 id 등록 시 DuplicateUserIdException 발생 검증 (4장에서 추가)
   *
   * 4장에서 학습한 예외 전환(Exception Translation):
   * DB의 SQL 예외 → 스프링 DataAccessException → 커스텀 DuplicateUserIdException
   */
  @Test
  public void duplicateKey() {
    dao.deleteAll();
    dao.add(user1);

    try {
      // 동일한 id로 두 번 추가 → DuplicateUserIdException 발생해야 함
      dao.add(user1);
      fail("DuplicateUserIdException이 발생해야 합니다");
    } catch (DuplicateUserIdException e) {
      // 정상적으로 DuplicateUserIdException이 던져진 경우 테스트 통과
    }
  }

  @Test
  public void update() {
    dao.deleteAll();

    dao.add(user1); // 수정할 사용자
    dao.add(user2); // 수정하지 않을 사용자

    // 픽스처에 들어 있는 정보를 변경해서 수정 메소드를 호출한다.
    user1.setName("오민규");
    user1.setPassword("springno6");
    user1.setLevel(Level.GOLD);
    user1.setLogin(1000);
    user1.setRecommend(999);
    dao.update(user1);

    User user1update = dao.get(user1.getId());
    checkSameUser(user1, user1update);
    User user2same = dao.get(user2.getId());
    checkSameUser(user2, user2same);
  }

  /**
   * User 오브젝트의 모든 필드가 동일한지 비교하는 헬퍼 메서드
   * getAll() 테스트에서 조회 결과의 각 필드를 검증할 때 사용한다.
   */
  private void checkSameUser(User user1, User user2) {
    assertThat(user1.getId(), is(user2.getId()));
    assertThat(user1.getName(), is(user2.getName()));
    assertThat(user1.getPassword(), is(user2.getPassword()));
    assertThat(user1.getLevel(), is(user2.getLevel()));
    assertThat(user1.getLogin(), is(user2.getLogin()));
    assertThat(user1.getRecommend(), is(user2.getRecommend()));
  }
}
