package com.phonedoctor.ai;

import android.app.Activity;
import android.os.Bundle;
import android.os.BatteryManager;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.*;
import android.net.*;
import android.os.StatFs;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout root, results;
    int green=Color.rgb(65,215,160), bg=Color.rgb(13,20,28), panel=Color.rgb(27,39,51);
    @Override public void onCreate(Bundle b) { super.onCreate(b); getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg); ui(); }
    int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    TextView txt(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    void ui(){
        ScrollView sc=new ScrollView(this); sc.setBackgroundColor(bg); root=new LinearLayout(this);root.setPadding(dp(18),dp(22),dp(18),dp(30));root.setOrientation(1);sc.addView(root);setContentView(sc);
        root.addView(txt("PHONE DOCTOR AI",24,Color.WHITE,true));
        root.addView(txt("Диагностика Samsung Galaxy S24 FE",14,Color.LTGRAY,false));
        Button run=new Button(this);run.setText("Запустить полную диагностику");run.setAllCaps(false);root.addView(run);
        results=new LinearLayout(this);results.setOrientation(1);root.addView(results);
        run.setOnClickListener(v->scan());
        scan();
    }
    void add(String title,String detail,int status){
        LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(14),dp(12),dp(14),dp(12));c.setBackgroundColor(panel);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(8);c.setLayoutParams(p);
        c.addView(txt((status==0?"✓ ":status==1?"⚠ ":"ℹ ")+title,16,status==0?green:status==1?Color.YELLOW:Color.LTGRAY,true));
        c.addView(txt(detail,13,Color.LTGRAY,false));results.addView(c);
    }
    void scan(){
        results.removeAllViews();
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if(b!=null){
            int level=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),scale=b.getIntExtra(BatteryManager.EXTRA_SCALE,100),temp=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1),mv=b.getIntExtra(BatteryManager.EXTRA_VOLTAGE,-1);
            add("Аккумулятор","Заряд: "+(scale>0?level*100/scale:level)+"%\nТемпература: "+(temp<0?"нет данных":String.format(Locale.US,"%.1f °C",temp/10f))+"\nНапряжение: "+(mv<0?"нет данных":(mv/1000f)+" В")+"\nИзнос и остаточная ёмкость не раскрываются стандартным Android API.",temp>450?1:0);
        } else add("Аккумулятор","Нет данных от Android",2);
        Runtime r=Runtime.getRuntime();
        add("CPU и RAM","Доступных CPU-ядер: "+r.availableProcessors()+"\nПамять процесса: "+((r.totalMemory()-r.freeMemory())/1048576)+" МБ используется. Это не полный аппаратный тест RAM/CPU.",0);
        try{
            StatFs s=new StatFs(android.os.Environment.getDataDirectory().getPath());
            long total=s.getTotalBytes()/1073741824L,free=s.getAvailableBytes()/1073741824L;
            add("Внутреннее хранилище","Всего: "+total+" ГБ\nСвободно: "+free+" ГБ",free<2?1:0);
        }catch(Exception e){add("Хранилище","Не удалось получить данные",2);}
        SensorManager sm=(SensorManager)getSystemService(SENSOR_SERVICE);
        int n=sm==null?0:sm.getSensorList(Sensor.TYPE_ALL).size();
        add("Датчики","Обнаружено датчиков: "+n+"\nНаличие датчика не подтверждает точность его показаний.",n==0?1:0);
        boolean cam=getPackageManager().hasSystemFeature("android.hardware.camera");
        add("Камера",cam?"Основная камера обнаружена. Для проверки изображения откройте камеру вручную.":"Камера не обнаружена.",cam?0:1);
        DisplayMetrics dm=getResources().getDisplayMetrics();
        add("Экран","Разрешение интерфейса: "+dm.widthPixels+" × "+dm.heightPixels+" px\nНиже можно проверить цветовые заливки и сенсор.",2);
        Button colors=new Button(this);colors.setText("Открыть тест экрана");colors.setAllCaps(false);results.addView(colors);
        colors.setOnClickListener(v->startActivity(new Intent(this,ScreenActivity.class)));
        ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        Network nnet=cm==null?null:cm.getActiveNetwork();
        NetworkCapabilities cap=cm==null||nnet==null?null:cm.getNetworkCapabilities(nnet);
        String net=cap==null?"Нет активной сети":cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi":cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)?"Мобильная сеть":"Другое подключение";
        add("Сеть",net,cap==null?1:0);
        add("Звук и микрофоны","Android предоставляет аудиосервис, но физическое состояние динамиков и микрофонов нужно проверять прослушиванием и записью.",2);
        add("Важно","Это программная диагностика. Она не может подтвердить дефекты платы, цепи питания, NAND или реальный износ батареи без сервисных средств.",2);
    }
    public static class ScreenActivity extends Activity {
        int i=0; int[] cs={Color.WHITE,Color.BLACK,Color.RED,Color.GREEN,Color.BLUE,Color.GRAY}; String[] names={"Белый — ищите тёмные точки","Чёрный — ищите светлые точки","Красный","Зелёный","Синий","Серый — равномерность"}; TextView v;
        public void onCreate(Bundle b){super.onCreate(b);v=new TextView(this);v.setGravity(Gravity.CENTER);v.setTextSize(20);v.setOnClickListener(w->{i=(i+1)%cs.length;show();});setContentView(v);show();}
        void show(){v.setBackgroundColor(cs[i]);v.setTextColor(i==0||i==5?Color.BLACK:Color.WHITE);v.setText(names[i]+"\n\nНажмите для следующего цвета");}
    }
}
