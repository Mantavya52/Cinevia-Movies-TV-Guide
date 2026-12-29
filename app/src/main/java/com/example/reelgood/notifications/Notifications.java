package com.example.reelgood.notifications;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.TaskStackBuilder;
import androidx.core.content.ContextCompat;

import com.example.reelgood.R;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.ui.details.DetailsActivity;
import com.example.reelgood.ui.main.MainActivity;

/** Push notifications for new episodes and To See movies arriving on the user's services. */
public final class Notifications {

    private static final String CHANNEL_UPDATES = "updates";

    private Notifications() {
    }

    /** Call once from Application.onCreate. */
    public static void createChannels(@NonNull Context context) {
        NotificationChannel channel = new NotificationChannel(CHANNEL_UPDATES,
                context.getString(R.string.notification_channel_updates),
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.notification_channel_updates_body));
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    /** True when the app may post notifications (always below Android 13). */
    public static boolean canNotify(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    /** Shows a notification that opens the title's details (with Discover behind it). */
    public static void show(@NonNull Context context, @NonNull MediaItem item,
                            @NonNull String title, @NonNull String text) {
        if (!canNotify(context)) {
            return;
        }
        Intent home = new Intent(context, MainActivity.class);
        Intent details = DetailsActivity.intent(context, item);
        PendingIntent open = TaskStackBuilder.create(context)
                .addNextIntent(home)
                .addNextIntent(details)
                .getPendingIntent(item.getKey().hashCode(),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_UPDATES)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.rg_accent))
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .setAutoCancel(true);
        try {
            NotificationManagerCompat.from(context).notify(item.getKey().hashCode(), builder.build());
        } catch (SecurityException ignored) {
            // Permission was revoked between the check and the post.
        }
    }
}
