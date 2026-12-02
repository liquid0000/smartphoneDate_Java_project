package data;

/**
 * 서로 다른 파일의 모델명을 같은 형식으로 맞추는 클래스.
 * 예) "Samsung Galaxy S25 Ultra 5G (12GB RAM + 512GB)" -> "samsunggalaxys25ultra"
 *     "Samsung Galaxy S25 Ultra"                        -> "samsunggalaxys25ultra"
 */
public class ModelKey {

    private ModelKey() {
        // 객체를 만들 필요가 없는 도구 클래스라 생성자를 막아 둔다
    }

    public static String of(String modelName) {
        String s = modelName.toLowerCase();
        s = s.replace("+", " plus ");
        s = removeCapacityBrackets(s);          // "(12gb ram plus 512gb)", "(snapdragon)" 제거
        s = s.replace("(", " ").replace(")", " "); // "phone (3a)" -> "phone 3a"
        s = (" " + s + " ").replace(" 5g ", " ").replace(" 4g ", " ");

        // 영문 소문자와 숫자만 남긴다 (공백, 하이픈 등 제거)
        StringBuilder key = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                key.append(c);
            }
        }
        return key.toString();
    }

    /** 괄호 안에 용량(gb, tb, ram)이나 칩셋 이름이 있으면 같은 기기의 변형 표기로 보고 괄호째 지운다. */
    private static String removeCapacityBrackets(String s) {
        int open = s.indexOf('(');
        while (open >= 0) {
            int close = s.indexOf(')', open);
            if (close < 0) {
                break;
            }
            String inside = s.substring(open + 1, close);
            if (inside.contains("gb") || inside.contains("tb") || inside.contains("ram")
                    || inside.contains("snapdragon") || inside.contains("exynos")) {
                s = s.substring(0, open) + " " + s.substring(close + 1);
                open = s.indexOf('(', open);
            } else {
                open = s.indexOf('(', close);
            }
        }
        return s;
    }

    /** 첫 단어(보통 제조사)를 뗀 이름. "Motorola Moto G96" -> "Moto G96" */
    public static String withoutFirstWord(String name) {
        int space = name.trim().indexOf(' ');
        return space < 0 ? name : name.trim().substring(space + 1);
    }
}
