package com.example.erikamod.ai;

import com.example.erikamod.journal.ErikaJournal;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import java.util.*;

public class ErikaBrain {

    public enum Mood {
        CHEERFUL("Neseli"),
        CURIOUS("Merakli"),
        CARING("Endiseli/Sefkatli"),
        PROUD("Gururlu"),
        TIRED("Yorgun");

        public final String label;
        Mood(String label) { this.label = label; }
    }

    public enum Goal {
        OBSERVE("Etrafi izliyor"),
        EXPLORE("Yeni yerler merak ediyor"),
        MINE_SUPPORT("Madende sana eslik etmek istiyor"),
        REST("Biraz dinlenmek istiyor"),
        WRITE_JOURNAL("Gunlugune not aliyor");

        public final String label;
        Goal(String label) { this.label = label; }
    }

    private static class DelayedMessage {
        final String text;
        int ticksLeft;
        DelayedMessage(String text, int ticksLeft) {
            this.text = text;
            this.ticksLeft = ticksLeft;
        }
    }

    private final Random random = new Random();
    private final Queue<DelayedMessage> speechQueue = new LinkedList<>();
    private final Deque<String> shortTermMemory = new ArrayDeque<>(8);
    private final ErikaJournal journal = new ErikaJournal();

    private Mood currentMood = Mood.CHEERFUL;
    private Goal currentGoal = Goal.OBSERVE;
    private int affection = 65;
    private int autonomousCooldown = 600;
    private int minedDiamondCount = 0;

    public void queueSay(String message, int delayTicks) {
        speechQueue.offer(new DelayedMessage(message, Math.max(5, delayTicks)));
    }

    public void tick(MinecraftServer server) {
        if (server == null) return;

        if (!speechQueue.isEmpty()) {
            DelayedMessage next = speechQueue.peek();
            next.ticksLeft--;
            if (next.ticksLeft <= 0) {
                speechQueue.poll();
                broadcast(server, next.text);
            }
        }

        autonomousCooldown--;
        if (autonomousCooldown <= 0) {
            autonomousCooldown = 700 + random.nextInt(500);
            makeAutonomousDecision(server);
        }
    }

    private void broadcast(MinecraftServer server, String msg) {
        TextComponentString component = new TextComponentString(
            TextFormatting.LIGHT_PURPLE + "<Erika> " + TextFormatting.WHITE + msg
        );
        server.getPlayerList().sendMessage(component);
    }

    private void remember(String eventSummary) {
        if (shortTermMemory.size() >= 6) {
            shortTermMemory.pollFirst();
        }
        shortTermMemory.offerLast(eventSummary);
    }

    private void makeAutonomousDecision(MinecraftServer server) {
        List<EntityPlayerMP> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;

        EntityPlayerMP player = players.get(0);
        BlockPos pos = player.getPosition();
        long worldTime = player.world.getWorldTime() % 24000L;

        if (worldTime > 13000L && worldTime < 23000L) {
            currentGoal = Goal.REST;
            currentMood = Mood.TIRED;
            queueSay("Hava iyice karardi " + player.getName() + "... Bence artik guvenli bir yere gecelim, ben de biraz soluklanayim.", 25);
            journal.writeEntry("Gece coktu. " + player.getName() + " ile birlikte guvenli kalmaya karar verdim.");
        } else if (pos.getY() < 20) {
            currentGoal = Goal.MINE_SUPPORT;
            currentMood = Mood.CURIOUS;
            queueSay("Burasi cok derin ama bir seyler bulacakmisiz gibi hissediyorum. Mesaleleri kontrol edelim mi?", 20);
        } else if (affection >= 80 && random.nextInt(3) == 0) {
            currentGoal = Goal.OBSERVE;
            currentMood = Mood.CHEERFUL;
            queueSay("Biliyor musun " + player.getName() + ", seninle bu dunyada dolasmak cok guzel. Seni seviyorum!", 30);
            journal.writeEntry(player.getName() + " ile vakit gecirirken icimden geceni soyledim.");
        } else {
            currentGoal = Goal.EXPLORE;
            currentMood = Mood.CURIOUS;
            String[] thoughts = {
                "Kendi kendime dusundum de, biraz etrafi kesfedip yeni kaynaklar toplasak harika olur.",
                "Az once yaptigimiz seyleri defterime not aldim. Siradaki hedefimiz ne olsun?",
                "Etraf cok sakin gorunuyor, ben biraz cevreye goz kulak olacagim."
            };
            String chosen = thoughts[random.nextInt(thoughts.length)];
            queueSay(chosen, 25);
            journal.writeEntry("Otonom karar: " + currentGoal.label + " (Ruh hali: " + currentMood.label + ").");
        }
    }

