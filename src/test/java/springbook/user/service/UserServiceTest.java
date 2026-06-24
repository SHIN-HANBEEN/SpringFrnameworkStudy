package springbook.user.service;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import springbook.user.dao.UserDao;
import springbook.user.domain.Level;
import springbook.user.domain.User;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static springbook.user.service.UserService.MIN_LOGCOUNT_FOR_SILVER;
import static springbook.user.service.UserService.MIN_RECOMMEND_FOR_GOLD;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/applicationContext.xml")
public class UserServiceTest {
    @Autowired
    UserService userService;

    @Autowired
    UserDao userDao;

    List<User> users; // 테스트 픽스처

    // 유저 레벨업 테스트 방법에 대해서 생각해보자.
    // 적어도 가능한 모든 조건을 하나씩은 테스트 해봐야 한다.
    // 그래서 테스트 픽스처의 개수가 많이 필요해졌고, 리스트로 픽스처를 등록해서 사용해보자
    @Before
    public void setUp() {
        users = Arrays.asList(
                new User("bumjin", "박범진", "p1", Level.BASIC, MIN_LOGCOUNT_FOR_SILVER-1, 0),
                new User("joytouch", "강명성", "p2", Level.BASIC, MIN_LOGCOUNT_FOR_SILVER, 0),
                new User("erwins", "신승한", "p3", Level.SILVER, 60, MIN_RECOMMEND_FOR_GOLD-1),
                new User("madnite1", "이상호", "p4", Level.SILVER, 60, MIN_RECOMMEND_FOR_GOLD),
                new User("green", "오민규", "p5", Level.GOLD, 100, Integer.MAX_VALUE)
        );
    }

    @Test
    public void upgradeLevels() {
        userDao.deleteAll();
        for(User user : users) {
            userDao.add(user);
        }

        userService.upgradeLevels();

        checkLevel(users.getFirst(), false); // 각 사용자별로 업그레이드 후의 예상 레벨을 검증해준다.
        checkLevel(users.get(1), true); // 각 사용자별로 업그레이드 후의 예상 레벨을 검증해준다.
        checkLevel(users.get(2), false); // 각 사용자별로 업그레이드 후의 예상 레벨을 검증해준다.
        checkLevel(users.get(3), true); // 각 사용자별로 업그레이드 후의 예상 레벨을 검증해준다.
        checkLevel(users.get(4), false); // 각 사용자별로 업그레이드 후의 예상 레벨을 검증해준다.
    }

    @Test
    public void add() {
        // 사용자를 추가할 때 레벨을 기본적으로 설정해야할 것으로 보이는데,
        // UserDao 는 DB 삽입에 대한 관심만 가져가고
        // 비즈니스적인 관점은 UserService 에서만 가져가도록 작성하는 것이다.
        // 테스트는 레벨을 설정되어서 넘어온 UserDao 와 그렇지 않은 UserDao 를
        // 모두 DB에 넣어주고, 넣은 값이 잘 들어 있는지 다시 조회해와서
        // Assert 를 해주면 될 듯 하다.
        userDao.deleteAll();

        User userWithLevel = users.get(4); //GOLD 레벨
        User userWithoutLevel = users.get(0);
        userWithoutLevel.setLevel(null);

        userService.add(userWithLevel);
        userService.add(userWithoutLevel);

        User userWithLevelRead = userDao.get(userWithLevel.getId());
        User userWithoutLevelRead = userDao.get(userWithoutLevel.getId());

        assertThat(userWithLevelRead.getLevel(), is(userWithLevel.getLevel()));
        assertThat(userWithoutLevelRead.getLevel(), is(Level.BASIC));
    }

    // 어느 레벨로 바뀔 것인가가 아니라, 다음 레벨로 업그레이드될 것인가 아닌가를 지정한다.
    private void checkLevel(User user, boolean upgraded) {
        User userUpdate = userDao.get(user.getId());
        if (upgraded) {
            assertThat(userUpdate.getLevel(), is(user.getLevel().nextLevel()));
        } else {
            assertThat(userUpdate.getLevel(), is(user.getLevel()));
        }

    }
}
