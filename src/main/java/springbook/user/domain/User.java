package springbook.user.domain;

/**
 * 사용자 정보를 담는 도메인 오브젝트 (1장에서 도입)
 * - 1장: id, name, password 필드로 시작
 * - 5장에서 level, login, recommend 필드가 추가될 예정
 */
public class User {

  // 사용자 식별자 (DB primary key)
  private String id;

  // 사용자 이름
  private String name;

  // 사용자 비밀번호
  private String password;

  // 사용자 레벨
  Level level;

  // 로그인 횟수
  int login;

  // 추천 횟수
  int recommend;

  /**
   * 기본 생성자 - 스프링 빈 또는 RowMapper에서 리플렉션으로 생성할 때 필요
   */
  public User() {
  }

  /**
   * 전체 필드 초기화 생성자 - 테스트 픽스처 생성 시 편의를 위해 제공
   */
  public User(String id, String name, String password, Level level, int login, int recommend) {
    this.id = id;
    this.name = name;
    this.password = password;
    this.level = level;
    this.login = login;
    this.recommend = recommend;
  }

  public void upgradeLevel() {
    Level nextLevel = this.level.nextLevel();
    if (nextLevel == null) {
      throw new IllegalStateException(this.level + "은 업그레이드가 불가능합니다");
    }
    else {
      this.level = nextLevel;
    }
  }

  public Level getLevel() {
    return level;
  }

  public void setLevel(Level level) {
    this.level = level;
  }

  public int getLogin() {
    return login;
  }

  public void setLogin(int login) {
    this.login = login;
  }

  public int getRecommend() {
    return recommend;
  }

  public void setRecommend(int recommend) {
    this.recommend = recommend;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
