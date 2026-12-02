package data;

import java.util.HashMap;
import java.util.Map;

/**
 * "모델명 -> 값"을 찾는 표의 공통 기능 (추상 클래스, 교안 11장).
 * 출시 연도 표와 업데이트 지원 표가 이 클래스를 상속해서
 * 파일 읽는 방법(load)만 각자 구현한다.
 *
 * @param <V> 표에 저장할 값의 자료형 (출시 연도는 Integer, 업데이트는 UpdateInfo)
 */
public abstract class LookupTable<V> {
    // 전체 이름으로 만든 키
    protected final Map<String, V> byFullName = new HashMap<String, V>();
    // 첫 단어(제조사)를 뗀 이름으로 만든 키. 예: "vivo iQOO 15" -> "iqoo15"
    protected final Map<String, V> byShortName = new HashMap<String, V>();

    /** 파일을 읽어 두 Map을 채운다. 자식 클래스가 구현한다. */
    public abstract void load(String fileName) throws java.io.IOException;

    /** 이미 같은 키가 있으면 덮어쓰지 않는다 (먼저 나온 행 우선). */
    protected void put(String name, V value) {
        String full = ModelKey.of(name);
        if (!byFullName.containsKey(full)) {
            byFullName.put(full, value);
        }
        String shortKey = ModelKey.of(ModelKey.withoutFirstWord(name));
        if (!byShortName.containsKey(shortKey)) {
            byShortName.put(shortKey, value);
        }
    }

    /**
     * 스펙 데이터의 모델명으로 값을 찾는다. 세 단계로 시도한다.
     * 1) 전체 이름끼리  2) 표 쪽 제조사를 뗀 이름  3) 양쪽 모두 제조사를 뗀 이름
     */
    public V find(String modelName) {
        String full = ModelKey.of(modelName);
        if (byFullName.containsKey(full)) {
            return byFullName.get(full);
        }
        if (byShortName.containsKey(full)) {
            return byShortName.get(full);
        }
        String shortKey = ModelKey.of(ModelKey.withoutFirstWord(modelName));
        return byShortName.get(shortKey); // 없으면 null
    }

    public int size() {
        return byFullName.size();
    }
}
