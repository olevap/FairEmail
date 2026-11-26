package eu.faircode.email;

/*
    Tema "Hub" ispirato a BlackBerry Hub.
    Tutta la logica grafica sta qui, cosi' i file originali di FairEmail
    ricevono solo poche righe di aggancio e gli aggiornamenti dal progetto
    originale restano semplici da integrare.

    Licenza: GPLv3, come FairEmail.
*/

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

public class HubTheme {
    // Valori del tema salvati nelle preferenze ("theme")
    static final String HUB_LIGHT = "hub_light";
    static final String HUB_DARK = "hub_dark";
    static final String HUB_SYSTEM = "hub_system";

    static boolean isHubTheme(String theme) {
        return (theme != null && theme.startsWith("hub"));
    }

    /** true se il tema attivo e' un tema Hub (attributo definito nel tema). */
    static boolean isActive(Context context) {
        return (resolveRes(context, R.attr.hubToolbarBackground) != 0);
    }

    /** Barra superiore con fasce diagonali. */
    static void applyToolbar(Context context, View toolbar) {
        if (toolbar == null)
            return;
        int res = resolveRes(context, R.attr.hubToolbarBackground);
        if (res == 0)
            return;
        Drawable d = ContextCompat.getDrawable(context, res);
        if (d != null)
            toolbar.setBackground(d);
    }

    /** Intestazioni per giorno: a sinistra, maiuscole, in blu (come nell'Hub). */
    static void styleDateHeader(Context context, TextView tvDate) {
        if (tvDate == null)
            return;
        int res = resolveRes(context, R.attr.hubDateHeaderColor);
        if (res == 0)
            return;
        tvDate.setTextColor(ContextCompat.getColor(context, res));
        tvDate.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        tvDate.setAllCaps(true);
        tvDate.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvDate.setLetterSpacing(0.04f);
        int h = Helper.dp2pixels(context, 16);
        int v = Helper.dp2pixels(context, 10);
        tvDate.setPadding(h, v + Helper.dp2pixels(context, 4), h, v);
    }

    /** Sfondo della lista messaggi (grigio-azzurro o nero). */
    static Integer getListBackground(Context context) {
        int res = resolveRes(context, R.attr.hubListBackground);
        return (res == 0 ? null : ContextCompat.getColor(context, res));
    }

    /**
     * Messaggi come "fogli" quasi squadrati e attaccati tra loro,
     * separati da una linea sottile, invece delle card arrotondate.
     */
    static boolean styleCard(Context context, CardView card) {
        if (!isActive(context))
            return false;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        if (!prefs.getBoolean("cards", true))
            return false;
        card.setRadius(Helper.dp2pixels(context, 2));
        return true;
    }

    static void applyCardMargins(Context context, CardView card, int contentPadding) {
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) card.getLayoutParams();
        int side = Helper.dp2pixels(context, 8);
        int gap = Math.max(1, Helper.dp2pixels(context, 1) / 2 + 1);
        lp.setMargins(side, 0, side, gap);
        card.setLayoutParams(lp);
        card.setContentPadding(contentPadding, contentPadding, contentPadding, contentPadding);
    }

    private static int resolveRes(Context context, int attr) {
        try {
            TypedValue tv = new TypedValue();
            if (context.getTheme().resolveAttribute(attr, tv, true))
                return tv.resourceId;
        } catch (Throwable ex) {
            Log.w(ex);
        }
        return 0;
    }
}
