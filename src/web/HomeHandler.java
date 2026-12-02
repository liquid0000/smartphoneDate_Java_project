package web;

import history.HistoryRepository;
import history.RankItem;
import service.PhoneService;

import java.util.List;

/**
 * 첫 화면 ("/"): 비교할 스마트폰 두 대를 고르는 화면과 인기 순위.
 */
public class HomeHandler extends BaseHandler {
    private final PhoneService service;
    private final HistoryRepository history;

    public HomeHandler(PhoneService service, HistoryRepository history) {
        this.service = service;
        this.history = history;
    }

    @Override
    protected Response process(String path, Params params) {
        // "/" 외의 알 수 없는 주소는 안내 페이지로
        if (!path.equals("/")) {
            return new Response(404, "text/html; charset=UTF-8",
                    Html.errorPage("없는 주소입니다: " + path));
        }
        StringBuilder body = new StringBuilder();
        body.append("<h1>스마트폰 스펙 비교</h1>");
        body.append("<p class=\"lead\">비교할 스마트폰 두 대를 고르세요. 단계별로 고르거나 모델명으로 검색할 수 있어요.</p>");

        body.append("<form action=\"/compare\" method=\"get\">");
        body.append("<div class=\"slots\">");
        body.append(slot("a", "첫 번째 스마트폰"));
        body.append(slot("b", "두 번째 스마트폰"));
        body.append("</div>");
        body.append("<button type=\"submit\" class=\"button wide\">비교하기</button>");
        body.append("</form>");

        body.append(ranking());
        return Response.html(Html.page("스마트폰 스펙 비교", body.toString()));
    }

    /** 스마트폰 한 대를 고르는 영역 (slot은 "a" 또는 "b") */
    private String slot(String slot, String title) {
        StringBuilder sb = new StringBuilder();
        sb.append("<section class=\"card slot\" data-slot=\"").append(slot).append("\">");
        sb.append("<h2>").append(title).append("</h2>");

        // 검색창
        sb.append("<label>모델명 검색");
        sb.append("<input type=\"search\" class=\"search\" placeholder=\"예: 갤럭시 s2, iphone 17\" autocomplete=\"off\">");
        sb.append("</label>");
        sb.append("<p class=\"or\">또는 단계별로 고르기</p>");

        // 1단계: 운영체제 (목록은 서버가 처음부터 채워 둔다)
        sb.append("<label>운영체제<select class=\"step-os\">");
        sb.append(Html.option("", "운영체제 선택"));
        for (String os : service.getOsList()) {
            sb.append(Html.option(os, os));
        }
        sb.append("</select></label>");

        // 2~3단계: 제조사, 출시 연도 (앞 단계를 고르면 JS가 서버에 목록을 받아와 채운다)
        sb.append("<label class=\"brand-row\">제조사<select class=\"step-brand\" disabled>");
        sb.append(Html.option("", "운영체제를 먼저 고르세요"));
        sb.append("</select></label>");
        sb.append("<label>출시 연도<select class=\"step-year\" disabled>");
        sb.append(Html.option("", "앞 단계를 먼저 고르세요"));
        sb.append("</select></label>");

        // 4단계: 모델 (검색 결과도 이 목록에 들어간다). 이 값이 비교 화면으로 전달된다.
        sb.append("<label>모델<select class=\"step-model\" name=\"").append(slot).append("\" required>");
        sb.append(Html.option("", "앞 단계를 고르거나 검색하세요"));
        sb.append("</select></label>");

        sb.append("</section>");
        return sb.toString();
    }

    /** 인기 순위 영역 (비교 기록을 집계) */
    private String ranking() {
        StringBuilder sb = new StringBuilder();
        sb.append("<section class=\"card\"><h2>인기 비교 순위</h2>");
        int total = history.totalCount();
        if (total == 0) {
            sb.append("<p class=\"note\">아직 비교 기록이 없어요. 첫 비교를 해 보세요.</p>");
        } else {
            sb.append("<p class=\"note\">지금까지 ").append(total).append("번 비교되었어요.</p>");
            sb.append("<div class=\"ranks\">");
            sb.append(rankList("많이 조회된 스마트폰", history.topPhones(5)));
            sb.append(rankList("많이 비교된 조합", history.topPairs(5)));
            sb.append("</div>");
        }
        sb.append("</section>");
        return sb.toString();
    }

    private String rankList(String title, List<RankItem> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div><h3>").append(title).append("</h3><ol>");
        for (RankItem item : items) {
            sb.append("<li>").append(Html.escape(item.getName()))
              .append(" <span class=\"count\">").append(item.getCount()).append("회</span></li>");
        }
        sb.append("</ol></div>");
        return sb.toString();
    }
}
