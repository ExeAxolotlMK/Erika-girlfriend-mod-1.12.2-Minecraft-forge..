package com.example.erikamod.journal;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ErikaJournal {

    private final File journalFile = new File("erika_gunluk.txt");
    private final List<String> entries = new ArrayList<>();
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");

    public ErikaJournal() {
        load();
    }

    public synchronized void writeEntry(String note) {
        String timestamp = timeFormat.format(new Date());
        String line = "[" + timestamp + "] " + note;
        entries.add(line);
        save();
    }

    public synchronized List<String> readLastEntries(int count) {
        int size = entries.size();
        if (size == 0) return new ArrayList<>();
        int from = Math.max(0, size - count);
        return new ArrayList<>(entries.subList(from, size));
    }

    public synchronized void save() {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(journalFile), StandardCharsets.UTF_8)) {
            writer.write("=== Erika'nin Kisisel Gunlugu ===\n");
            for (String entry : entries) {
                writer.write(entry + "\n");
            }
        } catch (IOException ignored) {
        }
    }

    private synchronized void load() {
        if (!journalFile.exists()) return;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(journalFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("===")) {
                    entries.add(line);
                }
            }
        } catch (IOException ignored) {
        }
    }
}
```[cite: 1]

### `erika.png` İçin Kısa Not

`erika.png` metin olmadığı için kopyalanamaz; bu dosyayı `ErikaCompanionMod_1.12.2/src/main/resources/assets/erikamod/textures/entity/erika.png` yoluna **Upload files** ile yüklemelisiniz[cite: 1, 4]. Eğer `Upload files` butonunda tek tek dosya seçme sorunu yaşarsanız önce `ErikaCompanionMod_1.12.2/src/main/resources/assets/erikamod/textures/entity/keep.txt` oluşturup commit edin, sonra açılan `entity` klasörünün içine girip `erika.png` yükleyin[cite: 1].

<ElicitationsGroup message="Kodları ekledikten sonra hangi adıma geçelim?">
  <Elicitation label="Tüm kodları ekledim" query="build.gradle ve tüm Java dosyalarını ekledim, şimdi Actions ile nasıl derleyeceğim?"/>
  <Elicitation label="erika.png yüklenmedi" query="erika.png dosyasını GitHub'a yükleyemedim, ne yapmalıyım?"/>
  <Elicitation label="Derleme hata verdi" query="Actions sekmesinde derlemeyi başlattım ama hata verdi, ne yapmalıyım?"/>
</ElicitationsGroup>
