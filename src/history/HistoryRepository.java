package history;

import java.util.List;

/**
 * 비교 기록을 저장하고 집계하는 방법을 정해 둔 인터페이스 (교안 11장).
 * 지금은 CSV 파일에 저장하는 CsvHistoryRepository를 쓰고,
 * 배포할 때 MongoDB에 저장하는 클래스를 추가해도 나머지 코드는 바꾸지 않는다.
 */
public interface HistoryRepository {

    /** 비교 한 번을 기록한다 */
    void add(String phoneA, String phoneB);

    /** 많이 조회된 기기 순위 (상위 limit개) */
    List<RankItem> topPhones(int limit);

    /** 많이 비교된 기기 조합 순위 (상위 limit개) */
    List<RankItem> topPairs(int limit);

    /** 지금까지 기록된 비교 횟수 */
    int totalCount();
}
