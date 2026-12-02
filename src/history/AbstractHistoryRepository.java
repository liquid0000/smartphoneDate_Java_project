package history;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

/**
 * 비교 기록 저장소의 공통 부모 (추상 클래스, 교안 11장).
 *
 * 순위 계산(세기, 정렬)은 저장 위치와 상관없이 똑같으므로 여기서 한 번만 구현한다.
 * 자식 클래스는 "기록을 어디에 쓰고 어디서 읽는지"만 구현한다.
 *   - CsvHistoryRepository   : CSV 파일 (내 컴퓨터에서 실행할 때)
 *   - MongoHistoryRepository : MongoDB Atlas (배포했을 때)
 */
public abstract class AbstractHistoryRepository implements HistoryRepository {

    /** 기록 전체를 [시각, 기기A, 기기B] 배열 목록으로 읽는다. 자식 클래스가 구현한다. */
    protected abstract List<String[]> readRows();

    @Override
    public List<RankItem> topPhones(int limit) {
        Map<String, Integer> counts = new HashMap<String, Integer>();
        for (String[] row : readRows()) {
            increase(counts, row[1]);
            increase(counts, row[2]);
        }
        return toRanking(counts, limit);
    }

    @Override
    public List<RankItem> topPairs(int limit) {
        Map<String, Integer> counts = new HashMap<String, Integer>();
        for (String[] row : readRows()) {
            // A-B와 B-A를 같은 조합으로 보기 위해 이름 순서를 맞춘다
            String a = row[1];
            String b = row[2];
            String pair = a.compareTo(b) <= 0 ? a + " vs " + b : b + " vs " + a;
            increase(counts, pair);
        }
        return toRanking(counts, limit);
    }

    @Override
    public int totalCount() {
        return readRows().size();
    }

    /**
     * 기록에 남길 현재 시각 (한국 시간).
     * 배포 서버는 보통 세계 표준시(UTC)로 동작하므로 시간대를 직접 정해 둔다.
     */
    protected String now() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        format.setTimeZone(TimeZone.getTimeZone("Asia/Seoul"));
        return format.format(new Date());
    }

    // ===== 도우미 메서드 =====

    private void increase(Map<String, Integer> counts, String key) {
        Integer old = counts.get(key);
        counts.put(key, old == null ? 1 : old + 1);
    }

    /** Map의 내용을 횟수가 많은 순으로 정렬해 상위 limit개만 돌려준다. */
    private List<RankItem> toRanking(Map<String, Integer> counts, int limit) {
        List<RankItem> list = new ArrayList<RankItem>();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            list.add(new RankItem(e.getKey(), e.getValue()));
        }
        Collections.sort(list, new Comparator<RankItem>() {
            @Override
            public int compare(RankItem a, RankItem b) {
                if (a.getCount() != b.getCount()) {
                    return b.getCount() - a.getCount(); // 횟수 내림차순
                }
                return a.getName().compareTo(b.getName()); // 같으면 이름순
            }
        });
        return list.size() > limit ? new ArrayList<RankItem>(list.subList(0, limit)) : list;
    }
}
