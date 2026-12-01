package com.yourcompany.currencycalculator;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        // AdMob 테스트/실제 빌드 분기 및 시스템 바 테마 제어를 위해 BuildInfo 플러그인 등록
        registerPlugin(BuildInfoPlugin.class);
        super.onCreate(savedInstanceState);
        // BridgeActivity가 NoActionBar 테마로 전환한 뒤 Edge-to-Edge 활성화
        EdgeToEdge.enable(this);
        if (getActionBar() != null) {
            getActionBar().hide();
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
    }
}
