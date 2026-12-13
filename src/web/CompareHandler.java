package web;

import history.HistoryRepository;
import model.Phone;
import model.SpecItem;
import service.PhoneService;

import java.util.Map;

/**
 * 비교 결과 화면 ("/compare?a=번호&b=번호"): 두 스마트폰의 스펙을 나란히 보여준다.
 */
public class CompareHandler extends BaseHandler {
    private final PhoneService service;
    private final HistoryRepository history;

    public CompareHandler(PhoneService service, HistoryRepository history) {
        this.service = service;
        this.history = history;
    }

    @Override
    protected Response process(String path, Map<String, String> params) {
        // 값이 없거나 잘못되면 IllegalArgumentException, 없는 번호면 PhoneNotFoundException
        Phone a = service.getPhone(paramInt(params, "a", "첫 번째 스마트폰"));
        Phone b = service.getPhone(paramInt(params, "b", "두 번째 스마트폰"));

        history.add(a.getModel(), b.getModel()); // 비교 기록 저장 (인기 순위용)

        StringBuilder body = new StringBuilder();
        body.append("<h1>스마트폰 스펙 비교</h1>");
        body.append("<section class=\"card\">");
        body.append("<table class=\"compare\">");
        body.append("<thead><tr><th>항목</th>")
            .append("<th>").append(escape(a.getModel())).append("</th>")
            .append("<th>").append(escape(b.getModel())).append("</th></tr></thead><tbody>");

        // 항목을 순서대로 나열하고, 분류(기본, 성능, ...)가 바뀔 때마다 분류 제목 줄을 넣는다
        String currentCategory = "";
        for (SpecItem item : SpecItem.values()) {
            if (!item.getCategory().equals(currentCategory)) {
                currentCategory = item.getCategory();
                body.append("<tr class=\"category\"><th colspan=\"3\">")
                    .append(currentCategory).append("</th></tr>");
            }
            body.append("<tr><th>").append(item.getLabel()).append("</th>")
                .append(cell(item.display(a)))
                .append(cell(item.display(b)))
                .append("</tr>");
        }
        body.append("</tbody></table>");

        body.append("<ul class=\"footnote\">");
        body.append("<li>가격은 인도 출시가(인도 루피) 기준입니다. 국가별 실제 판매가와 다를 수 있습니다.</li>");
        body.append("<li>출시 연도와 보안 업데이트 정보는 다른 데이터에서 모델명으로 연결한 값이라, 연결되지 않은 기기는 확인 불가 또는 정보 없음으로 표시됩니다.</li>");
        body.append("<li>보안 업데이트의 \"최소 보장일\"은 제조사가 약속한 최소 지원 기간이며, 실제 지원은 더 길 수 있습니다.</li>");
        body.append("</ul>");
        body.append("</section>");
        body.append("<p><a class=\"button wide\" href=\"/\">다른 스마트폰 비교하기</a></p>");

        return Response.html(page(a.getModel() + " vs " + b.getModel(), body.toString()));
    }

    /** 값이 "정보 없음"이면 흐리게 보이도록 클래스를 붙인다 */
    private String cell(String value) {
        if (value.equals(SpecItem.NO_INFO) || value.equals("출시년도 확인 불가")) {
            return "<td class=\"empty\">" + escape(value) + "</td>";
        }
        return "<td>" + escape(value) + "</td>";
    }
}
