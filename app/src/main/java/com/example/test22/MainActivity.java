package com.example.test22;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity_Lifecycle";
    private static final String PREFS_NAME = "SearchHistory";
    private static final String KEY_SEARCH_HISTORY = "search_history";
    private static final String PREFS_COUNTER = "AppCounter";
    private static final String KEY_LAUNCH_COUNT = "launch_count";
    private static final String STATE_SEARCH_TEXT = "search_text";
    private static final String STATE_SELECTED_CATEGORY = "selected_category";
    private static final String STATE_SEARCH_RESULT = "search_result";

    // UI 컴포넌트 변수들
    private TextView textViewTitle;
    private TextView textViewWelcome;
    private TextView textViewLaunchCount;
    private TextView textViewSearchHistory;
    private EditText editTextLocation;
    private Button buttonSearch;
    private Button buttonFavorites;
    private Button buttonSettings;
    private TextView textViewResult;

    // 카테고리 버튼들
    private Button buttonCategoryAll, buttonCategoryKorean, buttonCategoryChinese,
            buttonCategoryJapanese, buttonCategoryWestern, buttonCategoryCafe;
    private String selectedCategory = "전체";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "=== onCreate() 호출됨 ===");
        Log.d(TAG, "액티비티가 생성되었습니다.");

        // UI 컴포넌트 초기화
        initializeViews();

        // 이벤트 리스너 설정
        setupEventListeners();

        // 카테고리 버튼 설정
        setupCategoryButtons();

        // 저장된 상태 복원
        if (savedInstanceState != null) {
            restoreInstanceState(savedInstanceState);
        }

        // 앱 실행 횟수 증가 및 표시
        incrementLaunchCount();
        displayLaunchCount();

        // 검색 기록 로드
        loadSearchHistory();

        // 초기 설정
        setupInitialSettings();

        // 이전 세션 복원 (선택사항)
        restorePreviousSession();
    }

    /**
     * UI 컴포넌트들을 초기화하는 메서드
     */
    private void initializeViews() {
        textViewTitle = findViewById(R.id.textViewTitle);
        textViewWelcome = findViewById(R.id.textViewWelcome);
        textViewLaunchCount = findViewById(R.id.textViewLaunchCount);
        textViewSearchHistory = findViewById(R.id.textViewSearchHistory);
        editTextLocation = findViewById(R.id.editTextLocation);
        buttonSearch = findViewById(R.id.buttonSearch);
        buttonFavorites = findViewById(R.id.buttonFavorites);
        buttonSettings = findViewById(R.id.buttonSettings);
        textViewResult = findViewById(R.id.textViewResult);

        // 카테고리 버튼들 초기화
        buttonCategoryAll = findViewById(R.id.buttonCategoryAll);
        buttonCategoryKorean = findViewById(R.id.buttonCategoryKorean);
        buttonCategoryChinese = findViewById(R.id.buttonCategoryChinese);
        buttonCategoryJapanese = findViewById(R.id.buttonCategoryJapanese);
        buttonCategoryWestern = findViewById(R.id.buttonCategoryWestern);
        buttonCategoryCafe = findViewById(R.id.buttonCategoryCafe);
    }

    /**
     * 이벤트 리스너들을 설정하는 메서드
     */
    private void setupEventListeners() {
        // 검색 버튼 클릭 이벤트
        buttonSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performSearch();
            }
        });

        // 즐겨찾기 버튼 클릭 이벤트
        buttonFavorites.setOnClickListener(v -> showFavorites());

        // 설정 버튼 클릭 이벤트
        buttonSettings.setOnClickListener(v -> showSettings());
    }

    /**
     * 카테고리 버튼들을 설정하는 메서드
     */
    private void setupCategoryButtons() {
        Button[] categoryButtons = {
                buttonCategoryAll, buttonCategoryKorean, buttonCategoryChinese,
                buttonCategoryJapanese, buttonCategoryWestern, buttonCategoryCafe
        };

        String[] categories = {"전체", "한식", "중식", "일식", "양식", "카페"};

        for (int i = 0; i < categoryButtons.length; i++) {
            final String category = categories[i];
            final Button button = categoryButtons[i];

            button.setOnClickListener(v -> selectCategory(category, button));
        }
    }

    /**
     * 카테고리 선택 메서드
     */
    private void selectCategory(String category, Button selectedButton) {
        this.selectedCategory = category;

        // 모든 버튼을 기본 스타일로 초기화
        Button[] allButtons = {
                buttonCategoryAll, buttonCategoryKorean, buttonCategoryChinese,
                buttonCategoryJapanese, buttonCategoryWestern, buttonCategoryCafe
        };

        for (Button button : allButtons) {
            button.setBackgroundResource(R.drawable.category_button_normal);
            button.setTextColor(getResources().getColor(R.color.text_primary));
        }

        // 선택된 버튼만 선택 스타일 적용
        selectedButton.setBackgroundResource(R.drawable.category_button_selected);
        selectedButton.setTextColor(getResources().getColor(R.color.white));

        Toast.makeText(this, category + " 카테고리 선택됨", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "카테고리 선택됨: " + category);
    }

    /**
     * 초기 설정을 수행하는 메서드
     */
    private void setupInitialSettings() {
        // 앱 시작 시 환영 메시지 표시
        textViewResult.setText("원하는 지역을 입력하고 검색해보세요!");
    }

    /**
     * 맛집 검색을 수행하는 메서드
     */
    private void performSearch() {
        String location = editTextLocation.getText().toString().trim();

        // 1. 빈 문자열 검증
        if (location.isEmpty()) {
            showInputError("지역을 입력해주세요");
            return;
        }

        // 2. 최소 글자 수 검증 (2글자 이상)
        if (location.length() < 2) {
            showInputError("최소 2글자 이상 입력해주세요");
            return;
        }

        // 3. 최대 글자 수 검증 (20글자 이하)
        if (location.length() > 20) {
            showInputError("20글자 이하로 입력해주세요");
            return;
        }

        // 4. 특수문자 필터링 (한글, 영문, 숫자, 공백만 허용)
        if (!isValidLocation(location)) {
            showInputError("한글, 영문, 숫자만 입력 가능합니다");
            return;
        }

        // 5. 금지 단어 검증
        if (containsForbiddenWords(location)) {
            showInputError("적절하지 않은 단어가 포함되어 있습니다");
            return;
        }

        // 검색 수행
        performSearchWithValidInput(location);
    }

    /**
     * 입력값 유효성 검사 메서드
     */
    private boolean isValidLocation(String location) {
        // 정규표현식: 한글, 영문, 숫자, 공백만 허용
        String pattern = "^[가-힣a-zA-Z0-9\\s]+$";
        return location.matches(pattern);
    }

    /**
     * 금지 단어 포함 여부 검사
     */
    private boolean containsForbiddenWords(String location) {
        String[] forbiddenWords = {"욕설", "비속어"}; // 실제 금지 단어로 교체
        String lowerLocation = location.toLowerCase();

        for (String word : forbiddenWords) {
            if (lowerLocation.contains(word)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 입력 오류 메시지 표시
     */
    private void showInputError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        editTextLocation.requestFocus();

        // EditText에 빨간 테두리 효과
        editTextLocation.setBackgroundResource(R.drawable.edittext_error_background);

        // 2초 후 원래 배경으로 복원
        editTextLocation.postDelayed(() -> {
            editTextLocation.setBackgroundResource(R.drawable.edittext_background);
        }, 2000);
    }

    /**
     * 유효한 입력으로 검색 수행
     */
    private void performSearchWithValidInput(String location) {
        // 검색 기록에 추가
        addToSearchHistory(location);

        // 카테고리별 검색 결과 생성
        String resultMessage = "🔍 " + location + " 지역 " + selectedCategory + " 맛집 검색 결과:\n\n";

        if (selectedCategory.equals("한식")) {
            resultMessage += "1. 맛있는 한식당 ⭐⭐⭐⭐⭐\n2. 전통 불고기집 ⭐⭐⭐⭐\n3. 한정식 전문점 ⭐⭐⭐⭐⭐";
        } else if (selectedCategory.equals("중식")) {
            resultMessage += "1. 중국집 맛집 ⭐⭐⭐⭐\n2. 짜장면 맛집 ⭐⭐⭐⭐⭐\n3. 딤섬 전문점 ⭐⭐⭐⭐";
        } else if (selectedCategory.equals("일식")) {
            resultMessage += "1. 스시 전문점 ⭐⭐⭐⭐⭐\n2. 라멘 맛집 ⭐⭐⭐⭐\n3. 이자카야 ⭐⭐⭐⭐";
        } else if (selectedCategory.equals("양식")) {
            resultMessage += "1. 이탈리안 레스토랑 ⭐⭐⭐⭐⭐\n2. 스테이크 하우스 ⭐⭐⭐⭐\n3. 파스타 전문점 ⭐⭐⭐⭐";
        } else if (selectedCategory.equals("카페")) {
            resultMessage += "1. 분위기 좋은 카페 ⭐⭐⭐⭐\n2. 원두 전문 카페 ⭐⭐⭐⭐⭐\n3. 디저트 카페 ⭐⭐⭐⭐";
        } else {
            resultMessage += "1. 맛있는 한식당 ⭐⭐⭐⭐⭐\n2. 이탈리안 레스토랑 ⭐⭐⭐⭐\n3. 분위기 좋은 카페 ⭐⭐⭐";
        }

        textViewResult.setText(resultMessage);
        Toast.makeText(this, location + " " + selectedCategory + " 검색 완료!", Toast.LENGTH_SHORT).show();
        editTextLocation.setText("");

        Log.d(TAG, "검색 수행됨: " + location + " (" + selectedCategory + ")");
    }

    /**
     * 검색 기록을 SharedPreferences에서 로드
     */
    private void loadSearchHistory() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String historyString = prefs.getString(KEY_SEARCH_HISTORY, "");

        if (!historyString.isEmpty()) {
            List<String> historyList = Arrays.asList(historyString.split(","));
            displaySearchHistory(historyList);
        }
    }

    /**
     * 검색 기록 표시
     */
    private void displaySearchHistory(List<String> historyList) {
        if (historyList.isEmpty()) {
            textViewSearchHistory.setText("");
            textViewSearchHistory.setVisibility(View.GONE);
            return;
        }

        StringBuilder historyText = new StringBuilder("📋 최근 검색: ");
        for (int i = 0; i < Math.min(historyList.size(), 3); i++) {
            if (i > 0) historyText.append(" | ");
            historyText.append(historyList.get(i));
        }

        textViewSearchHistory.setText(historyText.toString());
        textViewSearchHistory.setVisibility(View.VISIBLE);

        // 검색 기록 클릭 이벤트
        textViewSearchHistory.setOnClickListener(v -> showSearchHistoryDialog(historyList));
    }

    /**
     * 검색 기록 선택 대화상자
     */
    private void showSearchHistoryDialog(List<String> historyList) {
        String[] historyArray = historyList.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle("최근 검색 기록")
                .setItems(historyArray, (dialog, which) -> {
                    String selectedLocation = historyArray[which];
                    editTextLocation.setText(selectedLocation);
                    performSearch();
                })
                .setNegativeButton("취소", null)
                .show();
    }

    /**
     * 검색 기록에 새로운 검색어 추가
     */
    private void addToSearchHistory(String location) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String historyString = prefs.getString(KEY_SEARCH_HISTORY, "");

        List<String> historyList = new ArrayList<>();
        if (!historyString.isEmpty()) {
            historyList.addAll(Arrays.asList(historyString.split(",")));
        }

        // 기존에 있는 검색어면 제거 (중복 방지)
        historyList.remove(location);

        // 맨 앞에 새 검색어 추가
        historyList.add(0, location);

        // 최대 3개까지만 유지
        if (historyList.size() > 3) {
            historyList = historyList.subList(0, 3);
        }

        // SharedPreferences에 저장
        String newHistoryString = String.join(",", historyList);
        prefs.edit().putString(KEY_SEARCH_HISTORY, newHistoryString).apply();

        // 화면에 표시 업데이트
        displaySearchHistory(historyList);
    }

    /**
     * 앱 실행 횟수 증가
     */
    private void incrementLaunchCount() {
        SharedPreferences prefs = getSharedPreferences(PREFS_COUNTER, MODE_PRIVATE);
        int currentCount = prefs.getInt(KEY_LAUNCH_COUNT, 0);
        int newCount = currentCount + 1;

        prefs.edit().putInt(KEY_LAUNCH_COUNT, newCount).apply();

        Log.d(TAG, "앱 실행 횟수: " + newCount);
    }

    /**
     * 앱 실행 횟수 표시
     */
    private void displayLaunchCount() {
        SharedPreferences prefs = getSharedPreferences(PREFS_COUNTER, MODE_PRIVATE);
        int launchCount = prefs.getInt(KEY_LAUNCH_COUNT, 0);

        String countMessage = "🚀 앱 실행 횟수: " + launchCount + "회";
        textViewLaunchCount.setText(countMessage);

        // 특별한 횟수에 축하 메시지
        if (launchCount == 1) {
            Toast.makeText(this, "🎉 첫 방문을 환영합니다!", Toast.LENGTH_LONG).show();
        } else if (launchCount == 10) {
            Toast.makeText(this, "🎊 10회 방문 달성! 감사합니다!", Toast.LENGTH_LONG).show();
        } else if (launchCount % 50 == 0) {
            Toast.makeText(this, "🏆 " + launchCount + "회 방문 달성! 대단합니다!", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * 즐겨찾기 화면을 표시하는 메서드
     */
    private void showFavorites() {
        textViewResult.setText("❤️ 즐겨찾기 기능\n\n아직 구현되지 않았습니다.\n다음 주차에서 구현 예정!");
        Toast.makeText(this, "즐겨찾기 기능 (준비중)", Toast.LENGTH_SHORT).show();
    }

    /**
     * 설정 화면을 표시하는 메서드
     */
    private void showSettings() {
        new AlertDialog.Builder(this)
                .setTitle("설정")
                .setMessage("어떤 설정을 변경하시겠습니까?")
                .setPositiveButton("알림 설정", (dialog, which) -> {
                    Toast.makeText(this, "알림 설정 (준비중)", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("취소", null)
                .setNeutralButton("앱 정보", (dialog, which) -> showAppInfo())
                .setNegativeButton("실행 횟수 초기화", (dialog, which) -> resetLaunchCount())
                .show();
    }

    /**
     * 앱 정보를 표시하는 메서드
     */
    private void showAppInfo() {
        SharedPreferences prefs = getSharedPreferences(PREFS_COUNTER, MODE_PRIVATE);
        int launchCount = prefs.getInt(KEY_LAUNCH_COUNT, 0);

        String appInfo = "📱 나만의 맛집 찾기\n" +
                "버전: 1.0.0\n" +
                "개발자: [NUN]\n" +
                "설명: 맛집을 찾아주는 앱\n" +
                "실행 횟수: " + launchCount + "회";

        new AlertDialog.Builder(this)
                .setTitle("앱 정보")
                .setMessage(appInfo)
                .setPositiveButton("확인", null)
                .show();
    }

    /**
     * 실행 횟수 초기화
     */
    private void resetLaunchCount() {
        new AlertDialog.Builder(this)
                .setTitle("실행 횟수 초기화")
                .setMessage("정말로 실행 횟수를 초기화하시겠습니까?")
                .setPositiveButton("초기화", (dialog, which) -> {
                    SharedPreferences prefs = getSharedPreferences(PREFS_COUNTER, MODE_PRIVATE);
                    prefs.edit().putInt(KEY_LAUNCH_COUNT, 0).apply();
                    displayLaunchCount();
                    Toast.makeText(this, "실행 횟수가 초기화되었습니다", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("취소", null)
                .show();
    }

    /**
     * 액티비티 상태 저장
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        // 현재 입력된 텍스트 저장
        String currentText = editTextLocation.getText().toString();
        outState.putString(STATE_SEARCH_TEXT, currentText);

        // 선택된 카테고리 저장
        outState.putString(STATE_SELECTED_CATEGORY, selectedCategory);

        // 검색 결과 저장
        String currentResult = textViewResult.getText().toString();
        outState.putString(STATE_SEARCH_RESULT, currentResult);

        Log.d(TAG, "상태 저장됨 - 텍스트: " + currentText + ", 카테고리: " + selectedCategory);
    }

    /**
     * 액티비티 상태 복원
     */
    private void restoreInstanceState(Bundle savedInstanceState) {
        // 검색 텍스트 복원
        String savedText = savedInstanceState.getString(STATE_SEARCH_TEXT, "");
        if (!savedText.isEmpty()) {
            editTextLocation.setText(savedText);
            editTextLocation.setSelection(savedText.length()); // 커서를 끝으로
        }

        // 선택된 카테고리 복원
        String savedCategory = savedInstanceState.getString(STATE_SELECTED_CATEGORY, "전체");
        selectedCategory = savedCategory;
        restoreCategorySelection(savedCategory);

        // 검색 결과 복원
        String savedResult = savedInstanceState.getString(STATE_SEARCH_RESULT, "");
        if (!savedResult.isEmpty()) {
            textViewResult.setText(savedResult);
        }

        Log.d(TAG, "상태 복원됨 - 텍스트: " + savedText + ", 카테고리: " + savedCategory);

        // 복원 알림
        if (!savedText.isEmpty() || !savedResult.isEmpty()) {
            Toast.makeText(this, "이전 상태가 복원되었습니다", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 카테고리 선택 상태 복원
     */
    private void restoreCategorySelection(String category) {
        Button targetButton = null;

        switch (category) {
            case "전체": targetButton = buttonCategoryAll; break;
            case "한식": targetButton = buttonCategoryKorean; break;
            case "중식": targetButton = buttonCategoryChinese; break;
            case "일식": targetButton = buttonCategoryJapanese; break;
            case "양식": targetButton = buttonCategoryWestern; break;
            case "카페": targetButton = buttonCategoryCafe; break;
        }

        if (targetButton != null) {
            selectCategory(category, targetButton);
        }
    }

    /**
     * 앱 시작 시 이전 세션 상태 복원
     */
    private void restorePreviousSession() {
        SharedPreferences prefs = getSharedPreferences("AppState", MODE_PRIVATE);

        long lastSaveTime = prefs.getLong("last_save_time", 0);
        long currentTime = System.currentTimeMillis();
        long timeDiff = currentTime - lastSaveTime;

        // 24시간 이내의 데이터만 복원
        if (timeDiff < 24 * 60 * 60 * 1000) {
            String lastSearchText = prefs.getString("last_search_text", "");
            String lastCategory = prefs.getString("last_category", "전체");

            if (!lastSearchText.isEmpty()) {
                new AlertDialog.Builder(this)
                        .setTitle("이전 세션 복원")
                        .setMessage("이전에 입력했던 '" + lastSearchText + "'를 복원하시겠습니까?")
                        .setPositiveButton("복원", (dialog, which) -> {
                            editTextLocation.setText(lastSearchText);
                            selectedCategory = lastCategory;
                            restoreCategorySelection(lastCategory);
                            Toast.makeText(this, "이전 세션이 복원되었습니다", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("새로 시작", (dialog, which) -> {
                            editTextLocation.setText("");
                        })
                        .show();
            }
        }
    }

    // === 생명주기 메서드들 (로그 확인용) ===

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "=== onStart() 호출됨 ===");
        Log.d(TAG, "액티비티가 시작되었습니다 (사용자에게 보이기 시작)");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "=== onResume() 호출됨 ===");
        Log.d(TAG, "액티비티가 활성화되었습니다 (사용자와 상호작용 가능)");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "=== onPause() 호출됨 ===");
        Log.d(TAG, "액티비티가 일시정지되었습니다 (다른 액티비티가 포커스)");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "=== onStop() 호출됨 ===");
        Log.d(TAG, "액티비티가 중지되었습니다 (더 이상 보이지 않음)");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "=== onRestart() 호출됨 ===");
        Log.d(TAG, "액티비티가 재시작되었습니다 (onStop 후 다시 시작)");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "=== onDestroy() 호출됨 ===");
        Log.d(TAG, "액티비티가 소멸되었습니다 (메모리에서 제거)");

        // 앱이 완전히 종료될 때도 상태 저장
        SharedPreferences prefs = getSharedPreferences("AppState", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        String currentText = editTextLocation.getText().toString();
        editor.putString("last_search_text", currentText);
        editor.putString("last_category", selectedCategory);
        editor.putLong("last_save_time", System.currentTimeMillis());

        editor.apply();

        Log.d(TAG, "앱 종료 시 상태 저장됨");
    }
}