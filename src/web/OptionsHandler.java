package web;

import model.Phone;
import service.PhoneService;

import java.util.List;
import java.util.Map;

/**
 * 선택창 목록을 만들어 주는 처리 클래스 ("/api/..." 주소).
 * 화면 전체가 아니라 <option> 목록만 돌려주고, 화면의 JS가 이것을 선택창에 끼워 넣는다.
 * 목록을 거르는 일은 전부 자바(PhoneService)가 한다.
 *
 *   /api/brands?os=Android                  -> 제조사 목록
 *   /api/years?os=Android&brand=samsung     -> 출시 연도 목록
 *   /api/models?os=..&brand=..&year=2025    -> 모델 목록
 *   /api/search?q=galaxy s2                 -> 검색 결과 목록
 */
public class OptionsHandler extends BaseHandler {
    private final PhoneService service;

    public OptionsHandler(PhoneService service) {
        this.service = service;
    }

    @Override
    protected Response process(String path, Params params) {
        String os = params.get("os");
        String brand = params.get("brand");
        String html;

        switch (path) {
            case "/api/brands":
                html = brandOptions(os);
                break;
            case "/api/years":
                html = yearOptions(os, brand);
                break;
            case "/api/models":
                html = modelOptions(service.getModels(os, brand, params.get("year")), "모델 선택");
                break;
            case "/api/search":
                html = searchOptions(params.get("q"));
                break;
            default:
                throw new IllegalArgumentException("없는 주소입니다: " + path);
        }
        return Response.html(html);
    }

    private String brandOptions(String os) {
        StringBuilder sb = new StringBuilder(Html.option("", "제조사 선택"));
        for (Map.Entry<String, String> e : service.getBrands(os).entrySet()) {
            sb.append(Html.option(e.getKey(), e.getValue()));
        }
        return sb.toString();
    }

    private String yearOptions(String os, String brand) {
        StringBuilder sb = new StringBuilder(Html.option("", "출시 연도 선택"));
        for (String year : service.getYears(os, brand)) {
            if (year.equals(PhoneService.UNKNOWN_YEAR)) {
                sb.append(Html.option(year, "출시년도 확인 불가")); // 항상 맨 마지막
            } else {
                sb.append(Html.option(year, year + "년"));
            }
        }
        return sb.toString();
    }

    private String searchOptions(String query) {
        List<Phone> found = service.search(query);
        if (found.isEmpty()) {
            return Html.option("", "검색 결과가 없어요");
        }
        String first = "검색 결과 " + found.size() + "개"
                + (found.size() == PhoneService.SEARCH_LIMIT ? " (최대 " + PhoneService.SEARCH_LIMIT + "개까지 표시)" : "")
                + " - 선택하세요";
        return modelOptions(found, first);
    }

    private String modelOptions(List<Phone> phones, String firstText) {
        StringBuilder sb = new StringBuilder(Html.option("", firstText));
        for (Phone p : phones) {
            sb.append(Html.option(String.valueOf(p.getId()), p.getModel()));
        }
        return sb.toString();
    }
}
