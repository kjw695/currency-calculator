const fs = require('fs');
const path = require('path');

// ★ 여기에 사용하시는 API 주소 넣으세요
const API_URL = 'https://api.exchangerate-api.com/v4/latest/KRW'; 

// [수정] www 폴더 안의 assets를 바라보도록 설정
const ASSETS_PATH = path.join(__dirname, '../www/assets/rates.json');
const HISTORY_PATH = path.join(__dirname, '../www/assets/rates_history.json');

// 앱에서 지원하는 통화 목록 (이력 JSON 용량 최적화용)
const APP_CURRENCIES = [
    'KRW', 'USD', 'EUR', 'CNY', 'JPY', 'GBP', 'VND', 'THB', 'PHP', 'TWD',
    'HKD', 'SGD', 'AUD', 'CAD', 'CHF', 'AED', 'INR', 'RUB', 'TRY', 'IDR',
    'MYR', 'MOP', 'LAK', 'MNT', 'KZT', 'BND', 'KHR', 'ARS', 'CLP', 'COP',
    'PEN', 'CZK', 'HUF', 'PLN', 'SEK', 'NOK', 'DKK', 'ISK', 'NZD', 'SAR',
    'QAR', 'EGP', 'ZAR', 'BRL', 'MXN', 'MVR', 'FJD', 'KWD', 'BHD', 'OMR',
    'JOD', 'ILS', 'RON', 'BGN', 'MAD'
];
const MAX_HISTORY_DAYS = 1826; // 최대 5년 치 보관

/**
 * 전체 환율 객체에서 앱이 사용하는 통화만 추려 유효숫자 6자리로 정규화한다.
 * @param {Record<string, number>} rawRates API에서 받아온 환율 맵
 * @returns {Record<string, number>} 필터링된 환율 맵
 */
function filterAppRates(rawRates) {
    const filtered = { KRW: 1 };
    for (const code of APP_CURRENCIES) {
        if (code === 'KRW') continue;
        const val = rawRates && rawRates[code];
        if (typeof val === 'number' && Number.isFinite(val) && val > 0) {
            filtered[code] = Number(val.toPrecision(6));
        }
    }
    return filtered;
}

/**
 * 한국 표준시(KST) 기준 YYYY-MM-DD 날짜 문자열을 반환한다.
 * @param {number} timestampMs 밀리초 타임스탬프
 * @returns {string} YYYY-MM-DD 형식의 날짜
 */
function formatKstDate(timestampMs) {
    const kstDate = new Date(timestampMs + 9 * 60 * 60 * 1000);
    return kstDate.toISOString().slice(0, 10);
}

/**
 * rates_history.json 파일에 오늘 환율을 누적 저장하고 5년 초과 데이터를 정리한다.
 * @param {Record<string, number>} rawRates API에서 받아온 환율 맵
 * @param {number} nowMs 현재 타임스탬프(ms)
 */
function updateHistoryFile(rawRates, nowMs) {
    let history = { last_update: nowMs, days: {} };
    if (fs.existsSync(HISTORY_PATH)) {
        try {
            const parsed = JSON.parse(fs.readFileSync(HISTORY_PATH, 'utf-8'));
            if (parsed && typeof parsed.days === 'object' && parsed.days !== null) {
                history = parsed;
            }
        } catch (err) {
            console.warn('⚠️ 기존 rates_history.json 파싱 실패, 새로 초기화합니다:', err.message);
        }
    }

    const todayKey = formatKstDate(nowMs);
    const cutoffKey = formatKstDate(nowMs - MAX_HISTORY_DAYS * 24 * 60 * 60 * 1000);

    history.days[todayKey] = filterAppRates(rawRates);

    // 날짜 순 정렬 및 보관 기간(5년) 내 데이터만 유지
    const sortedDays = {};
    for (const dateKey of Object.keys(history.days).sort()) {
        if (dateKey >= cutoffKey) {
            sortedDays[dateKey] = history.days[dateKey];
        }
    }

    const updatedHistory = {
        last_update: nowMs,
        days: sortedDays
    };
    fs.writeFileSync(HISTORY_PATH, JSON.stringify(updatedHistory));
    console.log(`✅ Success! Updated www/assets/rates_history.json (${todayKey}, total ${Object.keys(sortedDays).length} days)`);
}

async function update() {
    try {
        console.log('Fetching new rates...');
        const response = await fetch(API_URL);
        if (!response.ok) throw new Error('API request failed');
        
        const data = await response.json();
        const nowMs = Date.now();
        
        const fileContent = {
            last_update: nowMs,
            rates: data.rates
        };

        // 폴더가 없으면 에러 나니까 안전장치 추가
        const dir = path.dirname(ASSETS_PATH);
        if (!fs.existsSync(dir)) {
            fs.mkdirSync(dir, { recursive: true });
        }

        fs.writeFileSync(ASSETS_PATH, JSON.stringify(fileContent, null, 2));
        console.log('✅ Success! Updated www/assets/rates.json');

        updateHistoryFile(data.rates, nowMs);

    } catch (error) {
        console.error('❌ Error updating rates:', error);
        process.exit(1);
    }
}

update();