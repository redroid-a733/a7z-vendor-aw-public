package com.softwinner.qrscanner.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.softwinner.qrscanner.R;
import com.softwinner.qrscanner.data.ResultDataType;
import com.softwinner.qrscanner.model.ResultModel;

/**
 * Created by
 *
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/9/6 17:03
 */
public class ShowResult extends AppCompatActivity {
    public static final String SHOW_RESULT_DATA = "show_result_data";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.show_result);
        TextView showResult = findViewById(R.id.show_result);
        Intent intent = getIntent();
        ResultModel resultModel = (ResultModel) intent.getSerializableExtra(SHOW_RESULT_DATA);
        Button button = findViewById(R.id.go_result);
        if (resultModel != null) showResult.setText(resultModel.getShowResult().toString());
        if (resultModel != null && resultModel.getType() == ResultDataType.TYPE_URI) {
            button.setVisibility(View.VISIBLE);
            button.setOnClickListener(view -> {
                Uri uri = Uri.parse(String.valueOf(resultModel.getUri()));
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            });
        }
    }
}
