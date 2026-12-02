package history;

/**
 * 순위 한 줄 (이름과 횟수).
 */
public class RankItem {
    private final String name;
    private final int count;

    public RankItem(String name, int count) {
        this.name = name;
        this.count = count;
    }

    public String getName() {
        return name;
    }

    public int getCount() {
        return count;
    }
}
