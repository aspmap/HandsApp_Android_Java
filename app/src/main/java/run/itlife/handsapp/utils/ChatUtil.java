package run.itlife.handsapp.utils;

import static java.security.AccessController.getContext;

import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;

import run.itlife.handsapp.MainActivity;
import run.itlife.handsapp.chats.ChatsAdapter;
import run.itlife.handsapp.users.User;

public class ChatUtil extends AppCompatActivity {
    public static void createChat(User user) {
        String uid = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
        HashMap<String, String> chatInfo = new HashMap<>();
        chatInfo.put("user1", uid);
        chatInfo.put("user2", user.uid);

        String chatId = generateChatId(uid, user.uid);



        addChatIdToUser(uid, chatId, chatInfo);
        addChatIdToUser(user.uid, chatId, chatInfo);

    }

    private static String generateChatId(String userId1, String userId2) {
        String sumUser1User2 = userId1 + userId2;
        char[] charArray = sumUser1User2.toCharArray();
        Arrays.sort(charArray);

        return new String(charArray);
    }

    private static void addChatIdToUser(String uid, String chatId, HashMap<String, String> chatInfo) {
        FirebaseDatabase.getInstance().getReference().child("Users").child(uid)
                .child("chats").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String chats = task.getResult().getValue().toString();
                        String chatsUpd = addIdToStr(chats, chatId, chatInfo);
                        FirebaseDatabase.getInstance().getReference().child("Users").child(uid)
                                .child("chats").setValue(chatsUpd);
                    }
                });
    }

    private static String addIdToStr(String str, String chatId, HashMap<String, String> chatInfo) {
        if (!str.contains(chatId)) {
            str += (str.isEmpty()) ? chatId : ("," + chatId);
            FirebaseDatabase.getInstance().getReference().child("Chats").child(chatId).setValue(chatInfo);
            return str;
        }
        return str;
    }
}
