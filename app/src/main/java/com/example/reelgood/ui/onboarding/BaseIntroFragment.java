package com.example.reelgood.ui.onboarding;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.reelgood.R;

/**
 * Shared behaviour for the 4 intro pages.
 * Each page only supplies its layout; this class scales the artwork for the screen size.
 * The only page motion is the slide itself ({@link IntroPageTransformer}); replaying a fade
 * after the slide made the page blink.
 *
 * Layout contract: every intro layout has views with ids
 * {@code intro_art}, {@code intro_title} and {@code intro_body}.
 */
public abstract class BaseIntroFragment extends Fragment {

    /** The page's layout resource. */
    @LayoutRes
    protected abstract int getLayoutRes();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(getLayoutRes(), container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Art is designed at phone size; the fraction resource shrinks/grows it per device class.
        View art = view.findViewById(R.id.intro_art);
        float artScale = getResources().getFraction(R.fraction.intro_art_scale, 1, 1);
        art.setScaleX(artScale);
        art.setScaleY(artScale);
    }

    /** Fills a poster slot; the grey placeholder stays when there is no internet. */
    protected static void loadArt(@NonNull ImageView view, @Nullable String url) {
        view.setClipToOutline(true);
        Glide.with(view).load(url).listener(new RequestListener<Drawable>() {
            @Override
            public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                        @NonNull Target<Drawable> target, boolean first) {
                // Without this, Glide would clear the placeholder icon.
                return true;
            }

            @Override
            public boolean onResourceReady(@NonNull Drawable resource, @NonNull Object model,
                                           Target<Drawable> target, @NonNull DataSource source,
                                           boolean first) {
                // The small placeholder icon is centred; the picture fills the slot.
                view.setScaleType(ImageView.ScaleType.CENTER_CROP);
                return false;
            }
        }).placeholder(R.drawable.ic_movie).into(view);
    }
}
