package springbook.user.service;

import springbook.user.dao.UserDao;
import springbook.user.domain.Level;
import springbook.user.domain.User;

import java.util.List;

public class UserService {
    UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    // BASIC → SILVER 승급 기준: 로그인 횟수
    public static final int MIN_LOGCOUNT_FOR_SILVER = 50;
    // SILVER → GOLD 승급 기준: 추천 횟수
    public static final int MIN_RECOMMEND_FOR_GOLD = 30;

    /**
     * 전체 사용자를 조회한 뒤, 각 사용자의 레벨 업그레이드 여부를 판단하고 처리한다.
     */
    public void upgradeLevels() {
        List<User> users = userDao.getAll();
        for (User user : users) {
            if (canUpgradeLevel(user)) {
                upgradeLevel(user);
            }
        }
    }

    /**
     * 해당 사용자가 레벨 업그레이드 조건을 충족하는지 판단한다.
     * - BASIC: 로그인 횟수 50회 이상이면 SILVER로 승급
     * - SILVER: 추천 횟수 30회 이상이면 GOLD로 승급
     * - GOLD: 최고 레벨이므로 승급 불가
     */
    private boolean canUpgradeLevel(User user) {
        Level currentLevel = user.getLevel();
        return switch (currentLevel) {
            case BASIC  -> user.getLogin() >= MIN_LOGCOUNT_FOR_SILVER;
            case SILVER -> user.getRecommend() >= MIN_RECOMMEND_FOR_GOLD;
            case GOLD   -> false;
        };
    }

    /**
     * 사용자의 레벨을 다음 단계로 올리고 DB에 반영한다.
     */
    private void upgradeLevel(User user) {
        user.upgradeLevel();
        userDao.update(user);
    }

    public void add(User user) {
        if (user.getLevel() == null) user.setLevel(Level.BASIC);
        userDao.add(user);
    }
}
