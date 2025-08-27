import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.*;

public class FAQBot extends TelegramLongPollingBot {
    private final Map<Long, String> userStates = new HashMap<>();
    private final Map<Long, String> userLangs = new HashMap<>();
    private final Map<Long, String> userCategories = new HashMap<>();

    @Override
    public String getBotUsername() {
        return "YOUR_BOT_USERNAME";
    }

    @Override
    public String getBotToken() {
        return "YOUR_BOT_TOKEN_HERE";
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() && !update.hasCallbackQuery())
            return;

        long chatId = update.hasMessage() ? update.getMessage().getChatId()
                : update.getCallbackQuery().getMessage().getChatId();
        String input = update.hasMessage() ? update.getMessage().getText() : update.getCallbackQuery().getData();

        // Gérer les actions globales
        switch (input) {
            case "recommencer" -> {
                userStates.remove(chatId);
                userLangs.remove(chatId);
                userCategories.remove(chatId);
                sendText(chatId,
                        "🔄 Session réinitialisée. Veuillez choisir votre langue.\n🔄 تمت إعادة تعيين الجلسة. الرجاء اختيار لغتك.");
                userStates.put(chatId, "WAITING_LANG");
                sendLanguageChoice(chatId);
                return;
            }
            case "exit" -> {
                String lang = userLangs.getOrDefault(chatId, "fr");
                sendText(chatId,
                        lang.equals("fr") ? "Merci pour votre visite. À bientôt !" : "شكرا لزيارتكم. إلى اللقاء!");
                userStates.remove(chatId);
                userLangs.remove(chatId);
                userCategories.remove(chatId);
                return;
            }
            case "aide" -> {
                String lang = userLangs.getOrDefault(chatId, "fr");
                String msg = lang.equals("fr")
                        ? "ℹ️ Ce bot vous aide à répondre rapidement aux questions fréquentes.\n\n👉 Choisissez votre langue, puis continuez comme invité ou en créant un compte (bientôt disponible).\n👉 Sélectionnez les questions pour obtenir des réponses immédiates.\n\nVous pouvez aussi :\n- Retourner au menu principal\n- Recommencer\n- Quitter la session"
                        : "ℹ️ يساعدك هذا الروبوت في الإجابة بسرعة على الأسئلة المتكررة.\n\n👉 اختر لغتك، ثم واصل كزائر أو أنشئ حسابًا (الميزة قيد التطوير).\n👉 بعد ذلك، اختر الأسئلة للحصول على الردود الفورية.\n\nيمكنك أيضًا:\n- العودة إلى القائمة الرئيسية\n- البدء من جديد\n- إنهاء الجلسة";
                sendText(chatId, msg);
                sendCategoryMenu(chatId);
                return;
            }
        }

        if (!userStates.containsKey(chatId)) {
            userStates.put(chatId, "WAITING_LANG");
            sendLanguageChoice(chatId);
            return;
        }

        String state = userStates.get(chatId);

