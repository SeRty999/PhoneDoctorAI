package com.phonedoctor.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.TextView;

public class ScreenActivity extends Activity {
    int index=0;
    int[] colors={Color.WHITE,Color.BLACK,Color.RED,Color.GREEN,Color.BLUE,Color.GRAY};
    String[] labels={"Белый — тёмные точки","Чёрный — светлые точки","Красный","Зелёный","Синий","Серый — равномерность"};
    TextView view;
    @Override public void onCreate(Bundle b){super.onCreate(b);view=new TextView(this);view.setGravity(Gravity.CENTER);view.setTextSize(20);view.setOnClickListener(v->{index=(index+1)%colors.length;show();});setContentView(view);show();}
    void show(){view.setBackgroundColor(colors[index]);view.setTextColor(index==0||index==5?Color.BLACK:Color.WHITE);view.setText(labels[index]+"\n\nНажмите для следующего цвета");}
}
