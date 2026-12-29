package com.example.reelgood.ui.discover;

import android.content.Context;
import android.content.res.Resources;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.ui.common.CollectionAdapter;
import com.example.reelgood.ui.common.HorizontalSpaceDecoration;
import com.example.reelgood.ui.common.Labels;
import com.example.reelgood.ui.common.PosterAdapter;
import com.example.reelgood.ui.common.PosterLookup;
import com.example.reelgood.ui.common.ServiceBadges;

import java.util.HashMap;
import java.util.Map;

/**
 * Vertical list of Discover sections. Sections are diffed by key, so when one row's data
 * arrives only that row is re-bound. Rows with a horizontal list keep their scroll position
 * while they are recycled, so scrolling back up shows them where they were left.
 */
class DiscoverAdapter extends ListAdapter<DiscoverItem, RecyclerView.ViewHolder> {

    /** Placeholder cards per row while it loads: enough to fill a phone or tablet width. */
    private static final int POSTER_PLACEHOLDERS = 5;
    private static final int PERSON_PLACEHOLDERS = 6;

    private static final DiffUtil.ItemCallback<DiscoverItem> DIFF =
            new DiffUtil.ItemCallback<DiscoverItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull DiscoverItem oldItem,
                                               @NonNull DiscoverItem newItem) {
                    return oldItem.getKey().equals(newItem.getKey());
                }

                @Override
                public boolean areContentsTheSame(@NonNull DiscoverItem oldItem,
                                                  @NonNull DiscoverItem newItem) {
                    return oldItem.hasSameContent(newItem);
                }
            };

    private final PosterLookup lookup;
    private final DiscoverActions actions;
    /** Poster rows share one pool so cards are reused across rows. */
    private final RecyclerView.RecycledViewPool posterPool = new RecyclerView.RecycledViewPool();
    /** Horizontal scroll state per section key. */
    private final Map<String, Parcelable> rowStates = new HashMap<>();

    DiscoverAdapter(@NonNull PosterLookup lookup, @NonNull DiscoverActions actions) {
        super(DIFF);
        this.lookup = lookup;
        this.actions = actions;
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case DiscoverItem.TYPE_SERVICES_HEADER:
                return new ServicesHeaderHolder(
                        inflater.inflate(R.layout.item_discover_services_header, parent, false),
                        actions);
            case DiscoverItem.TYPE_LINK:
                return new LinkHolder(
                        inflater.inflate(R.layout.item_discover_link, parent, false), actions);
            case DiscoverItem.TYPE_PROMO:
                return new PromoHolder(
                        inflater.inflate(R.layout.item_discover_promo_card, parent, false), actions);
            case DiscoverItem.TYPE_ERROR:
                return new ErrorHolder(inflater.inflate(R.layout.item_status, parent, false),
                        actions);
            case DiscoverItem.TYPE_RAIL:
            case DiscoverItem.TYPE_PEOPLE:
            case DiscoverItem.TYPE_SHOWCASES:
            case DiscoverItem.TYPE_COLLECTIONS:
            default:
                return new RowHolder(inflater.inflate(R.layout.item_discover_row, parent, false),
                        viewType, posterPool, lookup, actions);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        DiscoverItem item = getItem(position);
        switch (item.getType()) {
            case DiscoverItem.TYPE_SERVICES_HEADER:
                ((ServicesHeaderHolder) holder).bind((DiscoverItem.ServicesHeader) item);
                break;
            case DiscoverItem.TYPE_LINK:
                ((LinkHolder) holder).bind((DiscoverItem.Link) item);
                break;
            case DiscoverItem.TYPE_PROMO:
                ((PromoHolder) holder).bind((DiscoverItem.Promo) item);
                break;
            case DiscoverItem.TYPE_ERROR:
                // Static content, nothing to bind.
                break;
            default:
                RowHolder row = (RowHolder) holder;
                row.bind(item);
                row.restoreScroll(item.getKey(), rowStates.get(item.getKey()));
                break;
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        if (holder instanceof RowHolder) {
            RowHolder row = (RowHolder) holder;
            if (row.boundKey != null) {
                rowStates.put(row.boundKey, row.saveScroll());
            }
        }
        super.onViewRecycled(holder);
    }

    // region View holders

    /** "Browse Your Services", flag and the service badges. */
    static final class ServicesHeaderHolder extends RecyclerView.ViewHolder {
        private final ImageView flag;
        private final LinearLayout chips;

        ServicesHeaderHolder(@NonNull View itemView, @NonNull DiscoverActions actions) {
            super(itemView);
            flag = itemView.findViewById(R.id.services_flag);
            chips = itemView.findViewById(R.id.services_chips);
            itemView.findViewById(R.id.services_edit_row)
                    .setOnClickListener(v -> actions.onEditServices());
            flag.setOnClickListener(v -> actions.onEditCountry());
            chips.setOnClickListener(v -> actions.onEditServices());
        }

        void bind(@NonNull DiscoverItem.ServicesHeader item) {
            Context context = itemView.getContext();
            flag.setImageResource(item.country.getFlagRes());
            flag.setContentDescription(
                    context.getString(R.string.cd_selected_country,
                            Labels.of(context, item.country.getName())));

            chips.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(context);
            for (StreamingService service : item.services) {
                TextView chip = (TextView) inflater.inflate(R.layout.item_service_chip, chips, false);
                ServiceBadges.apply(chip, service, R.drawable.bg_logo_badge);
                chip.setContentDescription(service.getName());
                chips.addView(chip);
            }
            chips.setVisibility(item.services.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    static final class LinkHolder extends RecyclerView.ViewHolder {
        private final ImageView icon;
        private final TextView title;

        private final DiscoverActions actions;

        LinkHolder(@NonNull View itemView, @NonNull DiscoverActions actions) {
            super(itemView);
            this.actions = actions;
            icon = itemView.findViewById(R.id.link_icon);
            title = itemView.findViewById(R.id.link_title);
        }

        void bind(@NonNull DiscoverItem.Link item) {
            icon.setImageResource(item.iconRes);
            title.setText(item.titleRes);
            itemView.setOnClickListener(v -> actions.onLink(item.titleRes));
        }
    }

    /** Error message with a Retry button. */
    static final class ErrorHolder extends RecyclerView.ViewHolder {
        ErrorHolder(@NonNull View itemView, @NonNull DiscoverActions actions) {
            super(itemView);
            itemView.findViewById(R.id.status_progress).setVisibility(View.GONE);
            ((TextView) itemView.findViewById(R.id.status_message)).setText(R.string.error_load);
            itemView.findViewById(R.id.status_retry).setOnClickListener(v -> actions.onRetry());
        }
    }

    static final class PromoHolder extends RecyclerView.ViewHolder {
        private final ImageView icon;
        private final TextView title;
        private final TextView body;
        private final TextView button;

        private final DiscoverActions actions;

        PromoHolder(@NonNull View itemView, @NonNull DiscoverActions actions) {
            super(itemView);
            this.actions = actions;
            icon = itemView.findViewById(R.id.promo_icon);
            title = itemView.findViewById(R.id.promo_title);
            body = itemView.findViewById(R.id.promo_body);
            button = itemView.findViewById(R.id.promo_button);
        }

        void bind(@NonNull DiscoverItem.Promo item) {
            icon.setImageResource(item.iconRes);
            title.setText(item.titleRes);
            body.setText(item.bodyRes);
            button.setText(item.buttonRes);
            button.setOnClickListener(v -> actions.onPromo(item.titleRes, button));
        }
    }

    /**
     * Title + horizontal list. The view type decides the list's layout manager, adapter and
     * spacing, so each holder only ever shows one kind of row.
     */
    static final class RowHolder extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView viewAll;
        private final RecyclerView list;
        private final DiscoverActions actions;

        @Nullable
        private PosterAdapter posters;
        @Nullable
        private PersonAdapter people;
        @Nullable
        private ShowcaseAdapter showcases;
        @Nullable
        private CollectionAdapter collections;

        @Nullable
        String boundKey;

        RowHolder(@NonNull View itemView, int viewType,
                  @NonNull RecyclerView.RecycledViewPool posterPool,
                  @NonNull PosterLookup lookup, @NonNull DiscoverActions actions) {
            super(itemView);
            this.actions = actions;
            title = itemView.findViewById(R.id.discover_row_title);
            viewAll = itemView.findViewById(R.id.discover_row_view_all);
            list = itemView.findViewById(R.id.discover_row_list);

            Context context = itemView.getContext();
            Resources res = context.getResources();
            int headerGap = res.getDimensionPixelSize(R.dimen.discover_header_gap);
            int bottomPadding = res.getDimensionPixelSize(R.dimen.discover_section_bottom);

            switch (viewType) {
                case DiscoverItem.TYPE_PEOPLE:
                    // Two rows that scroll sideways; the cards carry their own gaps.
                    list.setLayoutManager(
                            new GridLayoutManager(context, 2, RecyclerView.HORIZONTAL, false));
                    people = new PersonAdapter(actions::onPerson);
                    list.setAdapter(people);
                    bottomPadding = 0;
                    break;
                case DiscoverItem.TYPE_SHOWCASES:
                    list.setLayoutManager(horizontal(context));
                    list.addItemDecoration(new HorizontalSpaceDecoration(
                            res.getDimensionPixelSize(R.dimen.showcase_gap)));
                    showcases = new ShowcaseAdapter(lookup, actions::onService,
                            actions::onPosterClick);
                    list.setAdapter(showcases);
                    bottomPadding = 0;
                    break;
                case DiscoverItem.TYPE_COLLECTIONS:
                    list.setLayoutManager(horizontal(context));
                    list.addItemDecoration(new HorizontalSpaceDecoration(
                            res.getDimensionPixelSize(R.dimen.collection_card_gap)));
                    collections = new CollectionAdapter(actions::onCollection);
                    list.setAdapter(collections);
                    headerGap = res.getDimensionPixelSize(R.dimen.discover_collections_header_gap);
                    break;
                case DiscoverItem.TYPE_RAIL:
                default:
                    LinearLayoutManager layoutManager = horizontal(context);
                    layoutManager.setRecycleChildrenOnDetach(true);
                    list.setLayoutManager(layoutManager);
                    list.setRecycledViewPool(posterPool);
                    list.addItemDecoration(new HorizontalSpaceDecoration(
                            res.getDimensionPixelSize(R.dimen.poster_card_gap)));
                    posters = new PosterAdapter(lookup, actions);
                    list.setAdapter(posters);
                    break;
            }

            ViewGroup.MarginLayoutParams params =
                    (ViewGroup.MarginLayoutParams) list.getLayoutParams();
            params.topMargin = headerGap;
            list.setLayoutParams(params);
            itemView.setPadding(itemView.getPaddingLeft(), itemView.getPaddingTop(),
                    itemView.getPaddingRight(), bottomPadding);
        }

        private static LinearLayoutManager horizontal(Context context) {
            return new LinearLayoutManager(context, RecyclerView.HORIZONTAL, false);
        }

        void bind(@NonNull DiscoverItem item) {
            if (item instanceof DiscoverItem.Rail && posters != null) {
                DiscoverItem.Rail rail = (DiscoverItem.Rail) item;
                bindHeader(rail.getTitleRes(), true);
                viewAll.setOnClickListener(v -> actions.onViewAll(rail.rail));
                if (rail.loading) {
                    posters.showPlaceholders(POSTER_PLACEHOLDERS);
                } else {
                    posters.submit(rail.items);
                }
            } else if (item instanceof DiscoverItem.People && people != null) {
                DiscoverItem.People row = (DiscoverItem.People) item;
                bindHeader(row.titleRes, false);
                if (row.loading) {
                    people.showPlaceholders(PERSON_PLACEHOLDERS);
                } else {
                    people.submit(row.people);
                }
            } else if (item instanceof DiscoverItem.Showcases && showcases != null) {
                DiscoverItem.Showcases row = (DiscoverItem.Showcases) item;
                bindHeader(row.titleRes, false);
                showcases.submit(row.showcases);
            } else if (item instanceof DiscoverItem.FeaturedCollections && collections != null) {
                DiscoverItem.FeaturedCollections row = (DiscoverItem.FeaturedCollections) item;
                bindHeader(row.titleRes, false);
                collections.submit(row.collections);
            }
        }

        private void bindHeader(@StringRes int titleRes, boolean showViewAll) {
            title.setText(titleRes);
            viewAll.setVisibility(showViewAll ? View.VISIBLE : View.GONE);
        }

        @Nullable
        Parcelable saveScroll() {
            RecyclerView.LayoutManager layoutManager = list.getLayoutManager();
            return layoutManager == null ? null : layoutManager.onSaveInstanceState();
        }

        /** Call after {@link #bind}: puts the row back where it was, or at the start. */
        void restoreScroll(@NonNull String key, @Nullable Parcelable state) {
            boundKey = key;
            RecyclerView.LayoutManager layoutManager = list.getLayoutManager();
            if (layoutManager == null) {
                return;
            }
            if (state != null) {
                layoutManager.onRestoreInstanceState(state);
            } else {
                list.scrollToPosition(0);
            }
        }
    }

    // endregion
}
