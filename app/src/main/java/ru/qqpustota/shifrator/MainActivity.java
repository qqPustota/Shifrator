package ru.qqpustota.shifrator;

import android.app.Activity;
import android.os.Bundle;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.util.Base64;
import android.text.InputType;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MainActivity extends Activity {
    private EditText input, keyInput;
    private TextView output, keyLabel;
    private Spinner algorithm;
    private boolean decrypt = false;
    private final String[] algorithms = {"Шифр Цезаря", "Атбаш", "Шифр Виженера", "Решётка Кардано 4×4", "Шифр Вернама (XOR)", "Base64", "Азбука Морзе"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF172554);
        getWindow().setNavigationBarColor(0xFF0F172A);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildUi();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(22), dp(20), dp(24)); page.setBackgroundColor(0xFFF1F5F9);
        scroll.addView(page); setContentView(scroll);

        TextView title = text("Шифратор", 30, 0xFF0F172A); title.setTypeface(null, Typeface.BOLD);
        page.addView(title);
        TextView subtitle = text("Shifrator  •  офлайн-инструмент для текста", 14, 0xFF475569);
        LinearLayout.LayoutParams subp = new LinearLayout.LayoutParams(-1, -2); subp.bottomMargin = dp(20); page.addView(subtitle, subp);

        addLabel(page, "Алгоритм");
        algorithm = new Spinner(this);
        algorithm.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, algorithms));
        page.addView(algorithm, fieldParams());
        algorithm.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(AdapterView<?> p) {}
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { updateKeyHint(); }
        });

        addLabel(page, "Исходный текст");
        input = new EditText(this); input.setGravity(Gravity.TOP|Gravity.START); input.setMinLines(4); input.setTextSize(16);
        input.setHint("Введите текст на русском или английском…"); input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        page.addView(input, fieldParams());

        keyLabel = text("Ключ / параметры", 14, 0xFF334155);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(-1,-2); klp.topMargin=dp(12); klp.bottomMargin=dp(6); page.addView(keyLabel,klp);
        keyInput = new EditText(this); keyInput.setSingleLine(true); keyInput.setTextSize(16); keyInput.setHint("Например: 3 или КЛЮЧ");
        page.addView(keyInput, fieldParams());

        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL); actions.setPadding(0,dp(16),0,dp(14));
        Button encode = new Button(this); encode.setText("Зашифровать");
        Button decode = new Button(this); decode.setText("Расшифровать");
        actions.addView(encode,new LinearLayout.LayoutParams(0,dp(52),1)); 
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0,dp(52),1); dlp.leftMargin=dp(8); actions.addView(decode,dlp);
        page.addView(actions);
        encode.setOnClickListener(v -> process(false)); decode.setOnClickListener(v -> process(true));

        addLabel(page,"Результат");
        output = text("Здесь появится результат…",16,0xFF0F172A); output.setTextIsSelectable(true);
        output.setGravity(Gravity.TOP|Gravity.START); output.setPadding(dp(14),dp(14),dp(14),dp(14));
        output.setBackgroundColor(0xFFFFFFFF); output.setMinHeight(dp(110)); page.addView(output,new LinearLayout.LayoutParams(-1,-2));

        LinearLayout bottom = new LinearLayout(this); bottom.setOrientation(LinearLayout.HORIZONTAL);
        Button copy = new Button(this); copy.setText("Копировать");
        Button clear = new Button(this); clear.setText("Очистить");
        bottom.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,dp(48),1); clp.leftMargin=dp(8); bottom.addView(clear,clp);
        page.addView(bottom);
        copy.setOnClickListener(v -> {
            String s=output.getText().toString();
            if(s.isEmpty() || s.equals("Здесь появится результат…")) { toast("Нет результата для копирования"); return; }
            ((ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Shifrator",s)); toast("Скопировано");
        });
        clear.setOnClickListener(v -> { input.setText(""); keyInput.setText(""); output.setText("Здесь появится результат…"); });
        TextView footer=text("Работает без интернета  •  Версия 1.0.0",12,0xFF64748B);
        footer.setGravity(Gravity.CENTER); LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2); fp.topMargin=dp(18); page.addView(footer,fp);
        updateKeyHint();
    }
    private LinearLayout.LayoutParams fieldParams() {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(8); return p;
    }
    private void addLabel(LinearLayout p,String s) {
        TextView t=text(s,14,0xFF334155); t.setTypeface(null,Typeface.BOLD);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(10); lp.bottomMargin=dp(6); p.addView(t,lp);
    }
    private void updateKeyHint() {
        if(keyInput==null) return;
        int n=algorithm.getSelectedItemPosition();
        boolean need=n==0 || n==2 || n==3 || n==4;
        keyLabel.setVisibility(need?View.VISIBLE:View.GONE); keyInput.setVisibility(need?View.VISIBLE:View.GONE);
        String hint=n==0?"Сдвиг, например 3":n==2?"Ключевое слово, например КЛЮЧ":n==3?"Ключ не требуется (фиксированная решётка 4×4)":n==4?"Ключ Вернама: байты UTF-8 той же длины, что и текст": "";
        keyInput.setHint(hint);
        if(n==3) { keyInput.setText(""); keyInput.setEnabled(false); } else keyInput.setEnabled(true);
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void process(boolean dec) {
        String src=input.getText().toString(), key=keyInput.getText().toString();
        if(src.isEmpty()){toast("Введите текст");return;}
        try {
            String result;
            switch(algorithm.getSelectedItemPosition()) {
                case 0: result=caesar(src,Integer.parseInt(key.trim()),dec); break;
                case 1: result=atbash(src); break;
                case 2: result=vigenere(src,key,dec); break;
                case 3: result=cardano(src,dec); break;
                case 4: result=vernam(src,key,dec); break;
                case 5: result=dec?new String(Base64.decode(src.replaceAll("\\s",""),Base64.DEFAULT),StandardCharsets.UTF_8):Base64.encodeToString(src.getBytes(StandardCharsets.UTF_8),Base64.NO_WRAP); break;
                default: result=morse(src,dec);
            }
            output.setText(result);
        } catch(Exception e) { toast(e.getMessage()==null?"Не удалось обработать текст":e.getMessage()); }
    }

    private static final String LAT="ABCDEFGHIJKLMNOPQRSTUVWXYZ", RUS="АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ", DIG="0123456789";
    private String transform(String s, int shift, boolean reverse) {
        StringBuilder b=new StringBuilder();
        for(char c:s.toCharArray()) {
            boolean low=Character.isLowerCase(c); char u=Character.toUpperCase(c); String a=LAT;
            if(RUS.indexOf(u)>=0)a=RUS; else if(DIG.indexOf(u)>=0)a=DIG;
            int i=a.indexOf(u);
            if(i<0){b.append(c);continue;}
            int d=reverse?-shift:shift; char z=a.charAt(Math.floorMod(i+d,a.length()));
            b.append(low?Character.toLowerCase(z):z);
        } return b.toString();
    }
    private String caesar(String s,int shift,boolean dec){return transform(s,shift,dec);}
    private String atbash(String s) {
        StringBuilder b=new StringBuilder();
        for(char c:s.toCharArray()){boolean low=Character.isLowerCase(c);char u=Character.toUpperCase(c);String a=LAT;
            if(RUS.indexOf(u)>=0)a=RUS;else if(DIG.indexOf(u)>=0)a=DIG;int i=a.indexOf(u);
            b.append(i<0?c:(low?Character.toLowerCase(a.charAt(a.length()-1-i)):a.charAt(a.length()-1-i)));
        }return b.toString();
    }
    private int keyShift(char c) {
        char u=Character.toUpperCase(c); int i=LAT.indexOf(u); if(i>=0)return i;
        i=RUS.indexOf(u);if(i>=0)return i; i=DIG.indexOf(u);if(i>=0)return i;
        return -1;
    }
    private String vigenere(String s,String key,boolean dec) {
        if(key.trim().isEmpty())throw new IllegalArgumentException("Введите ключ Виженера");
        StringBuilder b=new StringBuilder(); int k=0;
        for(char c:s.toCharArray()){
            char u=Character.toUpperCase(c);String a=LAT;
            if(RUS.indexOf(u)>=0)a=RUS;else if(DIG.indexOf(u)>=0)a=DIG;
            int i=a.indexOf(u);if(i<0){b.append(c);continue;}
            int sh=-1;while(k<key.length()&&sh<0)sh=keyShift(key.charAt(k++));
            if(sh<0)throw new IllegalArgumentException("В ключе нужны русские/латинские буквы или цифры");
            char z=a.charAt(Math.floorMod(i+(dec?-sh:sh),a.length()));b.append(Character.isLowerCase(c)?Character.toLowerCase(z):z);
        }return b.toString();
    }
    private int[][] holes={{0,0},{0,1},{0,2},{1,1}};
    private int[] rotate(int r,int c,int turns){for(int i=0;i<turns;i++){int t=r;r=c;c=3-t;}return new int[]{r,c};}
    private String cardano(String s,boolean dec) {
        if(!dec) {
            StringBuilder out=new StringBuilder("CG1:").append(s.length()).append(":");
            for(int start=0;start<s.length();start+=16){
                char[] grid=new char[16];Arrays.fill(grid,'·');
                int p=0;for(int turn=0;turn<4;turn++)for(int[] h:holes){int[] q=rotate(h[0],h[1],turn);grid[q[0]*4+q[1]]=start+p<s.length()?s.charAt(start+p):' ';p++;}
                for(char c:grid)out.append(c);
            }return out.toString();
        }
        if(!s.startsWith("CG1:"))throw new IllegalArgumentException("Для расшифровки решётки нужен результат с заголовком CG1");
        int sep=s.indexOf(':',4);int len=Integer.parseInt(s.substring(4,sep));String body=s.substring(sep+1);
        if(body.length()%16!=0 || len>body.length())throw new IllegalArgumentException("Повреждённый текст решётки");
        StringBuilder out=new StringBuilder();
        for(int start=0;start<body.length();start+=16){char[] g=body.substring(start,start+16).toCharArray();
            for(int turn=0;turn<4;turn++)for(int[] h:holes){int[] q=rotate(h[0],h[1],turn);out.append(g[q[0]*4+q[1]]);}
        }return out.substring(0,len);
    }
    private String vernam(String s,String key,boolean dec) {
        if(key.isEmpty())throw new IllegalArgumentException("Введите ключ Вернама");
        byte[] data=dec?Base64.decode(s,Base64.DEFAULT):s.getBytes(StandardCharsets.UTF_8);
        byte[] k=key.getBytes(StandardCharsets.UTF_8);
        if(k.length!=data.length)throw new IllegalArgumentException("Для шифра Вернама длина ключа в байтах должна совпадать с длиной сообщения");
        byte[] out=new byte[data.length];for(int i=0;i<data.length;i++)out[i]=(byte)(data[i]^k[i]);
        return dec?new String(out,StandardCharsets.UTF_8):Base64.encodeToString(out,Base64.NO_WRAP);
    }
    private static final Map<Character,String> MORSE=new HashMap<>();
    static {
        String[] lat={".-","-...","-.-.","-..",".","..-.","--.","....","..",".---","-.-",".-..","--","-.","---",".--.","--.-",".-.","...","-","..-","...-",".--","-..-","-.--","--.."};
        for(int i=0;i<26;i++)MORSE.put(LAT.charAt(i),lat[i]);
        String[] rus={".-","-...",".--","--.","-..",".",".----.","...-","--..","..",".---","-.-",".-..","--","-.","---",".--.",".-.","...","-","..-","..-.","....","-.-.","---.","----","--.-","--.--","-.--","-..-","..-..","..--",".-.-"};
        for(int i=0;i<RUS.length();i++)MORSE.put(RUS.charAt(i),rus[i].trim());
        String[] nums={"-----",".----","..---","...--","....-",".....","-....","--...","---..","----."};
        for(int i=0;i<10;i++)MORSE.put(DIG.charAt(i),nums[i]);
        MORSE.put('.',".-.-.-");MORSE.put(',',"--..--");MORSE.put('?',"..--..");MORSE.put('-',"-....-");MORSE.put('!',"-.-.--");
    }
    private String morse(String s,boolean dec) {
        if(!dec){
            boolean russian=false;
            for(char ch:s.toCharArray()) if(RUS.indexOf(Character.toUpperCase(ch))>=0){russian=true;break;}
            StringBuilder b=new StringBuilder(russian?"M1:RU:":"M1:EN:");
            for(char c:s.toUpperCase(Locale.ROOT).toCharArray()){
                if(c==' '){b.append("/ ");continue;}
                String code=MORSE.get(c);
                if(code==null)throw new IllegalArgumentException("Символ «"+c+"» не поддерживается азбукой Морзе");
                b.append(code).append(' ');
            }
            return b.toString().trim();
        }
        boolean russian=s.startsWith("M1:RU:");
        if(!russian && !s.startsWith("M1:EN:")) throw new IllegalArgumentException("Добавьте заголовок M1:RU: или M1:EN: — он задаётся при кодировании");
        String body=s.substring(6);
        Map<String,Character> rev=new HashMap<>();
        String alphabet=russian?RUS:LAT;
        for(char ch:alphabet.toCharArray()){String code=MORSE.get(ch);if(code!=null)rev.put(code,ch);}
        for(char ch:DIG.toCharArray())rev.put(MORSE.get(ch),ch);
        for(char ch:new char[]{'.',',','?','-','!'})rev.put(MORSE.get(ch),ch);
        StringBuilder b=new StringBuilder();
        for(String token:body.trim().split("\\s+")){
            if(token.equals("/"))b.append(' ');
            else {Character ch=rev.get(token);if(ch==null)throw new IllegalArgumentException("Неизвестный код Морзе: "+token);b.append(ch);}
        }
        return b.toString();
    }}
