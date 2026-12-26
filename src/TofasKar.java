import java.util.Locale;
import java.util.Scanner;

import net.sourceforge.jFuzzyLogic.FIS;
import net.sourceforge.jFuzzyLogic.FunctionBlock;
import net.sourceforge.jFuzzyLogic.defuzzifier.Defuzzifier;
import net.sourceforge.jFuzzyLogic.defuzzifier.DefuzzifierCenterOfArea;
import net.sourceforge.jFuzzyLogic.defuzzifier.DefuzzifierCenterOfGravity;
import net.sourceforge.jFuzzyLogic.defuzzifier.DefuzzifierLeftMostMax;
import net.sourceforge.jFuzzyLogic.defuzzifier.DefuzzifierMeanMax;
import net.sourceforge.jFuzzyLogic.defuzzifier.DefuzzifierRightMostMax;
import net.sourceforge.jFuzzyLogic.plot.JFuzzyChart;
import net.sourceforge.jFuzzyLogic.rule.Rule;
import net.sourceforge.jFuzzyLogic.rule.Variable;

public class TofasKar {

    static final String FCL_DOSYASI = "tofas.fcl";
    static final Locale TR = Locale.forLanguageTag("tr-TR");

    public static void main(String[] args) {

        // 1) FCL dosyasini yukle
        FIS fis = FIS.load(FCL_DOSYASI, true);
        if (fis == null) {
            System.err.println("FCL dosyasi yuklenemedi: '" + FCL_DOSYASI + "'");
            return;
        }
        FunctionBlock fb = fis.getFunctionBlock(null);

        // 2) Kullanicidan girdileri al
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Tofas Yillik Net Kar Tahmini (Bulanik Model) ===");
        double uretim  = oku(sc, "Yillik uretim (adet, 0 - 420.000): ", 0, 420000);
        double calisan = oku(sc, "Yillik ortalama calisan (kisi, 4.608 - 11.120): ", 4608, 11120);
        double pazar   = oku(sc, "Turkiye otomotiv pazari (adet/yil, 491.947 - 1.413.898): ", 491947, 1413898);

        // 3) Modele gonder ve hesapla
        fb.setVariable("uretim", uretim);
        fb.setVariable("calisan", calisan);
        fb.setVariable("pazar", pazar);
        fb.evaluate();

        Variable kar = fb.getVariable("kar");

        // 4) Girdilerin uyelik dereceleri
        System.out.println("\n--- Girdilerin uyelik dereceleri ---");
        uyelikYazdir(fb.getVariable("uretim"));
        uyelikYazdir(fb.getVariable("calisan"));
        uyelikYazdir(fb.getVariable("pazar"));

        // 5) Calisan (ateslenen) kurallar
        System.out.println("\n--- Calisan kurallar (destek derecesi > 0) ---");
        for (Rule r : fb.getFuzzyRuleBlock("No1").getRules()) {
            if (r.getDegreeOfSupport() > 0) {
                System.out.printf(TR, "%.4f  |  %s%n", r.getDegreeOfSupport(), r);
            }
        }

        // 6) Sonuc
        double sonuc = kar.getValue();
        System.out.println("\n--- Sonuc (FCL'deki durulama yontemi) ---");
        System.out.printf(TR, "Tahmini yillik net kar: %.2f milyar TL  (%,.0f TL)%n", sonuc, sonuc * 1e9);
        System.out.println("Sozel karsiligi: " + sozelSonuc(kar));

        // 7) Durulama yontemlerinin karsilastirilmasi (madde 11)
        System.out.println("\n--- Durulama yontemleri karsilastirmasi ---");
        karsilastir(uretim, calisan, pazar);

        // 8) Grafikler: uyelik fonksiyonlari ve ciktidaki tarali alan
        JFuzzyChart.get().chart(fb);
        JFuzzyChart.get().chart(kar, kar.getDefuzzifier(), true);
    }

    // Girdi okuma: "131.645" gibi noktali yazimi da kabul eder
    static double oku(Scanner sc, String mesaj, double min, double max) {
        while (true) {
            System.out.print(mesaj);
            String s = sc.nextLine().trim().replace(".", "").replace(",", "");
            try {
                double d = Double.parseDouble(s);
                if (d < 0) {
                    System.out.println("Negatif deger girilemez.");
                    continue;
                }
                if (d < min || d > max) {
                    System.out.println("Uyari: deger model araligi disinda, en yakin uc deger gibi degerlendirilecek.");
                }
                return d;
            } catch (NumberFormatException e) {
                System.out.println("Lutfen gecerli bir sayi girin.");
            }
        }
    }

    static void uyelikYazdir(Variable v) {
        StringBuilder sb = new StringBuilder(String.format(TR, "%-8s = %,.0f  ->  ", v.getName(), v.getValue()));
        for (String terim : v.getLinguisticTerms().keySet()) {
            sb.append(String.format(TR, "%s: %.4f   ", terim, v.getMembership(terim)));
        }
        System.out.println(sb);
    }

    // Cikti degerinin en yuksek uyelige sahip oldugu terim
    static String sozelSonuc(Variable kar) {
        String enIyi = "";
        double enYuksek = -1;
        for (String terim : kar.getLinguisticTerms().keySet()) {
            double m = kar.getMembership(terim);
            if (m > enYuksek) {
                enYuksek = m;
                enIyi = terim;
            }
        }
        return String.format(TR, "%s (uyelik %.2f)", enIyi, enYuksek);
    }

    // Ayni girdilerle farkli durulama yontemlerini dener
    static void karsilastir(double uretim, double calisan, double pazar) {
        String[] adlar = { "COG  (Agirlik Merkezi)", "COA  (Alan Merkezi)", "MOM  (Maksimumlarin Ortalamasi)",
                "LM   (En Soldaki Maksimum)", "RM   (En Sagdaki Maksimum)" };
        for (int i = 0; i < adlar.length; i++) {
            FIS f = FIS.load(FCL_DOSYASI, false);
            FunctionBlock b = f.getFunctionBlock(null);
            Variable k = b.getVariable("kar");
            Defuzzifier d;
            switch (i) {
                case 0:  d = new DefuzzifierCenterOfGravity(k); break;
                case 1:  d = new DefuzzifierCenterOfArea(k); break;
                case 2:  d = new DefuzzifierMeanMax(k); break;
                case 3:  d = new DefuzzifierLeftMostMax(k); break;
                default: d = new DefuzzifierRightMostMax(k); break;
            }
            k.setDefuzzifier(d);
            b.setVariable("uretim", uretim);
            b.setVariable("calisan", calisan);
            b.setVariable("pazar", pazar);
            b.evaluate();
            System.out.printf(TR, "%-34s : %8.2f milyar TL%n", adlar[i], k.getValue());
        }
    }
}