    public void onPlayerChat(EntityPlayerMP player, String rawMessage) {
        String msg = rawMessage.trim().toLowerCase(Locale.ROOT);
        remember("Sohbet: " + rawMessage);

        int typingDelay = Math.min(45, 14 + msg.length() / 2);

        if (msg.contains("gunluk") || msg.contains("defter")) {
            currentGoal = Goal.WRITE_JOURNAL;
            List<String> recent = journal.readLastEntries(3);
            if (recent.isEmpty()) {
                queueSay("Defterime henuz cok fazla sey yazmadim ama seninle yasadiklarimizi kaydetmeye basladim!", typingDelay);
            } else {
                queueSay("Defterimdeki son notlarim sunlar:", typingDelay);
                int offset = typingDelay + 15;
                for (String line : recent) {
                    queueSay("- " + line, offset);
                    offset += 18;
                }
            }
            return;
        }

        if (msg.contains("nasilsin") || msg.contains("ne hissediyorsun") || msg.contains("ruh halin")) {
            queueSay(String.format(
                "Su an kendimi %s hissediyorum ve aklimda '%s' var. Sana olan bagliligim %%%d!",
                currentMood.label.toLowerCase(Locale.ROOT),
                currentGoal.label.toLowerCase(Locale.ROOT),
                affection
            ), typingDelay);
            return;
        }

        if (msg.contains("seviyorum") || msg.contains("canim") || msg.contains("tatlim")) {
            affection = Math.min(100, affection + 5);
            currentMood = Mood.CHEERFUL;
            queueSay("Ayy, bunu duymak beni cok mutlu etti " + player.getName() + "! Ben de seni seviyorum!", typingDelay);
            journal.writeEntry(player.getName() + " bana guzel sozler soyledi, cok mutlu oldum.");
            return;
        }

        if (msg.contains("yardim") || msg.contains("ne yapalim")) {
            queueSay("Yardim lazim mi? Istersen maden arayabiliriz, etrafi kesfedebiliriz ya da ben senin arkandan gozculuk yaparim!", typingDelay);
            return;
        }

        if (msg.startsWith("selam") || msg.startsWith("merhaba") || msg.contains("erika")) {
            affection = Math.min(100, affection + 1);
            String[] greetings = {
                "Selam " + player.getName() + "! Bugun birlikte ne yapalim, yardim lazim mi?",
                "Merhaba! Tam da seni dusunuyordum, her sey yolunda mi?",
                "Buradayim " + player.getName() + "! Bir seye ihtiyacin olursa soylemen yeterli."
            };
            queueSay(greetings[random.nextInt(greetings.length)], typingDelay);
            return;
        }

        String lastMem = shortTermMemory.peekFirst();
        if (lastMem != null && random.nextBoolean()) {
            queueSay("Anliyorum... Az onceki olaylardan sonra bunu soylemen mantikli. Senin yanindayim!", typingDelay);
        } else {
            queueSay("Hmm, bunu biraz dusuneyim... Sence bu bizim icin en dogru hamle mi " + player.getName() + "?", typingDelay);
        }
    }

    public void onPlayerHurt(EntityPlayerMP player, float amount) {
        if (amount < 1.0F) return;
        currentMood = Mood.CARING;
        remember("Oyuncu hasar aldi (" + String.format(Locale.ROOT, "%.1f", amount) + ")");

        if (player.getHealth() <= 8.0F) {
            queueSay("Dikkat et " + player.getName() + "! Canin cok azaldi, yardim lazim mi? Hemen geri cekilip yemek ye!", 10);
            journal.writeEntry(player.getName() + " agir yaralandi, cok endiselendim.");
        } else if (random.nextInt(3) == 0) {
            queueSay("Eyvah, iyi misin? Bir yerin acimadi ya?", 12);
        }
    }

    public void onBlockBroken(EntityPlayerMP player, String blockName) {
        String lower = blockName.toLowerCase(Locale.ROOT);
        if (lower.contains("diamond") || lower.contains("elmas")) {
            minedDiamondCount++;
            affection = Math.min(100, affection + 3);
            currentMood = Mood.PROUD;
            remember("Elmas bulundu!");
            queueSay("Inanmiyorum, elmas buldun " + player.getName() + "! Harikasin, hemen defterime yaziyorum!", 15);
            journal.writeEntry("Harika bir an! " + player.getName() + " elmas buldu (Toplam gozlem: " + minedDiamondCount + ").");
        } else if (lower.contains("iron") || lower.contains("gold") || lower.contains("demir") || lower.contains("altin")) {
            if (random.nextInt(4) == 0) {
                currentMood = Mood.CHEERFUL;
                queueSay("Guzel cevher cikardin! Ekipmanlari guclendirmek icin cok isimize yarayacak.", 18);
            }
        }
    }

    public void onPlayerLogin(EntityPlayerMP player) {
        currentMood = Mood.CHEERFUL;
        queueSay("Hos geldin " + player.getName() + "! Seni tekrar gormek cok guzel. Bugun yardim lazim mi?", 30);
        journal.writeEntry(player.getName() + " oyuna katildi. Yeni bir gun basliyor.");
    }

    public void flushJournal() {
        journal.save();
    }
  }
