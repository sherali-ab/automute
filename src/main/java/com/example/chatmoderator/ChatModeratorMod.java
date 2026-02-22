package com.example.chatmoderator;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import java.util.*;
import java.util.regex.Pattern;
import net.minecraft.client.util.ScreenshotRecorder;

public class ChatModeratorMod implements ClientModInitializer {

    private static final Map<String, Integer> messageCounts = new HashMap<>();
    private static final Map<String, Long> lastMessageTime = new HashMap<>();
    private static final Map<String, String> lastMessages = new HashMap<>();

    private static final Set<String> AMORAL_WORDS = new HashSet<>(Arrays.asList(
            "пизда", "хуй", "секс",
            "п****а", "п***а", "п**да", "п*зда", "пи*да",
            "х**й", "х*й", "хyй", "xуй", "хyи",
            "с*кс", "секc", "sex",
            "го секс", "го в жопу", "го гачимучи",
            "иди в п****у", "п****у"
    ));

    private static final Set<String> AMORAL_EXCEPTIONS = new HashSet<>(Arrays.asList(
            "бисексуал", "гетеросексуал", "сексуальный", "сексуальная"
    ));

    private static final Set<String> ALLOWED_INSULTS = new HashSet<>(Arrays.asList(
            "альфонс", "амёба", "бомж", "бисексуал", "бот", "баран", "быдло", "бяка",
            "выскочка", "гнилой", "говно", "гей", "глупый", "глухой", "голяк",
            "дно", "дубина", "дристун", "езка", "жмот", "изверг",
            "кал", "калека", "комбовик", "кривой", "косой",
            "легкотня", "лесбиянка", "лукодрочер", "лярва",
            "мазила", "мозгоед", "мусор",
            "нагибатор", "нулевой", "никудышный", "неудачник",
            "обуза", "отстой", "обоссан",
            "пипидастер", "пустышка", "профан",
            "размазня", "ребенок", "рак", "редиска", "ретард", "робот",
            "слабак", "собака", "свинья", "скунс", "слизняк", "сыч",
            "тормоз", "терпила", "тупняк", "тюфяк", "тряпка", "туз",
            "убого", "урод", "фейл", "чушка", "шлак", "щенок"
    ));

    private static final Set<String> FORBIDDEN_INSULTS = new HashSet<>(Arrays.asList(
            "лох", "ничтожество", "нищеброд", "чмошник",
            "м****к", "мудак", "долбаеб", "долбоеб", "п****р", "пидор", "педор",
            "е****н", "ебанат", "ебан", "конченый", "конченный",
            "а*****т", "аутист", "д***н", "дебил", "имбицил", "имбецил", "додик",
            "лох", "д****к", "идиот", "тупой", "у*****е",
            "лохи", "д*****и", "идиоты", "д***а",
            "п***р", "д****к", "д****л", "далбоебом", "е*****д", "д******б", "дегенерат", "дигенерат", "е*****д", "п******с", "п******а", "п*********а", "п******а"
    ));

    private static final Set<String> SERVER_TRIGGERS = new HashSet<>(Arrays.asList(
            "howeland", "funtime", "sunrise", "triada", "prostotrainer",
            "фантайм", "ховеленд", "простотрейнер", "пошли на пт", "пошли на триаду",
            // Новые добавления
            "holyworld", "howemine", "reallyworld",
            "холиворлд", "ховемайн", "реалливорлд"
    ));

    private static final Pattern FAMILY_INSULT_PATTERN = Pattern.compile(
            "\\b(мать|мама|отец|папа|родители|семья|бабушка|дедушка|сестра|брат)\\b.*\\b(дура|дурак|идиот|тупая|тупой|уебище|мразь|говно|хуй|пизда|х\\*\\*й|п\\*\\*\\*\\*а)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern SON_INSULT_PATTERN = Pattern.compile(
            "\\bсын\\b.{0,20}\\b(дура|дурак|идиот|тупая|тупой|уебище|мразь|шлюха|бл[ья]|говно|х\\*\\*й|п\\*\\*\\*\\*а|м\\*\\*\\*\\*к)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern YOUR_PARENT_PATTERN = Pattern.compile(
            "тво(я|й|его|ей)\\s+(мать|мама|отец|папа).{0,30}(дура|дурак|идиот|шлюха|бл[ья]|х\\*\\*й|п\\*\\*\\*\\*а|м\\*\\*\\*\\*к|пизда|хуй|мудак|говно)",
            Pattern.CASE_INSENSITIVE
    );


