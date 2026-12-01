package com.yourcompany.currencycalculator;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        // Android 15/16 더 넓은 화면(Edge-to-Edge) 공식 지원 활성화
        EdgeToEdge.enable(this);
        // AdMob 테스트/실제 빌드 분기 및 시스템 바 테마 제어를 위해 BuildInfo 플러그인 등록
        registerPlugin(BuildInfoPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
