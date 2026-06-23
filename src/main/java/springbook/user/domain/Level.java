package springbook.user.domain;

public enum Level {
    /**
     * 이렇게 만들어진 Level 이늄은 내부에서는 DB에 저장할 int 타입의 값을 갖고 있지만,
     * 겉으로는 Level 타입의 오브젝트이기 때문에 안전하게 사용할 수 있다.
     * user1.setLevel(1000)과 같은 코드는 컴파일러가 타입이 일치하지 않는다는 에러를 내면서 걸러준다.
     */

    GOLD(3, null), SILVER(2, GOLD), BASIC(1, SILVER);

    private final int value;
    private final Level next; // 다음 단계의 레벨 정보를 스스로 갖고 있도록 Level 타입의 next 변수를 추가한다.

    Level(int value, Level next) {
        this.value = value;
        this.next = next;
    }

    // 값을 가져오는 메소드
    public int intValue() {
        return value;
    }

    // 값으로부터 Level 타입 오브젝트를 가져오도록 만든 스태틱 메소드
    public static Level valueOf(int value) {
        return switch (value) {
            case 1 -> BASIC;
            case 2 -> SILVER;
            case 3 -> GOLD;
            default -> throw new AssertionError("Unknown value: " + value);
        };
    }

    // 다음 레벨을 가져오는 함수
    public Level nextLevel() {
        return this.next;
    }
}