    private static final Pattern RACISM_PATTERN = Pattern.compile(
            "\\b(негр|negr|hegr|черный|хохлы|хохол|москаль|жид|нацист|фашист|свастика|hitler|гитлер)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Set<String> WHITELIST = new HashSet<>(Arrays.asList(
            "Swilly", "HopilolChick", "_Real_Patrul_", "MrFaer", "kaspeer", "_v0odka_", "ev3dence", "iDillya", "Ta7en_", "0_BATON_0"
    ));

    private static final Set<String> STAFF_MEMBERS = new HashSet<>(Arrays.asList(
            "sky1ng", "_v0odka_", "ev3dence", "hilgoki", "legendal521123", "dayki_aom", "sky1ng",
            "водка", "скаинг", "скайнг", "дечал", "3дечал",
            "ев3денц", "ев3ден"
    ));

    private static final Set<String> MUTE_EXCEPTIONS = new HashSet<>(Arrays.asList(
            "Swilly", "leregis_", "HopilolChick", "_Real_Patrul_", "MrFaer", "kaspeer", "_v0odka_", "ev3dence", "iDillya", "Ta7en_", "0_BATON_0"
    ));

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (overlay) return;

            String messageText = message.getString();

            if (messageText.startsWith("[System]") ||
                    messageText.startsWith("ᴊᴜɴɢʟᴇᴍɪɴᴇ") ||
                    messageText.startsWith("[✘]") ||
                    messageText.startsWith("[ℹ]") ||
                    messageText.startsWith("[AutoMod]") ||
                    messageText.contains("▹") ||
                    messageText.contains("▍") ||
                    messageText.contains("Подождите перед повторной") ||
                    messageText.contains("Замучен:")) {
                return;
            }

            if ((messageText.startsWith("[ɢ]") || messageText.startsWith("[ʟ]")) && messageText.contains("»")) {
                try {
                    String[] parts = messageText.split("»", 2);
                    if (parts.length != 2) return;

                    String content = parts[1].trim();
                    String nickname = extractWhiteNickname(message);

                    if (nickname != null && !content.isEmpty()) {
                        System.out.println("[ChatMod DEBUG] ==================");
                        System.out.println("[ChatMod DEBUG] Type: PUBLIC CHAT");
                        System.out.println("[ChatMod DEBUG] Raw: " + messageText);
                        System.out.println("[ChatMod DEBUG] Nickname: " + nickname);
                        System.out.println("[ChatMod DEBUG] Content: " + content);
                        checkRules(nickname, content);
                    }
                } catch (Exception e) {
                    System.err.println("[ChatMod ERROR] " + e.getMessage());
                }
            }
            else if (messageText.startsWith("[ɢл]") && messageText.contains("→")) {
                try {
                    String withoutPrefix = messageText.substring(4).trim(); // Убираем "[ɢл] "

                    String[] arrowParts = withoutPrefix.split("→", 2);
                    if (arrowParts.length != 2) return;

                    String senderPart = arrowParts[0].trim();
                    String afterArrow = arrowParts[1].trim();

                    String[] spaceParts = afterArrow.split("\\s+", 2);
                    if (spaceParts.length < 2) return;

                    String content = spaceParts[1].trim();

                    String nickname = extractWhiteNicknameFromPrivateMessage(message, senderPart);

                    if (nickname != null && !content.isEmpty()) {
                        System.out.println("[ChatMod DEBUG] ==================");
                        System.out.println("[ChatMod DEBUG] Type: PRIVATE MESSAGE");
                        System.out.println("[ChatMod DEBUG] Raw: " + messageText);
                        System.out.println("[ChatMod DEBUG] Sender: " + nickname);
                        System.out.println("[ChatMod DEBUG] Content: " + content);
                        checkRules(nickname, content);
                    }
                } catch (Exception e) {
                    System.err.println("[ChatMod ERROR] Failed to parse PM: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    private String extractWhiteNicknameFromPrivateMessage(Text message, String senderPart) {
        List<String> whiteTexts = new ArrayList<>();
        collectWhiteText(message, whiteTexts);

        System.out.println("[ChatMod DEBUG] PM white texts: " + whiteTexts);

        for (String text : whiteTexts) {
            String trimmed = text.trim();
            if (trimmed.isEmpty() || trimmed.equals("→") || trimmed.startsWith("[")) {
                continue;
            }
            if (senderPart.contains(trimmed) && trimmed.matches("[a-zA-Zа-яА-Я0-9_]+")) {
                System.out.println("[ChatMod DEBUG] PM sender found: " + trimmed);
                return trimmed;
            }
        }

        String[] words = senderPart.split("\\s+");
        if (words.length > 0) {
            String candidate = words[words.length - 1];
            if (candidate.matches("[a-zA-Zа-яА-Я0-9_]+")) {
                System.out.println("[ChatMod DEBUG] PM sender (fallback): " + candidate);
                return candidate;
            }
        }

        return null;
    }

    private String extractWhiteNickname(Text message) {
        List<String> whiteTexts = new ArrayList<>();
        collectWhiteText(message, whiteTexts);

        System.out.println("[ChatMod DEBUG] White texts found: " + whiteTexts);

        List<String> candidates = new ArrayList<>();
        for (String text : whiteTexts) {
            String trimmed = text.trim();
            if (trimmed.isEmpty() ||
                    trimmed.equals("»") ||
                    trimmed.startsWith("[") ||
                    trimmed.length() < 2) {
                continue;
            }
            candidates.add(trimmed);
        }

        System.out.println("[ChatMod DEBUG] Nickname candidates: " + candidates);

        for (String candidate : candidates) {
            if (candidate.matches("[a-zA-Zа-яА-Я0-9_]+")) {
                if (candidate.contains("_")) {
                    System.out.println("[ChatMod DEBUG] Selected nickname (with _): " + candidate);
                    return candidate;
                }
            }
        }

        for (String candidate : candidates) {
            if (candidate.matches("[a-zA-Zа-яА-Я0-9_]+") && candidate.length() >= 3) {
                System.out.println("[ChatMod DEBUG] Selected nickname: " + candidate);
                return candidate;
            }
        }

        System.out.println("[ChatMod DEBUG] No valid nickname found!");
        return null;
    }

    private void collectWhiteText(Text text, List<String> result) {
        if (text.getStyle().getColor() == null) {
            String str = text.getString();
            if (!str.trim().isEmpty()) {
                String[] words = str.trim().split("\\s+");
                for (String word : words) {
                    if (!word.isEmpty()) {
                        result.add(word);
                    }
                }
            }
        }

        for (Text sibling : text.getSiblings()) {
            collectWhiteText(sibling, result);
        }
    }

    private void checkRules(String nickname, String content) {
        String contentLower = content.toLowerCase();

        if (MUTE_EXCEPTIONS.contains(nickname.toLowerCase())) {
            System.out.println("[ChatMod DEBUG] Player " + nickname + " is in mute exceptions, skipping all checks");
            return;
        }

        if (contentLower.contains("плох") || contentLower.contains("плохи") || contentLower.contains("плохой") || contentLower.contains("плохиш") || contentLower.contains("плохищ") || contentLower.contains("политика") || contentLower.contains("политики") || contentLower.contains("путин") || contentLower.contains("зеленский") || contentLower.contains("зеленскии") || contentLower.contains("работай"))  {
            return;
        }

        if (checkSpam(nickname, content)) {
            executeMute(nickname, 15, "Спам (2.1)");
            return;
        }

        if (checkGibberish(content)) {
            executeMute(nickname, 15, "Флуд (2.2)");
            return;
        }

        if (checkFloodOrganization(contentLower)) {
            executeMute(nickname, 60, "Организация флуда (2.3)");
            return;
        }

        if (checkCaps(content)) {
            executeMute(nickname, 15, "КАПС (2.4)");
            return;
        }

        if (checkStaffThreat(contentLower)) {
            executeMute(nickname, 240, "Угроза администрации (2.6)");
            return;
        }

        if (checkAmoral(contentLower)) {
            executeMute(nickname, 30, "Аморал (2.7)");
            return;
        }

        if (checkFamilyInsults(contentLower)) {
            executeMute(nickname, 720, "Оскорбление родных (2.9)");
            return;
        }

        if (checkStaffInsult(contentLower)) {
            executeMute(nickname, 480, "Оскорбление команды проекта (2.19)");
            return;
        }

        if (checkServerCriticism(contentLower)) {
            executeMute(nickname, 120, "Критика проекта (2.13)");
            return;
        }

        if (checkInsults(contentLower)) {
            executeMute(nickname, 20, "Оскорбление (2.8)");
            return;
        }

        if (checkServerMentions(contentLower)) {
            executeMute(nickname, 180, "Упоминание серверов (2.10)");
            return;
        }

        if (checkBegging(contentLower)) {
            executeMute(nickname, 15, "Попрошайничество (2.11)");
            return;
        }

        if (checkRacism(contentLower)) {
            executeMute(nickname, 1440, "Расизм/нацизм (2.18)");
            return;
        }
    }

    private boolean checkSpam(String nickname, String content) {
        long currentTime = System.currentTimeMillis();
        String lastMsg = lastMessages.get(nickname);
        Long lastTime = lastMessageTime.get(nickname);

        if (lastMsg != null && lastMsg.equals(content)) {
            if (lastTime != null && (currentTime - lastTime) <= 60000) {
                int count = messageCounts.getOrDefault(nickname, 0) + 1;
                messageCounts.put(nickname, count);

                if (count >= 3) {
                    messageCounts.remove(nickname);
                    return true;
                }
            } else {
                messageCounts.put(nickname, 1);
            }
        } else {
            messageCounts.put(nickname, 1);
        }

        lastMessages.put(nickname, content);
        lastMessageTime.put(nickname, currentTime);
        return false;
    }

    private boolean checkGibberish(String content) {
        if (content.length() < 13) return false;

        String noSpaces = content.replaceAll("\\s+", "");
        if (noSpaces.length() < 13) return false;

        String lower = noSpaces.toLowerCase();

        if (lower.contains("http") || lower.contains("www.") || lower.contains(".com") ||
                lower.contains(".ru") || lower.contains(".net") || lower.contains(".org")) {
            System.out.println("[ChatMod DEBUG] Skipping flood check: link detected");
            return false;
        }

        if (isLaughter(lower)) {
            System.out.println("[ChatMod DEBUG] Flood: laughter pattern (ахаха/хахаха) 13+ chars");
            return true;
        }

        return false;
    }

    private boolean isLaughter(String text) {
        int aCount = 0;
        int hCount = 0;
        int otherCount = 0;

        for (char c : text.toCharArray()) {
            if (c == 'а' || c == 'a') {
                aCount++;
            } else if (c == 'х' || c == 'h' || c == 'x') {
                hCount++;
            } else {
                otherCount++;
            }
        }

        int laughterChars = aCount + hCount;

        if (laughterChars >= 13 && aCount > 0 && hCount > 0) {
            double laughterPercent = (laughterChars * 100.0) / text.length();
            if (laughterPercent >= 90) {
                return true;
            }
        }

        return false;
    }

    private boolean checkCaps(String content) {
        String[] words = content.split("\\s+");
        if (words.length < 3) return false;

        int upperCount = 0;
        int totalLetters = 0;

        for (char c : content.toCharArray()) {
            if (Character.isLetter(c)) {
                totalLetters++;
                if (Character.isUpperCase(c)) upperCount++;
            }
        }

        if (totalLetters == 0) return false;
        return (upperCount * 100.0 / totalLetters) >= 50;
    }

    private boolean checkAmoral(String content) {
        for (String exception : AMORAL_EXCEPTIONS) {
            if (content.contains(exception)) {
                System.out.println("[ChatMod DEBUG] Amoral exception found: " + exception);
                return false;
            }
        }

        for (String word : AMORAL_WORDS) {
            if (content.contains(word)) {
                System.out.println("[ChatMod DEBUG] Amoral word found: " + word);
                return true;
            }
        }
        return false;
    }

    private boolean checkInsults(String content) {
        for (String insult : FORBIDDEN_INSULTS) {
            if (content.contains(insult)) return true;
        }

        String[] insultPatterns = {
                "ты лох", "ты дурак", "ты идиот", "ты тупой", "ты уебище",
                "вы лохи", "вы дураки", "вы идиоты"
        };

        for (String pattern : insultPatterns) {
            if (content.contains(pattern)) {
                boolean isAllowed = false;
                for (String allowed : ALLOWED_INSULTS) {
                    if (pattern.contains(allowed)) {
                        isAllowed = true;
                        break;
                    }
                }
                if (!isAllowed) return true;
            }
        }

        return false;
    }

    private boolean checkFamilyInsults(String content) {
        String[] familyWords = {
                "мама", "мать", "папа", "отец", "отца", "матери", "сын", "сынок", "дочь",
                "брат", "сестра", "бабушка", "дедушка", "дедушки", "бабушки"
        };

        boolean hasFamily = false;
        for (String family : familyWords) {
            if (content.contains(family)) {
                hasFamily = true;
                System.out.println("[ChatMod DEBUG] Family word found: " + family);
                break;
            }
        }

        if (!hasFamily) return false;

        for (String insult : FORBIDDEN_INSULTS) {
            if (content.contains(insult)) {
                System.out.println("[ChatMod DEBUG] Family insult detected: " + insult);
                return true;
            }
        }

        for (String insult : ALLOWED_INSULTS) {
            if (content.contains(insult)) {
                System.out.println("[ChatMod DEBUG] Family insult detected (allowed in 2.8 but NOT for family): " + insult);
                return true;
            }
        }

        return false;
    }

    private boolean checkServerMentions(String content) {
        for (String trigger : SERVER_TRIGGERS) {
            if (content.contains(trigger)) return true;
        }
        return false;
    }

    private boolean checkBegging(String content) {
        String lower = content.toLowerCase();

        if (lower.matches(".*\\bза\\b.*")) {
            return false;
        }

        if (content.contains("дайте") || content.contains("выдайте") || content.contains("дай")) {
            String[] beggingItems = {
                    "донат", "привилегию", "ресы", "ресурсы", "алмазы", "незерит",
                    "деньги", "голду", "золото", "киты", "кит", "сапфиры", "сапфир",
                    "проходку", "ключи", "ключ", "чемодан", "кейс", "меч", "броню", "сет", "руну"
            };

            for (String item : beggingItems) {
                if (content.contains(item)) {
                    System.out.println("[ChatMod DEBUG] Begging detected: asking for " + item);
                    return true;
                }
            }

            return false;
        }

        String[] directBeggingPhrases = {

        };

        for (String phrase : directBeggingPhrases) {
            if (content.contains(phrase)) {
                System.out.println("[ChatMod DEBUG] Begging detected: " + phrase);
                return true;
            }
        }

        return false;
    }

    private boolean checkServerCriticism(String content) {
        String[] criticismWords = {
                "говно", "отстой", "хуйня", "ужас", "днище",
                "г**но", "х**ня", "х***я", "ужасный", "у*******й", "говняный"
        };
        String[] serverWords = {"сервер", "проект", "античит", "обнова", "junglemine"};

        boolean hasCriticism = false;
        boolean hasServer = false;

        for (String word : criticismWords) {
            if (content.contains(word)) hasCriticism = true;
        }

        for (String word : serverWords) {
            if (content.contains(word)) hasServer = true;
        }

        return hasCriticism && hasServer;
    }

    private boolean checkRacism(String content) {
        return RACISM_PATTERN.matcher(content).find();
    }

    private boolean checkFloodOrganization(String content) {
        String[] floodPhrases = {
                "кому кит", "кому деньги", "кому сапфиры", "кому донат",
                "кто первый напишет +", "кто первый напишет мне",
                "кит + в чат", "+ в чат"
        };

        for (String phrase : floodPhrases) {
            if (content.contains(phrase)) {
                System.out.println("[ChatMod DEBUG] Flood organization: " + phrase);
                return true;
            }
        }

        return false;
    }

    private boolean checkStaffThreat(String content) {
        boolean mentionsStaff = false;
        for (String staff : STAFF_MEMBERS) {
            if (content.contains(staff)) {
                mentionsStaff = true;
                break;
            }
        }

        if (!mentionsStaff) return false;

        String[] threats = {
                "жди снятие", "снятие", "тебя снимут", "будешь снят",
                "получишь снятие", "снимут с кп", "снимут", "-хелперка", "-модерка"
        };

        for (String threat : threats) {
            if (content.contains(threat)) {
                System.out.println("[ChatMod DEBUG] Staff threat detected");
                return true;
            }
        }

        return false;
    }

    private boolean checkStaffInsult(String content) {
        boolean mentionsStaff = false;
        String mentionedStaff = "";
        for (String staff : STAFF_MEMBERS) {
            if (content.contains(staff)) {
                mentionsStaff = true;
                mentionedStaff = staff;
                break;
            }
        }

        if (!mentionsStaff) return false;

        for (String insult : FORBIDDEN_INSULTS) {
            if (content.contains(insult)) {
                System.out.println("[ChatMod DEBUG] Staff insult (2.19): " + insult + " -> " + mentionedStaff);
                return true;
            }
        }
        return false;
    }

    private void executeMute(String nickname, int minutes, String reason) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.player.networkHandler == null) {
            System.err.println("[ChatMod ERROR] Player or network handler is null");
            return;
        }

        String command = String.format("mute %s %dm %s", nickname, minutes, reason);

        System.out.println("[ChatMod] ==================");
        System.out.println("[ChatMod] EXECUTING MUTE:");
        System.out.println("[ChatMod] Command: /" + command);
        System.out.println("[ChatMod] ==================");

        try {
            client.player.networkHandler.sendCommand(command);

            client.player.sendMessage(
                    Text.literal("§c[AutoMod] §fЗамучен: §e" + nickname + " §f(" + minutes + "m) - " + reason),
                    false
            );

            new Thread(() -> {
                try {
                    Thread.sleep(500);

                    client.execute(() -> {
                        try {
                            ScreenshotRecorder.saveScreenshot(
                                    client.runDirectory,
                                    client.getFramebuffer(),
                                    (text) -> {
                                        client.player.sendMessage(
                                                Text.literal("§a[AutoMod] §fСкриншот сохранён для мута: " + nickname),
                                                false
                                        );
                                    }
                            );
                            System.out.println("[ChatMod] Screenshot taken for mute: " + nickname);
                        } catch (Exception e) {
                            System.err.println("[ChatMod ERROR] Failed to take screenshot: " + e.getMessage());
                            e.printStackTrace();
                        }
                    });
                } catch (InterruptedException e) {
                    System.err.println("[ChatMod ERROR] Screenshot thread interrupted: " + e.getMessage());
                }
            }).start();

        } catch (Exception e) {
            System.err.println("[ChatMod ERROR] Failed to send mute command: " + e.getMessage());
            e.printStackTrace();
        }
    }
}