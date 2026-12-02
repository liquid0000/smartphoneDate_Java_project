package service;

import data.PhoneRepository;
import model.Phone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * 선택창과 검색창에 필요한 목록을 만드는 클래스.
 * 웹 화면과 상관없이 "어떤 폰을 보여줄지"만 결정한다.
 */
public class PhoneService {
    /** 출시 연도를 모르는 기기를 고를 때 쓰는 값 */
    public static final String UNKNOWN_YEAR = "unknown";
    /** 검색 결과 최대 개수 */
    public static final int SEARCH_LIMIT = 50;

    private final PhoneRepository repository;
    // 한글 검색어 -> 영어 모델명 단어
    private final Map<String, String> koreanWords = new LinkedHashMap<String, String>();

    public PhoneService(PhoneRepository repository) {
        this.repository = repository;
        koreanWords.put("갤럭시", "galaxy");
        koreanWords.put("아이폰", "iphone");
        koreanWords.put("픽셀", "pixel");
        koreanWords.put("삼성", "samsung");
        koreanWords.put("애플", "apple");
        koreanWords.put("구글", "google");
        koreanWords.put("샤오미", "xiaomi");
        koreanWords.put("레드미", "redmi");
        koreanWords.put("포코", "poco");
        koreanWords.put("원플러스", "oneplus");
        koreanWords.put("모토로라", "motorola");
        koreanWords.put("낫싱", "nothing");
        koreanWords.put("울트라", "ultra");
        koreanWords.put("플러스", "plus");
        koreanWords.put("프로", "pro");
        koreanWords.put("맥스", "max");
        koreanWords.put("미니", "mini");
        koreanWords.put("폴드", "fold");
        koreanWords.put("플립", "flip");
        koreanWords.put("엣지", "edge");
        koreanWords.put("에어", "air");
    }

    // ===== 선택창 1단계: 운영체제 =====

    /** 데이터에 있는 운영체제 목록 (중복 없이 정렬) */
    public List<String> getOsList() {
        TreeSet<String> set = new TreeSet<String>();
        for (Phone p : repository.findAll()) {
            if (p.getOs() != null) {
                set.add(p.getOs());
            }
        }
        return new ArrayList<String>(set);
    }

    // ===== 선택창 2단계: 제조사 (안드로이드만) =====

    /** 운영체제에 해당하는 제조사 목록. key는 소문자 이름, value는 화면 표시 이름 */
    public Map<String, String> getBrands(String os) {
        TreeMap<String, String> brands = new TreeMap<String, String>();
        for (Phone p : repository.findAll()) {
            if (matchOs(p, os)) {
                brands.put(p.getBrand(), p.getBrandName());
            }
        }
        return brands;
    }

    // ===== 선택창 3단계: 출시 연도 =====

    /**
     * 조건에 맞는 출시 연도 목록. 최신 연도부터 나열하고,
     * 연도를 모르는 기기가 있으면 맨 마지막에 UNKNOWN_YEAR를 붙인다.
     */
    public List<String> getYears(String os, String brand) {
        TreeSet<Integer> years = new TreeSet<Integer>(Collections.reverseOrder());
        boolean hasUnknown = false;
        for (Phone p : repository.findAll()) {
            if (matchOs(p, os) && matchBrand(p, brand)) {
                if (p.getReleaseYear() == null) {
                    hasUnknown = true;
                } else {
                    years.add(p.getReleaseYear());
                }
            }
        }
        List<String> result = new ArrayList<String>();
        for (Integer y : years) {
            result.add(String.valueOf(y));
        }
        if (hasUnknown) {
            result.add(UNKNOWN_YEAR);
        }
        return result;
    }

    // ===== 선택창 4단계: 모델 =====

    /** 운영체제, 제조사, 출시 연도 조건에 모두 맞는 기기 목록 (모델명 순) */
    public List<Phone> getModels(String os, String brand, String year) {
        List<Phone> result = new ArrayList<Phone>();
        for (Phone p : repository.findAll()) {
            if (matchOs(p, os) && matchBrand(p, brand) && matchYear(p, year)) {
                result.add(p);
            }
        }
        sortByName(result);
        return result;
    }

    // ===== 검색창 =====

    /**
     * 모델명에 검색어가 들어 있는 기기를 찾는다 (SQL의 LIKE '%검색어%'와 같은 역할).
     * 대소문자와 공백을 무시하므로 "galaxy s2", "Galaxy S2", "갤럭시s2"가 모두
     * Galaxy S20 ~ S25를 찾는다.
     */
    public List<Phone> search(String query) {
        List<Phone> result = new ArrayList<Phone>();
        String q = normalize(toEnglish(query));
        if (q.isEmpty()) {
            return result;
        }
        for (Phone p : repository.findAll()) {
            if (normalize(p.getModel()).contains(q)) {
                result.add(p);
            }
        }
        sortByName(result);
        if (result.size() > SEARCH_LIMIT) {
            return new ArrayList<Phone>(result.subList(0, SEARCH_LIMIT));
        }
        return result;
    }

    /** 번호로 기기를 찾는다. 없으면 PhoneNotFoundException 발생 */
    public Phone getPhone(int id) {
        Phone p = repository.findById(id);
        if (p == null) {
            throw new PhoneNotFoundException(id + "번 스마트폰을 찾을 수 없습니다.");
        }
        return p;
    }

    // ===== 조건 검사 도우미 =====

    private boolean matchOs(Phone p, String os) {
        return os == null || os.isEmpty() || os.equalsIgnoreCase(p.getOs());
    }

    private boolean matchBrand(Phone p, String brand) {
        return brand == null || brand.isEmpty() || brand.equals(p.getBrand());
    }

    private boolean matchYear(Phone p, String year) {
        if (year == null || year.isEmpty()) {
            return true;
        }
        if (year.equals(UNKNOWN_YEAR)) {
            return p.getReleaseYear() == null;
        }
        return p.getReleaseYear() != null && year.equals(String.valueOf(p.getReleaseYear()));
    }

    /** 한글 검색어를 영어로 바꾼다. "갤럭시 s25 울트라" -> "galaxy s25 ultra" */
    private String toEnglish(String query) {
        String result = query;
        for (Map.Entry<String, String> e : koreanWords.entrySet()) {
            result = result.replace(e.getKey(), " " + e.getValue() + " ");
        }
        return result;
    }

    /** 소문자로 바꾸고 공백을 모두 지운다 */
    private String normalize(String s) {
        return s.toLowerCase().replace(" ", "");
    }

    /** 모델명 가나다(알파벳)순 정렬. 익명 클래스로 Comparator를 구현한다. */
    private void sortByName(List<Phone> list) {
        Collections.sort(list, new Comparator<Phone>() {
            @Override
            public int compare(Phone a, Phone b) {
                return a.getModel().compareToIgnoreCase(b.getModel());
            }
        });
    }
}
