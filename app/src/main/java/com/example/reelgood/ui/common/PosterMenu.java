package com.example.reelgood.ui.common;

import android.view.Menu;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;

import com.example.reelgood.R;
import com.example.reelgood.data.model.LibraryEntry;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.repository.LibraryRepository;
import com.example.reelgood.ui.base.BaseActivity;

/** The "more" menu on a poster card: To See / Track, and Seen It. */
public final class PosterMenu {

    private static final int ACTION_LIST = 1;
    private static final int ACTION_SEEN = 2;

    private PosterMenu() {
    }

    public static void show(@NonNull View anchor, @NonNull MediaItem item) {
        LibraryRepository library = LibraryRepository.getInstance();
        LibraryEntry entry = library.get(item.getKey());
        boolean tv = item.isTvShow();
        boolean listed = entry != null && (tv ? entry.isTracked() : entry.isToSee());
        boolean seen = entry != null && entry.isSeen();

        PopupMenu popup = new PopupMenu(anchor.getContext(), anchor);
        Menu menu = popup.getMenu();
        menu.add(Menu.NONE, ACTION_LIST, 0, tv
                ? (listed ? R.string.menu_untrack : R.string.menu_track)
                : (listed ? R.string.menu_remove_to_see : R.string.menu_add_to_see));
        menu.add(Menu.NONE, ACTION_SEEN, 1, seen ? R.string.menu_mark_unseen : R.string.menu_mark_seen);
        popup.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() == ACTION_LIST) {
                if (tv) {
                    library.setTracked(item, !listed);
                } else {
                    library.setToSee(item, !listed);
                }
                if (!listed) {
                    BaseActivity.askNotificationsFrom(anchor.getContext());
                }
            } else {
                library.setSeen(item, !seen);
            }
            return true;
        });
        popup.show();
    }
}
