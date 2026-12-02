// 선택창 연결 스크립트
// 목록을 거르는 일은 전부 자바 서버(/api/...)가 한다.
// 이 파일은 "앞 단계를 고르면 서버에 다음 목록을 물어보고, 받은 <option>을 선택창에 넣는" 일만 한다.

document.querySelectorAll(".slot").forEach(function (slot) {
  var os = slot.querySelector(".step-os");
  var brand = slot.querySelector(".step-brand");
  var year = slot.querySelector(".step-year");
  var model = slot.querySelector(".step-model");
  var search = slot.querySelector(".search");
  var brandRow = slot.querySelector(".brand-row");

  // 서버에서 <option> 목록을 받아 선택창에 넣는다
  function load(select, url) {
    fetch(url)
      .then(function (res) { return res.text(); })
      .then(function (html) {
        select.innerHTML = html;
        select.disabled = false;
      });
  }

  function reset(select, text) {
    select.innerHTML = '<option value="">' + text + "</option>";
    select.disabled = true;
  }

  function query() {
    return "os=" + encodeURIComponent(os.value) + "&brand=" + encodeURIComponent(brand.value);
  }

  os.addEventListener("change", function () {
    reset(year, "앞 단계를 먼저 고르세요");
    model.innerHTML = '<option value="">앞 단계를 고르거나 검색하세요</option>';
    if (os.value === "iOS") {
      // iOS는 제조사가 애플 하나뿐이라 제조사 단계를 건너뛴다
      brandRow.hidden = true;
      reset(brand, "");
      load(year, "/api/years?" + query());
    } else {
      brandRow.hidden = false;
      reset(brand, "운영체제를 먼저 고르세요");
      if (os.value) load(brand, "/api/brands?" + query());
    }
  });

  brand.addEventListener("change", function () {
    model.innerHTML = '<option value="">앞 단계를 고르거나 검색하세요</option>';
    if (brand.value) load(year, "/api/years?" + query());
    else reset(year, "앞 단계를 먼저 고르세요");
  });

  year.addEventListener("change", function () {
    if (year.value) load(model, "/api/models?" + query() + "&year=" + encodeURIComponent(year.value));
  });

  // 검색어를 입력하고 0.3초 동안 멈추면 검색한다
  var timer = null;
  search.addEventListener("input", function () {
    clearTimeout(timer);
    timer = setTimeout(function () {
      if (search.value.trim()) load(model, "/api/search?q=" + encodeURIComponent(search.value));
    }, 300);
  });
});