        switch (state) {
            case "WAITING_LANG" -> {
                if (input.equals("fr") || input.equals("ar")) {
                    userLangs.put(chatId, input);
                    userStates.put(chatId, "ACCOUNT_CHOICE");
                    sendAccountChoice(chatId);
                } else {
                    sendLanguageChoice(chatId);
                }
            }
            case "ACCOUNT_CHOICE" -> {
                if (input.equals("compte") || input.equals("visiteur")) {
                    String lang = userLangs.get(chatId);
                    String msg = lang.equals("fr") ? "Merci d’avoir choisi la plateforme."
                            : "نشكرك على اختيارك للمنصة.";
                    sendText(chatId, msg);
                    userStates.put(chatId, "CATEGORY_MENU");
                    sendCategoryMenu(chatId);
                } else if (input.equals("retour")) {
                    userStates.put(chatId, "WAITING_LANG");
                    userLangs.remove(chatId);
                    sendLanguageChoice(chatId);
                } else {
                    sendAccountChoice(chatId);
                }
            }
            case "CATEGORY_MENU" -> {
                if (input.startsWith("cat_")) {
                    userStates.put(chatId, "SUBMENU");
                    userCategories.put(chatId, input);
                    sendSubMenu(chatId, input);
                }
            }
            case "SUBMENU" -> {
                if (input.equals("back_cat")) {
                    userStates.put(chatId, "CATEGORY_MENU");
                    sendCategoryMenu(chatId);
                } else {
                    handleAnswer(chatId, input);
                }
            }
        }
    }

    private void sendLanguageChoice(long chatId) {
        SendMessage msg = new SendMessage();
        msg.setChatId(chatId);
        msg.setText(
                "Bienvenue sur l'Espace Client. Veuillez choisir votre langue\nمرحبا بكم في مصلحة الزبناء المرجو اختيار لغتكم");

        InlineKeyboardButton fr = new InlineKeyboardButton("Français");
        fr.setCallbackData("fr");

        InlineKeyboardButton ar = new InlineKeyboardButton("العربية");
        ar.setCallbackData("ar");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(List.of(List.of(fr, ar)));
        msg.setReplyMarkup(markup);
        send(msg);
    }

    private void sendAccountChoice(long chatId) {
        String lang = userLangs.get(chatId);
        String text = lang.equals("fr") ? "Créer un compte (bientôt disponible) ou continuer en visiteur ?"
                : "إنشاء حساب (قريبًا) أو المتابعة كزائر؟";

        InlineKeyboardButton b1 = new InlineKeyboardButton(
                lang.equals("fr") ? "Créer un compte (bientôt disponible)" : "إنشاء حساب (قريبًا)");
        b1.setCallbackData("compte");

        InlineKeyboardButton b2 = new InlineKeyboardButton(
                lang.equals("fr") ? "Continuer sans compte" : "المتابعة كزائر");
        b2.setCallbackData("visiteur");

        InlineKeyboardButton back = new InlineKeyboardButton(lang.equals("fr") ? "Retour" : "رجوع");
        back.setCallbackData("retour");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(List.of(List.of(b1), List.of(b2), List.of(back)));

        SendMessage msg = new SendMessage(String.valueOf(chatId), text);
        msg.setReplyMarkup(markup);
        send(msg);
    }

    private void sendCategoryMenu(long chatId) {
        String lang = userLangs.getOrDefault(chatId, "fr");
        String text = lang.equals("fr") ? "Veuillez choisir une catégorie :" : "يرجى اختيار فئة:";

        InlineKeyboardButton cat1 = new InlineKeyboardButton(lang.equals("fr") ? "Contrat" : "العقد");
        cat1.setCallbackData("cat_contrat");

        InlineKeyboardButton cat2 = new InlineKeyboardButton(lang.equals("fr") ? "Paiement" : "الدفع");
        cat2.setCallbackData("cat_paiement");

        InlineKeyboardButton cat3 = new InlineKeyboardButton(lang.equals("fr") ? "Support" : "الدعم");
        cat3.setCallbackData("cat_support");

        InlineKeyboardButton aide = new InlineKeyboardButton(lang.equals("fr") ? "Aide ℹ️" : "ℹ️ المساعدة");
        aide.setCallbackData("aide");

        InlineKeyboardButton restart = new InlineKeyboardButton(
                lang.equals("fr") ? "Retour au menu principal 🔄" : "🔄 العودة للقائمة الرئيسية");
        restart.setCallbackData("recommencer");

        InlineKeyboardButton exit = new InlineKeyboardButton(lang.equals("fr") ? "Quitter" : "الخروج");
        exit.setCallbackData("exit");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(List.of(
                List.of(cat1), List.of(cat2), List.of(cat3),
                List.of(aide), List.of(restart), List.of(exit)));

        SendMessage msg = new SendMessage(String.valueOf(chatId), text);
        msg.setReplyMarkup(markup);
        send(msg);
    }

    private void sendSubMenu(long chatId, String category) {
        String lang = userLangs.getOrDefault(chatId, "fr");
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        Map<String, String[]> questions = new HashMap<>();

        if (category.equals("cat_contrat")) {
            questions.put("q1",
                    new String[] { lang.equals("fr") ? "Comment résilier un contrat ?" : "كيفية فسخ العقد؟" });
            questions.put("q2",
                    new String[] { lang.equals("fr") ? "Quels documents fournir ?" : "ما هي الوثائق المطلوبة؟" });
        } else if (category.equals("cat_paiement")) {
            questions.put("q3",
                    new String[] { lang.equals("fr") ? "Quels sont les moyens de paiement ?" : "ما هي وسائل الدفع؟" });
            questions.put("q4", new String[] { lang.equals("fr") ? "Délais de remboursement ?" : "مدة السداد؟" });
        } else if (category.equals("cat_support")) {
            questions.put("q5", new String[] {
                    lang.equals("fr") ? "Comment contacter le support ?" : "كيف يمكن التواصل مع الدعم؟" });
        }

        for (Map.Entry<String, String[]> entry : questions.entrySet()) {
            InlineKeyboardButton btn = new InlineKeyboardButton(entry.getValue()[0]);
            btn.setCallbackData(entry.getKey());
            rows.add(List.of(btn));
        }

        InlineKeyboardButton back = new InlineKeyboardButton(
                lang.equals("fr") ? "⬅️ Retour aux catégories" : "⬅️ الرجوع إلى الفئات");
        back.setCallbackData("back_cat");
        rows.add(List.of(back));

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(rows);
        SendMessage msg = new SendMessage(String.valueOf(chatId),
                lang.equals("fr") ? "Choisissez une question :" : "اختر سؤالًا:");
        msg.setReplyMarkup(markup);
        send(msg);
    }

    private void handleAnswer(long chatId, String input) {
        String lang = userLangs.getOrDefault(chatId, "fr");
        Map<String, String> frAnswers = Map.of(
                "q1", "Pour résilier un contrat, envoyez une lettre recommandée 2 mois avant l’échéance.",
                "q2", "Fournir : CIN, RIB, certificat médical si nécessaire.",
                "q3", "Paiement par prélèvement ou agence.",
                "q4", "Le remboursement prend 2 à 10 jours.",
                "q5", "Appelez le 05 XX XX XX XX ou envoyez un mail à support@example.com.");

        Map<String, String> arAnswers = Map.of(
                "q1", "لفسخ العقد، أرسل رسالة مضمونة قبل شهرين من انتهاء الأجل.",
                "q2", "يجب تقديم: بطاقة التعريف الوطنية، RIB، شهادة طبية إذا لزم الأمر.",
                "q3", "الدفع يتم عبر الاقتطاع أو في الوكالة.",
                "q4", "مدة السداد تتراوح بين 2 و10 أيام.",
                "q5", "اتصل بـ 05 XX XX XX XX أو راسل support@example.com.");

        String answer = lang.equals("fr") ? frAnswers.get(input) : arAnswers.get(input);
        sendText(chatId, answer != null ? answer : (lang.equals("fr") ? "Question inconnue." : "سؤال غير معروف."));
    }

    private void sendText(long chatId, String text) {
        SendMessage msg = new SendMessage(String.valueOf(chatId), text);
        send(msg);
    }

    private void send(SendMessage msg) {
        try {
            execute(msg);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
