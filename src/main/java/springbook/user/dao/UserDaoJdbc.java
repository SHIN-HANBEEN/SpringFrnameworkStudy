package springbook.user.dao;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import springbook.user.domain.Level;
import springbook.user.domain.User;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * JdbcTemplate을 이용한 UserDao 구현체 (3장 최종 형태 + 4장 예외 처리 적용)
 *
 * 각 장에서의 진화 과정:
 * 1장: JDBC API 직접 사용 (Connection, PreparedStatement, ResultSet 직접 관리)
 * 2장: 테스트를 통해 검증 가능한 구조로 리팩터링
 * 3장: 템플릿/콜백 패턴 → 최종적으로 JdbcTemplate 도입으로 중복 제거
 * 4장: DuplicateKeyException → DuplicateUserIdException 변환으로 예외 추상화
 */
public class UserDaoJdbc implements UserDao {

  // JdbcTemplate: DB 커넥션 획득, PreparedStatement 생성, 예외 변환을 모두 대신 처리해준다.
  private JdbcTemplate jdbcTemplate;

  /**
   * ResultSet의 한 행(row)을 User 오브젝트로 변환하는 RowMapper.
   * 여러 메서드에서 공통으로 재사용하기 위해 인스턴스 변수로 분리한다 (3장 리팩터링).
   */
  private RowMapper<User> userMapper = new RowMapper<User>() {
    @Override
    public User mapRow(ResultSet rs, int rowNum) throws SQLException {
      // ResultSet의 컬럼 값을 User 프로퍼티에 매핑
      User user = new User();
      user.setId(rs.getString("id"));
      user.setName(rs.getString("name"));
      user.setPassword(rs.getString("password"));
      user.setLevel(Level.valueOf(rs.getInt("level"))); // DB에 저장되어 있는 int 값을 Level enum 값으로 변환
      user.setLogin(rs.getInt("login"));
      user.setRecommend(rs.getInt("recommend"));
      return user;
    }
  };

  /**
   * DataSource DI 세터 - XML 빈 설정에서 dataSource 프로퍼티를 주입받는다.
   * JdbcTemplate은 DataSource를 받아 내부적으로 커넥션을 관리한다.
   */
  public void setDataSource(DataSource dataSource) {
    this.jdbcTemplate = new JdbcTemplate(dataSource);
  }

  /**
   * 사용자 추가 - SQL INSERT 실행.
   * PK 중복 시 스프링의 DuplicateKeyException을 잡아 의미 있는 커스텀 예외로 변환한다 (4장).
   */
  @Override
  public void add(User user) {
    try {
      jdbcTemplate.update(
        "insert into users(id, name, password, level, login, recommend) " +
                "values(?, ?, ?, ?, ?, ?)",
        user.getId(), user.getName(), user.getPassword(), user.getLevel().intValue(), // Level enum 오브젝트를 DB 저장하기 위해 int 값으로 변환
              user.getLogin(), user.getRecommend()
      );
    } catch (DuplicateKeyException e) {
      // 스프링 DataAccessException 계층의 DuplicateKeyException을
      // 이 DAO 계층의 의미 있는 예외로 변환하여 던진다.
      throw new DuplicateUserIdException(e);
    }
  }

  /**
   * id로 사용자 단건 조회.
   * 결과가 없으면 JdbcTemplate이 EmptyResultDataAccessException을 던진다.
   */
  @Override
  public User get(String id) {
    return jdbcTemplate.queryForObject(
      "select * from users where id = ?",
      userMapper,
      id
    );
  }

  /**
   * 전체 사용자 목록 조회 - id 오름차순 정렬.
   * 결과가 없으면 빈 리스트를 반환한다 (null 반환 없음).
   */
  @Override
  public List<User> getAll() {
    return jdbcTemplate.query(
      "select * from users order by id",
      userMapper
    );
  }

  /**
   * 전체 사용자 삭제 - 주로 테스트 픽스처 초기화에 사용.
   */
  @Override
  public void deleteAll() {
    jdbcTemplate.update("delete from users");
  }

  /**
   * 전체 사용자 수 조회.
   */
  @Override
  public int getCount() {
    return jdbcTemplate.queryForObject("select count(*) from users", Integer.class);
  }

  @Override
  public void update(User user) {
    this.jdbcTemplate.update(
            "update users set name = ?, password = ?, level = ?, login = ?, " +
                    "recommend = ? where id = ? ", user.getName(), user.getPassword(),
            user.getLevel().intValue(), user.getLogin(), user.getRecommend(),
            user.getId()
    );
  }
}
